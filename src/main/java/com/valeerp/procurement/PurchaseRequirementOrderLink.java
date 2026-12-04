package com.valeerp.procurement;

import com.valeerp.kernel.DomainException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.Instant;

/**
 * Relación muchos a muchos entre requerimiento y orden de compra.
 * Se desvincula por estado; la fila permanece.
 */
@Entity
@Table(
        name = "purchase_requirement_orders",
        uniqueConstraints = @UniqueConstraint(name = "ux_requirement_order", columnNames = {"requirement_id", "purchase_order_id"})
)
public class PurchaseRequirementOrderLink {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "requirement_id", nullable = false)
    private Long requirementId;

    @Column(name = "purchase_order_id", nullable = false)
    private Long purchaseOrderId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private RequirementOrderLinkStatus status;

    @Column(name = "linked_at", nullable = false)
    private Instant linkedAt;

    @Column(name = "linked_by", nullable = false, length = 120)
    private String linkedBy;

    @Column(name = "detached_at")
    private Instant detachedAt;

    @Column(name = "detached_by", length = 120)
    private String detachedBy;

    protected PurchaseRequirementOrderLink() {
    }

    public static PurchaseRequirementOrderLink link(
            Long requirementId,
            Long purchaseOrderId,
            String actor,
            Instant when
    ) {
        if (requirementId == null || purchaseOrderId == null) {
            throw new DomainException("El requerimiento y la orden son obligatorios");
        }
        PurchaseRequirementOrderLink row = new PurchaseRequirementOrderLink();
        row.requirementId = requirementId;
        row.purchaseOrderId = purchaseOrderId;
        row.status = RequirementOrderLinkStatus.LINKED;
        row.linkedAt = when;
        row.linkedBy = actor == null || actor.isBlank() ? "sistema" : actor.trim();
        return row;
    }

    public void detach(String actor, Instant when) {
        if (status == RequirementOrderLinkStatus.DETACHED) {
            throw new DomainException("El vínculo ya está deshecho");
        }
        this.status = RequirementOrderLinkStatus.DETACHED;
        this.detachedAt = when;
        this.detachedBy = actor == null || actor.isBlank() ? "sistema" : actor.trim();
    }

    public void relink(String actor, Instant when) {
        if (status == RequirementOrderLinkStatus.LINKED) {
            throw new DomainException("El vínculo ya está activo");
        }
        this.status = RequirementOrderLinkStatus.LINKED;
        this.linkedAt = when;
        this.linkedBy = actor == null || actor.isBlank() ? "sistema" : actor.trim();
        this.detachedAt = null;
        this.detachedBy = null;
    }

    public Long getId() {
        return id;
    }

    public Long getRequirementId() {
        return requirementId;
    }

    public Long getPurchaseOrderId() {
        return purchaseOrderId;
    }

    public RequirementOrderLinkStatus getStatus() {
        return status;
    }

    public Instant getLinkedAt() {
        return linkedAt;
    }

    public String getLinkedBy() {
        return linkedBy;
    }
}
