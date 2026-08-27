package com.lumiere.api.reports.projection;

import java.math.BigDecimal;
import java.util.UUID;

public interface TopProductStat {
    UUID getProductId();

    String getProductName();

    Long getTotalQuantity();

    BigDecimal getTotalRevenue();
}
