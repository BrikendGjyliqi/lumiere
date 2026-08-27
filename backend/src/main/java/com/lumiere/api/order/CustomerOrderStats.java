package com.lumiere.api.order;

import java.math.BigDecimal;
import java.util.UUID;

public interface CustomerOrderStats {
    UUID getUserId();

    Long getOrderCount();

    BigDecimal getTotalSpent();
}
