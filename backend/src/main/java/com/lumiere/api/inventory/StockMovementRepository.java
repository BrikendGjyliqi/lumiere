package com.lumiere.api.inventory;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface StockMovementRepository extends JpaRepository<StockMovement, UUID>, JpaSpecificationExecutor<StockMovement> {

    Page<StockMovement> findByProductIdOrderByCreatedAtDesc(UUID productId, Pageable pageable);

    @Query("SELECT sm.product.id AS productId, SUM(sm.quantityChange) AS total " +
            "FROM StockMovement sm GROUP BY sm.product.id")
    List<ProductStockTotal> sumQuantityChangeByProduct();

    List<StockMovement> findTop20ByOrderByCreatedAtDesc();
}
