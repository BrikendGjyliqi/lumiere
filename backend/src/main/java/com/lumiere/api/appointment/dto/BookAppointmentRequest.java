package com.lumiere.api.appointment.dto;

import com.lumiere.api.appointment.AppointmentType;
import jakarta.validation.constraints.NotNull;

import java.time.OffsetDateTime;

public record BookAppointmentRequest(
        @NotNull AppointmentType type,
        @NotNull OffsetDateTime scheduledAt,
        Integer durationMinutes,
        String notes
) {
}
