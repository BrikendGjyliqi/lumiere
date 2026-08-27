package com.lumiere.api.reports.dto;

import java.math.BigDecimal;

public record NamedSalesStatResponse(String name, BigDecimal revenue, long quantity) {
}
