package com.lumiere.api.inventory.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record StockMovementResponse(
        UUID id,
        UUID productId,
        String productName,
        String productSku,
        int quantityChange,
        String type,
        String reason,
        String referenceType,
        UUID referenceId,
        UUID performedBy,
        String performedByEmail,
        OffsetDateTime createdAt
) {
}
