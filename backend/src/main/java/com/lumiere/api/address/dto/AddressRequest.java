package com.lumiere.api.address.dto;

import jakarta.validation.constraints.NotBlank;

public record AddressRequest(
        String label,
        @NotBlank String fullName,
        @NotBlank String phone,
        @NotBlank String street,
        @NotBlank String city,
        String postalCode,
        @NotBlank String country,
        Boolean isDefault
) {
}
