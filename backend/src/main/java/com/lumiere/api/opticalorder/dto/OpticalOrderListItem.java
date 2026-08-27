package com.lumiere.api.opticalorder.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record OpticalOrderListItem(
        UUID id,
        String orderNumber,
        String status,
        String customerName,
        String customerEmail,
        String frameName,
        BigDecimal total,
        BigDecimal totalPaid,
        OffsetDateTime createdAt
) {
}
