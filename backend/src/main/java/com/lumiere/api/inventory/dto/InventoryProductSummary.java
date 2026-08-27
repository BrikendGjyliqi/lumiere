package com.lumiere.api.inventory.dto;

import java.util.UUID;

public record InventoryProductSummary(
        UUID id,
        String name,
        String sku,
        int stockQuantity,
        int minStock,
        String categoryName,
        String imageUrl
) {
}
