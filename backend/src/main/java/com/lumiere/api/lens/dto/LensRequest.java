package com.lumiere.api.lens.dto;

import com.lumiere.api.lens.LensType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public record LensRequest(
        String manufacturer,
        String brand,
        @NotNull LensType lensType,
        String material,
        String design,
        BigDecimal diameter,
        BigDecimal baseCurve,
        BigDecimal purchasePrice,
        @NotNull @DecimalMin(value = "0.00") BigDecimal sellingPrice,
        UUID supplierId,
        Boolean active
) {
}
