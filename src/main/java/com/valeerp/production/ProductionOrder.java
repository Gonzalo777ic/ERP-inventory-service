package com.valeerp.production;

import com.valeerp.kernel.DomainException;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Orden de producción (libro). Cabecera + detalle de productos a producir.
 * Finalizar no exige alcanzar la cantidad planificada.
 */
@Entity
@Table(name = "production_orders")
public class ProductionOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "legal_entity_id", nullable = false)
    private Long legalEntityId;

    @Enumerated(EnumType.STRING)
    @Column(name = "production_cycle", nullable = false, length = 16)
    private ProductionCycle productionCycle;

    @Column(name = "client_id", nullable = false)
    private Long clientId;

    @Column(length = 500)
    private String observations;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ProductionOrderStatus status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "opened_at")
    private Instant openedAt;

    @Column(name = "finalized_at")
    private Instant finalizedAt;

    @Column(name = "cancelled_at")
    private Instant cancelledAt;

    @OneToMany(mappedBy = "productionOrder", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("id ASC")
    private List<ProductionOrderLine> lines = new ArrayList<>();

    protected ProductionOrder() {
    }

    public static ProductionOrder draft(Long legalEntityId, ProductionCycle cycle, Long clientId,
                                        String observations, Instant when) {
        if (legalEntityId == null) {
            throw new DomainException("La empresa es obligatoria");
        }
        if (cycle == null) {
            throw new DomainException("El ciclo de producción es obligatorio");
        }
        if (clientId == null) {
            throw new DomainException("El cliente es obligatorio");
        }
        ProductionOrder order = new ProductionOrder();
        order.legalEntityId = legalEntityId;
        order.productionCycle = cycle;
        order.clientId = clientId;
        order.observations = blankToNull(observations);
        order.status = ProductionOrderStatus.DRAFT;
        order.createdAt = when;
        return order;
    }

    public void updateDraft(Long legalEntityId, ProductionCycle cycle, Long clientId, String observations) {
        assertEditableHeader();
        if (legalEntityId == null) {
            throw new DomainException("La empresa es obligatoria");
        }
        if (cycle == null) {
            throw new DomainException("El ciclo de producción es obligatorio");
        }
        if (clientId == null) {
            throw new DomainException("El cliente es obligatorio");
        }
        this.legalEntityId = legalEntityId;
        this.productionCycle = cycle;
        this.clientId = clientId;
        this.observations = blankToNull(observations);
    }

    public ProductionOrderLine addProduct(Long productId,
                                          String productSku,
                                          String productName,
                                          String uomName,
                                          BigDecimal quantityPlanned,
                                          String salesOrderRef) {
        assertCanEditLines();
        boolean duplicate = lines.stream().anyMatch(line -> line.getProductId().equals(productId));
        if (duplicate) {
            throw new DomainException("El producto ya está en el detalle de la orden");
        }
        ProductionOrderLine line = ProductionOrderLine.plan(
                this, productId, productSku, productName, uomName, quantityPlanned, salesOrderRef);
        lines.add(line);
        return line;
    }

    public void rewriteLineQuantity(Long lineId, BigDecimal quantityPlanned) {
        assertCanEditLines();
        requireLine(lineId).rewriteQuantity(quantityPlanned);
    }

    public void removeLine(Long lineId) {
        assertCanEditLines();
        boolean removed = lines.removeIf(line -> line.getId() != null && line.getId().equals(lineId));
        if (!removed) {
            throw new DomainException("Línea de producción no encontrada");
        }
    }

    /** Abre la orden para ejecución. No exige líneas, pero avisa en caso de uso. */
    public void open(Instant when) {
        if (status != ProductionOrderStatus.DRAFT && status != ProductionOrderStatus.CONFIRMED) {
            throw new DomainException("Solo se abre una orden en borrador o confirmada");
        }
        if (lines.isEmpty()) {
            throw new DomainException("Agrega al menos un producto antes de abrir la orden");
        }
        this.status = ProductionOrderStatus.IN_PROGRESS;
        this.openedAt = when;
    }

    /**
     * Cierra la orden. No exige que lo producido iguale la cantidad planificada.
     */
    public void finalizeOrder(Instant when) {
        if (status != ProductionOrderStatus.IN_PROGRESS && status != ProductionOrderStatus.DRAFT) {
            throw new DomainException("Solo se finaliza una orden abierta o en borrador");
        }
        this.status = ProductionOrderStatus.DONE;
        this.finalizedAt = when;
    }

    public void cancel(Instant when) {
        if (status == ProductionOrderStatus.DONE || status == ProductionOrderStatus.CANCELLED) {
            throw new DomainException("No se anula una orden hecha o ya anulada");
        }
        this.status = ProductionOrderStatus.CANCELLED;
        this.cancelledAt = when;
    }

    private void assertEditableHeader() {
        if (status != ProductionOrderStatus.DRAFT) {
            throw new DomainException("Solo se edita la cabecera en borrador");
        }
    }

    private void assertCanEditLines() {
        if (status == ProductionOrderStatus.DONE || status == ProductionOrderStatus.CANCELLED) {
            throw new DomainException("No se edita el detalle de una orden finalizada o anulada");
        }
    }

    private ProductionOrderLine requireLine(Long lineId) {
        return lines.stream()
                .filter(line -> line.getId() != null && line.getId().equals(lineId))
                .findFirst()
                .orElseThrow(() -> new DomainException("Línea de producción no encontrada"));
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    public Long getId() {
        return id;
    }

    public Long getLegalEntityId() {
        return legalEntityId;
    }

    public ProductionCycle getProductionCycle() {
        return productionCycle;
    }

    public Long getClientId() {
        return clientId;
    }

    public String getObservations() {
        return observations;
    }

    public ProductionOrderStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getOpenedAt() {
        return openedAt;
    }

    public Instant getFinalizedAt() {
        return finalizedAt;
    }

    public Instant getCancelledAt() {
        return cancelledAt;
    }

    public List<ProductionOrderLine> getLines() {
        return Collections.unmodifiableList(lines);
    }
}
