package com.lumiere.api.prescription.dto;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record PrescriptionCreateRequest(
        @NotNull UUID customerId,
        String doctorName,
        @NotNull LocalDate issuedAt,

        BigDecimal odSph, BigDecimal odCyl, Integer odAxis, BigDecimal odAdd,
        BigDecimal odPd, BigDecimal odPrism, String odBase,

        BigDecimal osSph, BigDecimal osCyl, Integer osAxis, BigDecimal osAdd,
        BigDecimal osPd, BigDecimal osPrism, String osBase,

        BigDecimal binocularPd, BigDecimal nearPd, BigDecimal segmentHeight,
        BigDecimal vertexDistance, BigDecimal pantoscopicAngle, BigDecimal faceFormAngle,

        String notes
) {
}
