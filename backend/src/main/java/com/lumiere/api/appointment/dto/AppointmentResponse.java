package com.lumiere.api.appointment.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record AppointmentResponse(
        UUID id,
        UUID customerId,
        String customerName,
        String customerEmail,
        String type,
        OffsetDateTime scheduledAt,
        int durationMinutes,
        String status,
        String notes,
        OffsetDateTime createdAt
) {
}
