package com.lumiere.api.prescription;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PrescriptionRepository extends JpaRepository<Prescription, UUID> {

    List<Prescription> findByCustomerIdOrderByIssuedAtDescCreatedAtDesc(UUID customerId);
}
