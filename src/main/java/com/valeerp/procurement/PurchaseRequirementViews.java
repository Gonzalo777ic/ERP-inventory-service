package com.valeerp.procurement;

import java.time.Instant;
import java.util.List;

public final class PurchaseRequirementViews {

    private PurchaseRequirementViews() {
    }

    public static Summary summary(PurchaseRequirement requirement, String businessUnitName, long linkedOrders) {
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
                linkedOrders
        );
    }

    public static Detail detail(PurchaseRequirement requirement, String businessUnitName, List<OrderLink> orders) {
        return new Detail(
                summary(requirement, businessUnitName, orders.stream().filter(o -> "LINKED".equals(o.status())).count()),
                requirement.getOpenedAt(),
                requirement.getCancelledAt(),
                requirement.getCancelReason(),
                orders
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
            long linkedOrders
    ) {
    }

    public record Detail(
            Summary summary,
            Instant openedAt,
            Instant cancelledAt,
            String cancelReason,
            List<OrderLink> orders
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
