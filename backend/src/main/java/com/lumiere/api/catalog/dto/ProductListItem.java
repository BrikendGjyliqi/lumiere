package com.lumiere.api.catalog.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductListItem(
        UUID id,
        String name,
        String sku,
        BrandSummary brand,
        CategorySummary category,
        BigDecimal sellingPrice,
        String gender,
        int stockQuantity,
        boolean active,
        String imageUrl
) {
}
