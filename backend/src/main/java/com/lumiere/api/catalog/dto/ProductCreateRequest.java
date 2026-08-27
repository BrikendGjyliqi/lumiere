package com.lumiere.api.catalog.dto;

import com.lumiere.api.catalog.Gender;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductCreateRequest(
        String sku,
        String barcode,
        @NotBlank String name,
        String description,
        UUID brandId,
        @NotNull UUID categoryId,
        BigDecimal purchasePrice,
        @NotNull BigDecimal sellingPrice,
        BigDecimal vatRate,
        Gender gender,
        Integer stockQuantity,
        Integer minStock,
        Boolean active,
        FrameDetailsRequest frameDetails
) {
}
