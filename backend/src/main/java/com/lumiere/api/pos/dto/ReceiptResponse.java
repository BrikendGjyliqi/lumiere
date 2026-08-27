package com.lumiere.api.pos.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record ReceiptResponse(
        UUID saleId,
        String saleNumber,
        String storeName,
        String storeAddress,
        String cashierName,
        String customerName,
        List<SaleItemResponse> items,
        BigDecimal subtotal,
        BigDecimal discount,
        BigDecimal vatTotal,
        BigDecimal total,
        List<SalePaymentResponse> payments,
        BigDecimal totalPaid,
        BigDecimal changeDue,
        OffsetDateTime createdAt
) {
}
