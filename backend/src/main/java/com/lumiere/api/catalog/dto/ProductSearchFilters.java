package com.lumiere.api.catalog.dto;

import com.lumiere.api.catalog.Gender;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductSearchFilters(
        String categorySlug,
        UUID brandId,
        Gender gender,
        String q,
        BigDecimal minPrice,
        BigDecimal maxPrice,
        String sort
) {
}
