package com.lumiere.api.order;

import org.springframework.data.jpa.domain.Specification;

import java.util.Collection;
import java.util.UUID;

public final class OrderSpecifications {

    private OrderSpecifications() {
    }

    public static Specification<Order> status(OrderStatus status) {
        return (root, query, cb) -> cb.equal(root.get("status"), status);
    }

    public static Specification<Order> orderNumberContains(String q) {
        return (root, query, cb) -> cb.like(cb.lower(root.get("orderNumber")), "%" + q.toLowerCase() + "%");
    }

    public static Specification<Order> userIdIn(Collection<UUID> userIds) {
        return (root, query, cb) -> root.get("userId").in(userIds);
    }
}
