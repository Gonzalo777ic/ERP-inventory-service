package com.valeerp.mrp;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public final class MrpReplenishmentDtos {

    private MrpReplenishmentDtos() {
    }

    public record FinishedDemandRequest(
            @NotNull Long productId,
            @Min(0) int projectedQuantity
    ) {
    }

    public record PlanRequest(
            @NotEmpty @Valid List<FinishedDemandRequest> finishedDemands
    ) {
    }

    public record FinishedPlanLine(
            Long productId,
            String sku,
            String name,
            Long bomId,
            String bomCode,
            int projectedQuantity,
            boolean hasRecipe
    ) {
    }

    public record ComponentWearLine(
            Long productId,
            String sku,
            String name,
            int requiredQuantity,
            int onHandQuantity,
            int shortageQuantity
    ) {
    }

    public record PlanResponse(
            int lookbackMonthsHint,
            List<FinishedPlanLine> finished,
            List<ComponentWearLine> components
    ) {
    }
}
