package com.lumiere.api.catalog.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record ProductResponse(
        UUID id,
        String sku,
        String barcode,
        String name,
        String description,
        BrandSummary brand,
        CategorySummary category,
        BigDecimal purchasePrice,
        BigDecimal sellingPrice,
        BigDecimal vatRate,
        String gender,
        int stockQuantity,
        int minStock,
        boolean active,
        List<String> imageUrls,
        List<ProductImageSummary> images,
        FrameDetailsResponse frameDetails,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
