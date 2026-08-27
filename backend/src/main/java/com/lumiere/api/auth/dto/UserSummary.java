package com.lumiere.api.auth.dto;

import java.util.UUID;

public record UserSummary(
        UUID id,
        String email,
        String firstName,
        String lastName,
        String role
) {
}
