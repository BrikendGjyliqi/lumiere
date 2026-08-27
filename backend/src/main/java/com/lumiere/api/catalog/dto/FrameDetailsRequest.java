package com.lumiere.api.catalog.dto;

public record FrameDetailsRequest(
        String color,
        String size,
        String bridge,
        String temple,
        String material,
        String shape
) {
}
