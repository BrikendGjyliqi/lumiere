package com.lumiere.api.appointment;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public interface AppointmentRepository extends JpaRepository<Appointment, UUID>, JpaSpecificationExecutor<Appointment> {

    List<Appointment> findByScheduledAtBetweenAndStatusNot(OffsetDateTime from, OffsetDateTime to, AppointmentStatus excludedStatus);

    List<Appointment> findByCustomerIdOrderByScheduledAtDesc(UUID customerId);
}
