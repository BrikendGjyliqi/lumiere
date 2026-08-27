package com.lumiere.api.opticalorder.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record CreateOpticalOrderRequest(
        @NotNull UUID customerId,
        @NotNull UUID frameProductId,
        UUID prescriptionId,
        @NotNull UUID rightLensId,
        @NotNull UUID leftLensId,
        List<UUID> coatingIds,
        @DecimalMin(value = "0.00") BigDecimal depositPaid,
        String notes
) {
}
