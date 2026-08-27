package com.lumiere.api.reports.dto;

import java.time.OffsetDateTime;

public record ActivityItemResponse(String type, String message, OffsetDateTime timestamp) {
}
