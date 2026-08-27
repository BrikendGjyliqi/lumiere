package com.lumiere.api.opticalorder.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record FrameSummary(
        UUID id,
        String name,
        String sku,
        BigDecimal sellingPrice,
        int stockQuantity,
        String imageUrl
) {
}
