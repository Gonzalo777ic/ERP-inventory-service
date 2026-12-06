package com.valeerp.production;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public final class ProductionOrderDtos {

    private ProductionOrderDtos() {
    }

    public record WriteRequest(
            @NotNull Long legalEntityId,
            @NotNull Integer cycle,
            @NotNull Long clientId,
            String observations
    ) {
    }

    public record LineWriteRequest(
            @NotNull Long productId,
            @NotNull BigDecimal quantityPlanned,
            String salesOrderRef
    ) {
    }

    public record LineQuantityRequest(@NotNull BigDecimal quantityPlanned) {
    }

    public record LineResponse(
            Long id,
            Long productId,
            String productSku,
            String productName,
            String uomName,
            BigDecimal quantityPlanned,
            BigDecimal quantityProduced,
            String salesOrderRef
    ) {
        static LineResponse from(ProductionOrderLine line) {
            return new LineResponse(
                    line.getId(),
                    line.getProductId(),
                    line.getProductSku(),
                    line.getProductName(),
                    line.getUomName(),
                    line.getQuantityPlanned(),
                    line.getQuantityProduced(),
                    line.getSalesOrderRef()
            );
        }
    }

    public record Response(
            Long id,
            Long legalEntityId,
            Integer cycle,
            String cycleLabel,
            Long clientId,
            String observations,
            String status,
            Instant createdAt,
            Instant openedAt,
            Instant finalizedAt,
            Instant cancelledAt,
            List<LineResponse> lines
    ) {
        static Response from(ProductionOrder order) {
            return new Response(
                    order.getId(),
                    order.getLegalEntityId(),
                    order.getProductionCycle().number(),
                    order.getProductionCycle().label(),
                    order.getClientId(),
                    order.getObservations(),
                    order.getStatus().name(),
                    order.getCreatedAt(),
                    order.getOpenedAt(),
                    order.getFinalizedAt(),
                    order.getCancelledAt(),
                    order.getLines().stream().map(LineResponse::from).toList()
            );
        }

        static Response summary(ProductionOrder order) {
            return new Response(
                    order.getId(),
                    order.getLegalEntityId(),
                    order.getProductionCycle().number(),
                    order.getProductionCycle().label(),
                    order.getClientId(),
                    order.getObservations(),
                    order.getStatus().name(),
                    order.getCreatedAt(),
                    order.getOpenedAt(),
                    order.getFinalizedAt(),
                    order.getCancelledAt(),
                    List.of()
            );
        }
    }
}
