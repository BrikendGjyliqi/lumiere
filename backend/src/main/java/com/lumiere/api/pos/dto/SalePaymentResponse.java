package com.lumiere.api.pos.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record SalePaymentResponse(
        UUID id,
        BigDecimal amount,
        String method,
        OffsetDateTime paidAt
) {
}
