package com.lumiere.api.lens.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record LensPublicResponse(
        UUID id,
        String manufacturer,
        String brand,
        String lensType,
        String material,
        String design,
        BigDecimal diameter,
        BigDecimal baseCurve,
        BigDecimal sellingPrice,
        List<LensImageSummary> images
) {
}
