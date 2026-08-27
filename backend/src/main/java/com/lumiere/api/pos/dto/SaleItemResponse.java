package com.lumiere.api.pos.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record SaleItemResponse(
        UUID id,
        UUID productId,
        String productName,
        BigDecimal unitPrice,
        int quantity,
        BigDecimal discount,
        BigDecimal lineTotal,
        boolean refunded
) {
}
