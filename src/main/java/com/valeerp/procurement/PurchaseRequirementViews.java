package com.valeerp.procurement;

import java.time.Instant;
import java.util.List;

public final class PurchaseRequirementViews {

    private PurchaseRequirementViews() {
    }

    public static Detail detail(
            PurchaseRequirement requirement,
            String businessUnitName,
            List<OrderLink> orders,
            List<QuotationLink> quotations,
            long linkedQuotations
    ) {
        return new Detail(
                summary(
                        requirement,
                        businessUnitName,
                        orders.stream().filter(o -> "LINKED".equals(o.status())).count(),
                        linkedQuotations
                ),
                requirement.getOpenedAt(),
                requirement.getCancelledAt(),
                requirement.getCancelReason(),
                orders,
                quotations
        );
    }

    public static Summary summary(
            PurchaseRequirement requirement,
            String businessUnitName,
            long linkedOrders,
            long linkedQuotations
    ) {
        return new Summary(
                requirement.getId(),
                requirement.getLegalEntityId(),
                requirement.getBusinessUnitId(),
                businessUnitName,
                requirement.getRequester(),
                requirement.getDescription(),
                requirement.getStatus().name(),
                requirement.getStatus().label(),
                requirement.getRequestedAt(),
                linkedOrders,
                linkedQuotations
        );
    }

    public record Summary(
            Long id,
            Long legalEntityId,
            Long businessUnitId,
            String businessUnitName,
            String requester,
            String description,
            String status,
            String statusLabel,
            Instant requestedAt,
            long linkedOrders,
            long linkedQuotations
    ) {
    }

    public record Detail(
            Summary summary,
            Instant openedAt,
            Instant cancelledAt,
            String cancelReason,
            List<OrderLink> orders,
            List<QuotationLink> quotations
    ) {
    }

    public record QuotationLink(
            Long id,
            Long supplierId,
            String supplierName,
            String status,
            String totalEstimated,
            String currency
    ) {
    }

    public record OrderLink(
            Long id,
            Long purchaseOrderId,
            String status,
            Instant linkedAt,
            String linkedBy
    ) {
    }

    public record RequirementLink(
            Long id,
            Long requirementId,
            String description,
            String requirementStatus,
            String linkStatus,
            Instant linkedAt
    ) {
    }
}
