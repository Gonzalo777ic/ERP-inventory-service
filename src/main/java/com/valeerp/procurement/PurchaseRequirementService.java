package com.valeerp.procurement;

import com.valeerp.inventory.service.model.Quotation;
import com.valeerp.inventory.service.repository.PurchaseOrderRepository;
import com.valeerp.inventory.service.repository.QuotationRepository;
import com.valeerp.kernel.Actors;
import com.valeerp.kernel.DomainException;
import com.valeerp.kernel.Money;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class PurchaseRequirementService {

    private final PurchaseRequirementRepository requirements;
    private final PurchaseRequirementOrderLinkRepository links;
    private final BusinessUnitService businessUnits;
    private final PurchaseOrderRepository purchaseOrders;
    private final QuotationRepository quotations;

    public PurchaseRequirementService(
            PurchaseRequirementRepository requirements,
            PurchaseRequirementOrderLinkRepository links,
            BusinessUnitService businessUnits,
            PurchaseOrderRepository purchaseOrders,
            QuotationRepository quotations
    ) {
        this.requirements = requirements;
        this.links = links;
        this.businessUnits = businessUnits;
        this.purchaseOrders = purchaseOrders;
        this.quotations = quotations;
    }

    @Transactional(readOnly = true)
    public List<PurchaseRequirementViews.Summary> list(Long legalEntityId) {
        return requirements.findByLegalEntityIdOrderByRequestedAtDesc(legalEntityId).stream()
                .map(this::summary)
                .toList();
    }

    @Transactional(readOnly = true)
    public PurchaseRequirementViews.Detail detail(Long id) {
        PurchaseRequirement requirement = require(id);
        List<PurchaseRequirementViews.OrderLink> orderLinks = links.findByRequirementIdOrderByLinkedAtDesc(id).stream()
                .map(this::orderLink)
                .toList();
        List<PurchaseRequirementViews.QuotationLink> quotationLinks = quotations
                .findByRequirementIdWithDetails(id).stream()
                .map(this::quotationLink)
                .toList();
        return PurchaseRequirementViews.detail(
                requirement,
                unitName(requirement.getBusinessUnitId()),
                orderLinks,
                quotationLinks,
                quotationLinks.size()
        );
    }

    @Transactional
    public PurchaseRequirementViews.Summary draft(PurchaseRequirementCommands.Create request) {
        BusinessUnit unit = businessUnits.require(request.businessUnitId());
        if (!unit.getLegalEntityId().equals(request.legalEntityId())) {
            throw new DomainException("La unidad de negocio no pertenece a la empresa");
        }
        PurchaseRequirement saved = requirements.save(PurchaseRequirement.draft(
                request.legalEntityId(),
                unit.getId(),
                Actors.current(),
                request.description(),
                Instant.now()
        ));
        return summary(saved);
    }

    @Transactional
    public PurchaseRequirementViews.Summary rewrite(Long id, PurchaseRequirementCommands.Rewrite request) {
        PurchaseRequirement requirement = require(id);
        requirement.rewriteDescription(request.description());
        return summary(requirements.save(requirement));
    }

    @Transactional
    public PurchaseRequirementViews.Summary open(Long id) {
        PurchaseRequirement requirement = require(id);
        requirement.open(Instant.now());
        return summary(requirements.save(requirement));
    }

    @Transactional
    public PurchaseRequirementViews.Summary cancel(Long id, PurchaseRequirementCommands.Cancel request) {
        PurchaseRequirement requirement = require(id);
        requirement.cancel(request == null ? null : request.reason(), Instant.now());
        return summary(requirements.save(requirement));
    }

    /** Valida que el requerimiento pueda originar cotizaciones. */
    @Transactional(readOnly = true)
    public void requireOpenForQuotation(Long requirementId) {
        PurchaseRequirement requirement = require(requirementId);
        requirement.ensureLinkable();
    }

    @Transactional
    public PurchaseRequirementViews.OrderLink linkOrder(Long requirementId, Long purchaseOrderId) {
        PurchaseRequirement requirement = require(requirementId);
        requirement.ensureLinkable();
        requireOrder(purchaseOrderId);
        Instant now = Instant.now();
        String actor = Actors.current();
        PurchaseRequirementOrderLink link = links.findByRequirementIdAndPurchaseOrderId(requirementId, purchaseOrderId)
                .map(existing -> {
                    if (existing.getStatus() == RequirementOrderLinkStatus.LINKED) {
                        return existing;
                    }
                    existing.relink(actor, now);
                    return existing;
                })
                .orElseGet(() -> PurchaseRequirementOrderLink.link(requirementId, purchaseOrderId, actor, now));
        return orderLink(links.save(link));
    }

    @Transactional
    public PurchaseRequirementViews.OrderLink detachOrder(Long requirementId, Long purchaseOrderId) {
        require(requirementId);
        PurchaseRequirementOrderLink link = links.findByRequirementIdAndPurchaseOrderId(requirementId, purchaseOrderId)
                .orElseThrow(() -> new DomainException("Vínculo no encontrado"));
        link.detach(Actors.current(), Instant.now());
        return orderLink(links.save(link));
    }

    @Transactional(readOnly = true)
    public List<PurchaseRequirementViews.RequirementLink> requirementsOfOrder(Long purchaseOrderId) {
        requireOrder(purchaseOrderId);
        return links.findByPurchaseOrderIdOrderByLinkedAtDesc(purchaseOrderId).stream()
                .map(this::requirementLink)
                .toList();
    }

    @Transactional
    public PurchaseRequirementViews.OrderLink linkRequirementFromOrder(Long purchaseOrderId, Long requirementId) {
        return linkOrder(requirementId, purchaseOrderId);
    }

    private PurchaseRequirementViews.Summary summary(PurchaseRequirement requirement) {
        long linkedOrders = links.findByRequirementIdAndStatus(requirement.getId(), RequirementOrderLinkStatus.LINKED).size();
        long linkedQuotations = quotations.countByRequirementId(requirement.getId());
        return PurchaseRequirementViews.summary(
                requirement,
                unitName(requirement.getBusinessUnitId()),
                linkedOrders,
                linkedQuotations
        );
    }

    private PurchaseRequirementViews.OrderLink orderLink(PurchaseRequirementOrderLink link) {
        return new PurchaseRequirementViews.OrderLink(
                link.getId(),
                link.getPurchaseOrderId(),
                link.getStatus().name(),
                link.getLinkedAt(),
                link.getLinkedBy()
        );
    }

    private PurchaseRequirementViews.QuotationLink quotationLink(Quotation quotation) {
        Money total = quotation.getTotalEstimated();
        return new PurchaseRequirementViews.QuotationLink(
                quotation.getId(),
                quotation.getSupplier().getId(),
                quotation.getSupplier().getName(),
                quotation.getStatus().name(),
                total == null ? "0.00" : total.amount().toPlainString(),
                total == null ? "PEN" : total.currencyCode()
        );
    }

    private PurchaseRequirementViews.RequirementLink requirementLink(PurchaseRequirementOrderLink link) {
        PurchaseRequirement requirement = require(link.getRequirementId());
        return new PurchaseRequirementViews.RequirementLink(
                link.getId(),
                requirement.getId(),
                requirement.getDescription(),
                requirement.getStatus().name(),
                link.getStatus().name(),
                link.getLinkedAt()
        );
    }

    private String unitName(Long businessUnitId) {
        return businessUnits.require(businessUnitId).getName();
    }

    private PurchaseRequirement require(Long id) {
        if (id == null) {
            throw new DomainException("El requerimiento es obligatorio");
        }
        return requirements.findById(id).orElseThrow(() -> new DomainException("Requerimiento no encontrado"));
    }

    private void requireOrder(Long purchaseOrderId) {
        if (purchaseOrderId == null) {
            throw new DomainException("La orden de compra es obligatoria");
        }
        if (!purchaseOrders.existsById(purchaseOrderId)) {
            throw new DomainException("Orden de compra no encontrada");
        }
    }
}
