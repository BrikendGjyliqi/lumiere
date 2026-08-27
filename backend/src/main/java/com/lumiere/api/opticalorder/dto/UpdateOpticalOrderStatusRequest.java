package com.lumiere.api.opticalorder.dto;

import com.lumiere.api.opticalorder.OpticalOrderStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateOpticalOrderStatusRequest(
        @NotNull OpticalOrderStatus status,
        String note
) {
}
