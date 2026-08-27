package com.lumiere.api.inventory.dto;

import com.lumiere.api.inventory.MovementType;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record StockAdjustRequest(
        @NotNull UUID productId,
        @NotNull Integer quantityChange,
        @NotNull MovementType type,
        String reason,
        Boolean allowNegative
) {
}
