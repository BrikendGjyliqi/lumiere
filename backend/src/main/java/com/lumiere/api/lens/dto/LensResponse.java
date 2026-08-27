package com.lumiere.api.lens.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record LensResponse(
        UUID id,
        String manufacturer,
        String brand,
        String lensType,
        String material,
        String design,
        BigDecimal diameter,
        BigDecimal baseCurve,
        BigDecimal purchasePrice,
        BigDecimal sellingPrice,
        UUID supplierId,
        boolean active,
        OffsetDateTime createdAt,
        List<LensImageSummary> images
) {
}
