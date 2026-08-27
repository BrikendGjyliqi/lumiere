package com.lumiere.api.inventory;

import org.springframework.data.jpa.domain.Specification;

import java.util.UUID;

public final class StockMovementSpecifications {

    private StockMovementSpecifications() {
    }

    public static Specification<StockMovement> productId(UUID productId) {
        return (root, query, cb) -> cb.equal(root.get("product").get("id"), productId);
    }

    public static Specification<StockMovement> type(MovementType type) {
        return (root, query, cb) -> cb.equal(root.get("type"), type);
    }
}
