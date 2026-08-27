package com.lumiere.api.pos.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.Valid;

import java.util.List;
import java.util.UUID;

public record CompleteSaleRequest(
        UUID customerId,
        // When resuming a held sale, pass its id here — the same Sale row transitions
        // HELD -> COMPLETED instead of a new one being created.
        UUID heldSaleId,
        @NotEmpty @Valid List<@NotNull SaleItemRequest> items,
        @NotEmpty @Valid List<@NotNull SalePaymentRequest> payments
) {
}
