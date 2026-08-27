package com.lumiere.api.appointment;

import org.springframework.data.jpa.domain.Specification;

import java.time.OffsetDateTime;

public final class AppointmentSpecifications {

    private AppointmentSpecifications() {
    }

    public static Specification<Appointment> status(AppointmentStatus status) {
        return (root, query, cb) -> cb.equal(root.get("status"), status);
    }

    public static Specification<Appointment> type(AppointmentType type) {
        return (root, query, cb) -> cb.equal(root.get("type"), type);
    }

    public static Specification<Appointment> scheduledFrom(OffsetDateTime from) {
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("scheduledAt"), from);
    }

    public static Specification<Appointment> scheduledTo(OffsetDateTime to) {
        return (root, query, cb) -> cb.lessThan(root.get("scheduledAt"), to);
    }
}
