package com.lumiere.api.catalog.dto;

import jakarta.validation.constraints.NotBlank;

public record BrandRequest(@NotBlank String name) {
}
