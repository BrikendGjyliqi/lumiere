package com.lumiere.api.lens.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record LensCoatingResponse(
        UUID id,
        String name,
        BigDecimal extraPrice
) {
}
