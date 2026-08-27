package com.lumiere.api.opticalorder.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record OpticalOrderStatusHistoryResponse(
        String status,
        UUID changedBy,
        String changedByEmail,
        OffsetDateTime changedAt,
        String note
) {
}
