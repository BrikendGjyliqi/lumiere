package com.lumiere.api.opticalorder.dto;

import com.lumiere.api.lens.dto.LensCoatingResponse;
import com.lumiere.api.lens.dto.LensResponse;
import com.lumiere.api.order.dto.PaymentResponse;
import com.lumiere.api.prescription.dto.PrescriptionResponse;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record OpticalOrderResponse(
        UUID id,
        String orderNumber,
        String status,
        UUID customerId,
        String customerName,
        String customerEmail,
        FrameSummary frame,
        PrescriptionResponse prescription,
        LensResponse rightLens,
        LensResponse leftLens,
        List<LensCoatingResponse> coatings,
        BigDecimal total,
        BigDecimal depositPaid,
        BigDecimal totalPaid,
        BigDecimal remaining,
        String notes,
        List<OpticalOrderStatusHistoryResponse> statusHistory,
        List<PaymentResponse> payments,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
