package com.lumiere.api.opticalorder;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OpticalOrderRepository extends JpaRepository<OpticalOrder, UUID>, JpaSpecificationExecutor<OpticalOrder> {

    List<OpticalOrder> findByCustomerIdOrderByCreatedAtDesc(UUID customerId);

    Optional<OpticalOrder> findByIdAndCustomerId(UUID id, UUID customerId);

    @Query(value = "SELECT nextval('optical_order_number_seq')", nativeQuery = true)
    Long nextOrderNumberSequence();
}
