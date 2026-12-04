package com.valeerp.procurement;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public final class PurchaseRequirementCommands {

    private PurchaseRequirementCommands() {
    }

    public record Create(
            @NotNull Long legalEntityId,
            @NotNull Long businessUnitId,
            @NotBlank String description
    ) {
    }

    public record Rewrite(@NotBlank String description) {
    }

    public record Cancel(String reason) {
    }

    public record LinkOrder(@NotNull Long purchaseOrderId) {
    }

    public record LinkRequirement(@NotNull Long requirementId) {
    }
}
