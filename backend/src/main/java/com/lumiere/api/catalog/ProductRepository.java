package com.lumiere.api.catalog;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductRepository extends JpaRepository<Product, UUID>, JpaSpecificationExecutor<Product> {

    // Locks the row for the duration of the caller's transaction so concurrent stock
    // adjustments on the same product serialize instead of racing on a lost update.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Product p WHERE p.id = :id")
    Optional<Product> findByIdForUpdate(@Param("id") UUID id);

    @Query("SELECT COUNT(p) FROM Product p WHERE p.active = true")
    long countActive();

    @Query("SELECT COUNT(p) FROM Product p WHERE p.active = true AND p.stockQuantity = 0")
    long countOutOfStock();

    @Query("SELECT COUNT(p) FROM Product p WHERE p.active = true AND p.stockQuantity > 0 AND p.stockQuantity <= p.minStock")
    long countLowStockExcludingOutOfStock();

    @Query("SELECT COALESCE(SUM(p.purchasePrice * p.stockQuantity), 0) FROM Product p " +
            "WHERE p.active = true AND p.purchasePrice IS NOT NULL")
    BigDecimal sumInventoryValue();

    @Query("SELECT p FROM Product p WHERE p.active = true AND p.stockQuantity <= p.minStock ORDER BY p.stockQuantity ASC")
    List<Product> findLowStock();

    @Query("SELECT p FROM Product p WHERE p.active = true AND p.stockQuantity = 0")
    List<Product> findOutOfStock();

    Optional<Product> findByBarcodeAndActiveTrue(String barcode);

    List<Product> findTop20ByActiveTrueAndNameContainingIgnoreCaseOrderByNameAsc(String name);
}
