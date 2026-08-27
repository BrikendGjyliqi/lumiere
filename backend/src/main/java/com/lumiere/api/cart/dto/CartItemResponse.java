package com.lumiere.api.cart.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record CartItemResponse(
        UUID productId,
        String productName,
        String imageUrl,
        BigDecimal sellingPrice,
        int quantity,
        int availableStock,
        BigDecimal lineTotal,
        boolean active
) {
}
