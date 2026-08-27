package com.lumiere.api.pos;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface RefundRepository extends JpaRepository<Refund, UUID> {
    List<Refund> findBySaleIdOrderByCreatedAtAsc(UUID saleId);
}
