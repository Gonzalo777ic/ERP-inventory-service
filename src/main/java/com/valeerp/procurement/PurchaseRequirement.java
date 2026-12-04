package com.valeerp.procurement;

import com.valeerp.kernel.DomainException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * Requerimiento de compra. Libro: se anula por estado; no se borra.
 * La descripción es texto libre del solicitante.
 */
@Entity
@Table(name = "purchase_requirements")
public class PurchaseRequirement {

    public static final int REQUESTER_MAX = 120;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "legal_entity_id", nullable = false)
    private Long legalEntityId;

    @Column(name = "business_unit_id", nullable = false)
    private Long businessUnitId;

    @Column(nullable = false, length = REQUESTER_MAX)
    private String requester;

    @Lob
    @Column(nullable = false)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private PurchaseRequirementStatus status;

    @Column(name = "requested_at", nullable = false)
    private Instant requestedAt;

    @Column(name = "opened_at")
    private Instant openedAt;

    @Column(name = "cancelled_at")
    private Instant cancelledAt;

    @Column(name = "cancel_reason", length = 250)
    private String cancelReason;

    protected PurchaseRequirement() {
    }

    public static PurchaseRequirement draft(
            Long legalEntityId,
            Long businessUnitId,
            String requester,
            String description,
            Instant when
    ) {
        if (legalEntityId == null) {
            throw new DomainException("La empresa es obligatoria");
        }
        if (businessUnitId == null) {
            throw new DomainException("La unidad de negocio es obligatoria");
        }
        if (requester == null || requester.isBlank() || requester.trim().length() > REQUESTER_MAX) {
            throw new DomainException("El solicitante es obligatorio");
        }
        if (description == null || description.isBlank()) {
            throw new DomainException("La descripción del requerimiento es obligatoria");
        }
        if (when == null) {
            throw new DomainException("La fecha del requerimiento es obligatoria");
        }
        PurchaseRequirement requirement = new PurchaseRequirement();
        requirement.legalEntityId = legalEntityId;
        requirement.businessUnitId = businessUnitId;
        requirement.requester = requester.trim();
        requirement.description = description.trim();
        requirement.status = PurchaseRequirementStatus.DRAFT;
        requirement.requestedAt = when;
        return requirement;
    }

    public void rewriteDescription(String description) {
        ensureMutable();
        if (description == null || description.isBlank()) {
            throw new DomainException("La descripción del requerimiento es obligatoria");
        }
        this.description = description.trim();
    }

    public void open(Instant when) {
        if (status != PurchaseRequirementStatus.DRAFT) {
            throw new DomainException("Solo se abre un requerimiento en borrador");
        }
        this.status = PurchaseRequirementStatus.OPEN;
        this.openedAt = when;
    }

    public void cancel(String reason, Instant when) {
        if (status == PurchaseRequirementStatus.CANCELLED) {
            throw new DomainException("El requerimiento ya está anulado");
        }
        this.status = PurchaseRequirementStatus.CANCELLED;
        this.cancelledAt = when;
        this.cancelReason = reason == null || reason.isBlank() ? null : reason.trim();
    }

    public void ensureLinkable() {
        if (status == PurchaseRequirementStatus.CANCELLED) {
            throw new DomainException("No se vincula un requerimiento anulado");
        }
        if (status == PurchaseRequirementStatus.DRAFT) {
            throw new DomainException("Abre el requerimiento antes de vincular órdenes");
        }
    }

    private void ensureMutable() {
        if (status != PurchaseRequirementStatus.DRAFT) {
            throw new DomainException("Solo se edita un requerimiento en borrador");
        }
    }

    public Long getId() {
        return id;
    }

    public Long getLegalEntityId() {
        return legalEntityId;
    }

    public Long getBusinessUnitId() {
        return businessUnitId;
    }

    public String getRequester() {
        return requester;
    }

    public String getDescription() {
        return description;
    }

    public PurchaseRequirementStatus getStatus() {
        return status;
    }

    public Instant getRequestedAt() {
        return requestedAt;
    }

    public Instant getOpenedAt() {
        return openedAt;
    }

    public Instant getCancelledAt() {
        return cancelledAt;
    }

    public String getCancelReason() {
        return cancelReason;
    }
}
