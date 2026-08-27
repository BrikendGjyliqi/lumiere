package com.lumiere.api.pos.dto;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;
import java.util.UUID;

public record RefundSaleRequest(
        @NotEmpty List<UUID> saleItemIds,
        String reason
) {
}
