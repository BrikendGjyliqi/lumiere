package com.lumiere.api.order.dto;

import com.lumiere.api.order.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateStatusRequest(
        @NotNull OrderStatus status,
        String note
) {
}
