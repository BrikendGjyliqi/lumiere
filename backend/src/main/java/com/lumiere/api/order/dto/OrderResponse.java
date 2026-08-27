package com.lumiere.api.order.dto;

import com.lumiere.api.address.dto.AddressResponse;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record OrderResponse(
        UUID id,
        String orderNumber,
        String status,
        UUID userId,
        String customerName,
        String customerEmail,
        BigDecimal subtotal,
        BigDecimal discount,
        BigDecimal vatTotal,
        BigDecimal shippingFee,
        BigDecimal total,
        UUID shippingAddressId,
        AddressResponse shippingAddress,
        String notes,
        List<OrderItemResponse> items,
        List<OrderStatusHistoryResponse> statusHistory,
        List<PaymentResponse> payments,
        BigDecimal totalPaid,
        BigDecimal remaining,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
