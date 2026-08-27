package com.lumiere.api.pos.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record PosProductSummary(
        UUID id,
        String name,
        String sku,
        String barcode,
        BigDecimal sellingPrice,
        BigDecimal vatRate,
        int stockQuantity,
        String imageUrl
) {
}
