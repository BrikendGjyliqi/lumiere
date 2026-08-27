package com.lumiere.api.reports.projection;

import java.math.BigDecimal;

// Shared shape for "sales grouped by X.name" reports (category, brand, payment method).
public interface NamedSalesStat {
    String getName();

    BigDecimal getRevenue();

    Long getQuantity();
}
