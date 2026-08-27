package com.lumiere.api.address.dto;

import java.util.UUID;

public record AddressResponse(
        UUID id,
        String label,
        String fullName,
        String phone,
        String street,
        String city,
        String postalCode,
        String country,
        boolean isDefault
) {
}
