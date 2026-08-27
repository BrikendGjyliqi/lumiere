package com.lumiere.api.user.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record CustomerSummary(
        UUID id,
        String email,
        String firstName,
        String lastName,
        String phone,
        OffsetDateTime createdAt,
        long orderCount,
        BigDecimal totalSpent
) {
}
