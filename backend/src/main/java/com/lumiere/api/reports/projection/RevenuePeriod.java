package com.lumiere.api.reports.projection;

import java.math.BigDecimal;
import java.time.Instant;

public interface RevenuePeriod {
    Instant getPeriod();

    BigDecimal getRevenue();
}
