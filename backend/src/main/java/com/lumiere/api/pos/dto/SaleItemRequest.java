package com.lumiere.api.pos.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public record SaleItemRequest(
        @NotNull UUID productId,
        @Min(1) int quantity,
        @DecimalMin(value = "0.00") BigDecimal discount
) {
}
