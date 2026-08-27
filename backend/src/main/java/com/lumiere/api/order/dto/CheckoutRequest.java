package com.lumiere.api.order.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CheckoutRequest(
        @NotNull UUID shippingAddressId,
        String notes
) {
}
