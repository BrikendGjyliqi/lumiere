package com.lumiere.api.inventory.dto;

import java.math.BigDecimal;

public record InventorySummaryResponse(
        long totalProducts,
        long inStock,
        long lowStock,
        long outOfStock,
        BigDecimal inventoryValue
) {
}
