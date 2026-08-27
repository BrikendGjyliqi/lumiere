package com.lumiere.api.pos.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record SaleResponse(
        UUID id,
        String saleNumber,
        String status,
        UUID cashierId,
        String cashierName,
        UUID customerId,
        String customerName,
        BigDecimal subtotal,
        BigDecimal discount,
        BigDecimal vatTotal,
        BigDecimal total,
        BigDecimal totalPaid,
        BigDecimal changeDue,
        BigDecimal totalRefunded,
        List<SaleItemResponse> items,
        List<SalePaymentResponse> payments,
        OffsetDateTime createdAt
) {
}
