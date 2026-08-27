package com.lumiere.api.order.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record OrderStatusHistoryResponse(
        String status,
        UUID changedBy,
        String changedByEmail,
        OffsetDateTime changedAt,
        String note
) {
}
