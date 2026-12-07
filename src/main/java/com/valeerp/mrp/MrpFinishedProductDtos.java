package com.valeerp.mrp;

import java.util.List;

public final class MrpFinishedProductDtos {

    private MrpFinishedProductDtos() {
    }

    public record FinishedProductResponse(
            Long productId,
            String sku,
            String name,
            String productType,
            boolean hasActiveRecipe,
            Long activeBomId,
            String activeBomCode,
            int recipeComponentCount,
            int onHandQuantity
    ) {
    }

    public record FinishedProductListResponse(
            int lookbackMonthsHint,
            List<FinishedProductResponse> products
    ) {
    }
}
