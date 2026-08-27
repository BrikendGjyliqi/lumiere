package com.lumiere.api.order.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record OrderListItem(
        UUID id,
        String orderNumber,
        String status,
        String customerName,
        String customerEmail,
        BigDecimal total,
        BigDecimal totalPaid,
        OffsetDateTime createdAt
) {
}
