package com.lumiere.api.reports.dto;

import java.math.BigDecimal;

public record DashboardSummaryResponse(
        BigDecimal todayRevenue,
        BigDecimal todayRevenuePrevious,
        BigDecimal monthRevenue,
        BigDecimal monthRevenuePrevious,
        long ordersToday,
        long ordersTodayPrevious,
        long ordersMonth,
        long ordersMonthPrevious,
        long pendingOrders,
        long lowStockCount,
        long outOfStockCount,
        long customerCount,
        long customerCountPrevious,
        BigDecimal outstandingPayments,
        BigDecimal grossProfitMonth,
        BigDecimal grossProfitMonthPrevious
) {
}
