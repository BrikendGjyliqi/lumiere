package com.lumiere.api.opticalorder;

import org.springframework.data.jpa.domain.Specification;

import java.util.Collection;
import java.util.UUID;

public final class OpticalOrderSpecifications {

    private OpticalOrderSpecifications() {
    }

    public static Specification<OpticalOrder> status(OpticalOrderStatus status) {
        return (root, query, cb) -> cb.equal(root.get("status"), status);
    }

    public static Specification<OpticalOrder> orderNumberContains(String q) {
        return (root, query, cb) -> cb.like(cb.lower(root.get("orderNumber")), "%" + q.toLowerCase() + "%");
    }

    public static Specification<OpticalOrder> customerIdIn(Collection<UUID> customerIds) {
        return (root, query, cb) -> root.get("customerId").in(customerIds);
    }
}
