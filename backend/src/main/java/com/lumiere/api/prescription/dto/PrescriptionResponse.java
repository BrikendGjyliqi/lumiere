package com.lumiere.api.prescription.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record PrescriptionResponse(
        UUID id,
        UUID customerId,
        String customerName,
        String doctorName,
        LocalDate issuedAt,

        BigDecimal odSph, BigDecimal odCyl, Integer odAxis, BigDecimal odAdd,
        BigDecimal odPd, BigDecimal odPrism, String odBase,

        BigDecimal osSph, BigDecimal osCyl, Integer osAxis, BigDecimal osAdd,
        BigDecimal osPd, BigDecimal osPrism, String osBase,

        BigDecimal binocularPd, BigDecimal nearPd, BigDecimal segmentHeight,
        BigDecimal vertexDistance, BigDecimal pantoscopicAngle, BigDecimal faceFormAngle,

        String notes,
        OffsetDateTime createdAt
) {
}
