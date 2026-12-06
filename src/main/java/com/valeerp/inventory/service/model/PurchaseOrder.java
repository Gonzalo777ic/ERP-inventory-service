package com.valeerp.inventory.service.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.valeerp.kernel.Currency;
import com.valeerp.kernel.DomainException;
import com.valeerp.kernel.Money;
import com.valeerp.procurement.PurchaseOrderSubtype;
import com.valeerp.procurement.PurchaseOrderType;
import com.valeerp.procurement.PurchaseReceptionMethod;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Entity
@Getter
@Setter
public class PurchaseOrder {

    public static final int CONTACT_MAX = 120;
    public static final int PHONE_MAX = 30;
    public static final int DELIVERY_TIME_MAX = 80;
    public static final int LANGUAGE_MAX = 40;
    public static final int REFERENCE_MAX = 120;
    public static final int ADDRESS_MAX = 255;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "La empresa es obligatoria")
    @Column(name = "legal_entity_id", nullable = false)
    private Long legalEntityId;

    @NotNull(message = "El proveedor es obligatorio")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;

    @NotNull(message = "La fecha de la orden es obligatoria")
    @PastOrPresent(message = "La fecha de la orden no puede ser futura")
    private LocalDate orderDate;

    @NotNull(message = "La fecha de entrega esperada es obligatoria")
    private LocalDate deliveryDate;

    @NotNull(message = "El tipo de OC es obligatorio")
    @Enumerated(EnumType.STRING)
    @Column(name = "order_type", nullable = false, length = 16)
    private PurchaseOrderType orderType;

    @NotNull(message = "El subtipo es obligatorio")
    @Enumerated(EnumType.STRING)
    @Column(name = "order_subtype", nullable = false, length = 16)
    private PurchaseOrderSubtype orderSubtype;

    @NotNull(message = "La unidad de negocio es obligatoria")
    @Column(name = "business_unit_id", nullable = false)
    private Long businessUnitId;

    @NotNull(message = "El almacén de recepción es obligatorio")
    @Column(name = "receipt_warehouse_id", nullable = false)
    private Long receiptWarehouseId;

    @NotNull(message = "El método es obligatorio")
    @Enumerated(EnumType.STRING)
    @Column(name = "reception_method", nullable = false, length = 24)
    private PurchaseReceptionMethod receptionMethod;

    @NotNull(message = "La condición de recepción es obligatoria")
    @Column(name = "receipt_condition_id", nullable = false)
    private Long receiptConditionId;

    @NotNull(message = "El tipo de comprobante es obligatorio")
    @Column(name = "voucher_type_id", nullable = false)
    private Long voucherTypeId;

    @NotNull(message = "La forma de pago es obligatoria")
    @Column(name = "payment_term_id", nullable = false)
    private Long paymentTermId;

    @NotNull(message = "El impuesto es obligatorio")
    @Column(name = "tax_rate_id", nullable = false)
    private Long taxRateId;

    @Column(length = CONTACT_MAX)
    private String contact;

    @Column(length = PHONE_MAX)
    private String phone;

    @Column(name = "delivery_time_label", length = DELIVERY_TIME_MAX)
    private String deliveryTimeLabel;

    @Column(length = LANGUAGE_MAX)
    private String language;

    @Column(length = REFERENCE_MAX)
    private String reference;

    @Column(name = "economic_conditions", length = 250)
    private String economicConditions;

    @Column(name = "supplier_address", length = ADDRESS_MAX)
    private String supplierAddress;

    @Column(name = "receipt_address", length = ADDRESS_MAX)
    private String receiptAddress;

    @Column(length = 500)
    private String observations;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "amount", column = @Column(name = "total_amount", precision = 19, scale = 2)),
            @AttributeOverride(name = "currencyCode", column = @Column(name = "total_amount_currency", length = 3))
    })
    @Setter(AccessLevel.NONE)
    private Money totalAmount;

    @NotNull(message = "El estado de la orden es obligatorio")
    @Enumerated(EnumType.STRING)
    @Setter(AccessLevel.NONE)
    private OrderStatus status;

    @OneToMany(mappedBy = "purchaseOrder", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonManagedReference
    private List<PurchaseOrderDetail> details = new ArrayList<>();

    public PurchaseOrder() {
        this.status = OrderStatus.BORRADOR;
        this.orderSubtype = PurchaseOrderSubtype.OC;
        this.totalAmount = Money.zero(Currency.PEN);
    }

    public static PurchaseOrder draft(Supplier supplier, LocalDate orderDate, LocalDate deliveryDate) {
        PurchaseOrder order = new PurchaseOrder();
        order.supplier = supplier;
        order.orderDate = orderDate;
        order.deliveryDate = deliveryDate;
        order.status = OrderStatus.BORRADOR;
        order.totalAmount = Money.zero(Currency.PEN);
        order.details = new ArrayList<>();
        return order;
    }

    public void describeHeader(
            Long legalEntityId,
            PurchaseOrderType orderType,
            PurchaseOrderSubtype orderSubtype,
            Long businessUnitId,
            Long receiptWarehouseId,
            PurchaseReceptionMethod receptionMethod,
            Long receiptConditionId,
            Long voucherTypeId,
            Long paymentTermId,
            Long taxRateId,
            String contact,
            String phone,
            String deliveryTimeLabel,
            String language,
            String reference,
            String economicConditions,
            String supplierAddress,
            String receiptAddress,
            String observations
    ) {
        assertEditable();
        if (legalEntityId == null) throw new DomainException("La empresa es obligatoria");
        if (orderType == null) throw new DomainException("El tipo de OC es obligatorio");
        if (orderSubtype == null) throw new DomainException("El subtipo es obligatorio");
        if (businessUnitId == null) throw new DomainException("La unidad de negocio es obligatoria");
        if (receiptWarehouseId == null) throw new DomainException("El almacén de recepción es obligatorio");
        if (receptionMethod == null) throw new DomainException("El método es obligatorio");
        if (receiptConditionId == null) throw new DomainException("La condición de recepción es obligatoria");
        if (voucherTypeId == null) throw new DomainException("El tipo de comprobante es obligatorio");
        if (paymentTermId == null) throw new DomainException("La forma de pago es obligatoria");
        if (taxRateId == null) throw new DomainException("El impuesto es obligatorio");
        this.legalEntityId = legalEntityId;
        this.orderType = orderType;
        this.orderSubtype = orderSubtype;
        this.businessUnitId = businessUnitId;
        this.receiptWarehouseId = receiptWarehouseId;
        this.receptionMethod = receptionMethod;
        this.receiptConditionId = receiptConditionId;
        this.voucherTypeId = voucherTypeId;
        this.paymentTermId = paymentTermId;
        this.taxRateId = taxRateId;
        this.contact = trim(contact, CONTACT_MAX);
        this.phone = trim(phone, PHONE_MAX);
        this.deliveryTimeLabel = trim(deliveryTimeLabel, DELIVERY_TIME_MAX);
        this.language = trim(language, LANGUAGE_MAX);
        this.reference = trim(reference, REFERENCE_MAX);
        this.economicConditions = trim(economicConditions, 250);
        this.supplierAddress = trim(supplierAddress, ADDRESS_MAX);
        this.receiptAddress = trim(receiptAddress, ADDRESS_MAX);
        this.observations = trim(observations, 500);
    }

    public void replaceDetails(List<PurchaseOrderDetail> nextDetails) {
        assertEditable();
        if (nextDetails == null || nextDetails.isEmpty()) throw new DomainException("La orden debe tener al menos un producto");
        this.details.clear();
        for (PurchaseOrderDetail detail : nextDetails) this.details.add(detail);
        recalculateTotal();
    }

    public void recalculateTotal() {
        Money total = Money.zero(currency());
        if (details != null) {
            for (PurchaseOrderDetail detail : details) {
                if (detail.getUnitCost() == null || detail.getQuantity() == null) continue;
                total = total.plus(detail.getUnitCost().times(detail.getQuantity()));
            }
        }
        this.totalAmount = total;
    }

    private Currency currency() {
        if (details == null || details.isEmpty() || details.get(0).getUnitCost() == null) return Currency.PEN;
        return details.get(0).getUnitCost().currency();
    }

    public void assertEditable() {
        if (status != OrderStatus.BORRADOR && status != OrderStatus.PENDIENTE_APROBACION) {
            throw new DomainException("Solo se edita una orden en borrador o pendiente de aprobación");
        }
    }

    public void submit(Money approvalThreshold) {
        if (status != OrderStatus.BORRADOR) throw new DomainException("Solo se envía una orden en borrador");
        if (details == null || details.isEmpty()) throw new DomainException("La orden no tiene líneas");
        recalculateTotal();
        if (approvalThreshold == null) throw new DomainException("El umbral de aprobación es obligatorio");
        this.status = totalAmount.isGreaterThan(approvalThreshold) ? OrderStatus.PENDIENTE_APROBACION : OrderStatus.PENDIENTE;
    }

    public void approve() {
        if (status != OrderStatus.PENDIENTE_APROBACION) throw new DomainException("Solo se aprueba una orden pendiente de aprobación");
        this.status = OrderStatus.PENDIENTE;
    }

    public void rejectApproval() {
        if (status != OrderStatus.PENDIENTE_APROBACION) throw new DomainException("Solo se rechaza la aprobación de una orden pendiente");
        this.status = OrderStatus.RECHAZADO;
    }

    public void requestTransition(OrderStatus target, boolean supplierActor) {
        if (target == OrderStatus.COMPLETO || target == OrderStatus.PARCIAL) throw new DomainException("La orden se completa al recepcionar la mercadería");
        if (supplierActor) {
            if (status != OrderStatus.PENDIENTE) throw new DomainException("El proveedor solo responde órdenes pendientes");
            if (target != OrderStatus.CONFIRMADO && target != OrderStatus.RECHAZADO) throw new DomainException("El proveedor solo puede confirmar o rechazar");
        } else if (target == OrderStatus.CANCELADO && (status == OrderStatus.COMPLETO || status == OrderStatus.PARCIAL)) {
            throw new DomainException("No se puede cancelar una orden ya recibida; use devolución");
        }
        this.status = target;
    }

    public void reopenDraft() {
        if (status == OrderStatus.BORRADOR) {
            return;
        }
        if (details == null || details.isEmpty()) {
            throw new DomainException("La orden no tiene líneas");
        }
        boolean anyReceived = details.stream()
                .anyMatch(detail -> detail.getReceivedQuantity() != null && detail.getReceivedQuantity() > 0);
        if (anyReceived) {
            throw new DomainException("No se puede volver a borrador: la orden ya tiene recepciones");
        }
        this.status = OrderStatus.BORRADOR;
    }

    public List<PurchaseOrderDetail> receive(Map<Long, Integer> quantitiesByDetailId) {
        if (status != OrderStatus.CONFIRMADO && status != OrderStatus.PARCIAL) throw new DomainException("Solo se recepciona una orden confirmada o parcialmente recibida");
        if (quantitiesByDetailId == null || quantitiesByDetailId.isEmpty()) throw new DomainException("La recepción exige al menos una línea");
        List<PurchaseOrderDetail> touched = new ArrayList<>();
        for (Map.Entry<Long, Integer> entry : quantitiesByDetailId.entrySet()) {
            PurchaseOrderDetail detail = requireDetail(entry.getKey());
            detail.applyReceipt(entry.getValue());
            touched.add(detail);
        }
        refreshReceiptStatus();
        return touched;
    }

    public void receiveAllResidual() {
        if (status != OrderStatus.CONFIRMADO && status != OrderStatus.PARCIAL) throw new DomainException("Solo se recepciona una orden confirmada o parcialmente recibida");
        if (details == null || details.isEmpty()) throw new DomainException("La orden no tiene líneas para recepcionar");
        boolean any = false;
        for (PurchaseOrderDetail detail : details) {
            int residual = detail.residualQuantity();
            if (residual > 0) { detail.applyReceipt(residual); any = true; }
        }
        if (!any) throw new DomainException("No queda cantidad residual por recepcionar");
        refreshReceiptStatus();
    }

    public void markReceived() { receiveAllResidual(); }

    public void cancelOpen() {
        if (status != OrderStatus.BORRADOR && status != OrderStatus.PENDIENTE && status != OrderStatus.PENDIENTE_APROBACION) {
            throw new DomainException("Solo se anula una orden en borrador, pendiente o pendiente de aprobación");
        }
        this.status = OrderStatus.CANCELADO;
    }

    public int totalResidualQuantity() {
        if (details == null) return 0;
        return details.stream().mapToInt(PurchaseOrderDetail::residualQuantity).sum();
    }

    private void refreshReceiptStatus() {
        boolean anyReceived = details.stream().anyMatch(d -> d.getReceivedQuantity() != null && d.getReceivedQuantity() > 0);
        boolean allDone = details.stream().allMatch(PurchaseOrderDetail::isFullyReceived);
        if (allDone) this.status = OrderStatus.COMPLETO;
        else if (anyReceived) this.status = OrderStatus.PARCIAL;
    }

    private PurchaseOrderDetail requireDetail(Long detailId) {
        return details.stream().filter(d -> d.getId() != null && d.getId().equals(detailId)).findFirst()
                .orElseThrow(() -> new DomainException("La línea " + detailId + " no pertenece a la orden"));
    }

    private static String trim(String raw, int max) {
        if (raw == null || raw.isBlank()) return null;
        String value = raw.trim();
        if (value.length() > max) throw new DomainException("Texto demasiado largo");
        return value;
    }
}
