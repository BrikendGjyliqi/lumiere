package com.lumiere.api.inventory.dto;

import java.util.UUID;

public record StockAdjustResponse(
        UUID productId,
        int newStockQuantity,
        StockMovementResponse movement
) {
}
