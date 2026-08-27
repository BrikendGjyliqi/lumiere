package com.lumiere.api.order.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record PaymentResponse(
        UUID id,
        BigDecimal amount,
        String method,
        OffsetDateTime paidAt,
        String notes
) {
}
