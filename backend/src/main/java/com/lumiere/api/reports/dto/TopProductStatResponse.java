package com.lumiere.api.reports.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record TopProductStatResponse(UUID productId, String productName, long quantity, BigDecimal revenue) {
}
