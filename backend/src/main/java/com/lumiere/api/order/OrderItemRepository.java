package com.lumiere.api.order;

import com.lumiere.api.reports.projection.NamedSalesStat;
import com.lumiere.api.reports.projection.TopProductStat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public interface OrderItemRepository extends JpaRepository<OrderItem, UUID> {

    List<OrderItem> findByOrderId(UUID orderId);

    @Query(value = "SELECT oi.product_id AS productId, MAX(oi.product_name_snapshot) AS productName, " +
            "SUM(oi.quantity) AS totalQuantity, SUM(oi.line_total) AS totalRevenue " +
            "FROM order_items oi JOIN orders o ON o.id = oi.order_id " +
            "WHERE o.status NOT IN :excludedStatuses AND o.created_at >= :from AND o.created_at < :to " +
            "GROUP BY oi.product_id ORDER BY SUM(oi.quantity) DESC LIMIT :limit", nativeQuery = true)
    List<TopProductStat> topProductsByQuantity(@Param("excludedStatuses") List<String> excludedStatuses,
                                                @Param("from") OffsetDateTime from, @Param("to") OffsetDateTime to,
                                                @Param("limit") int limit);

    @Query(value = "SELECT oi.product_id AS productId, MAX(oi.product_name_snapshot) AS productName, " +
            "SUM(oi.quantity) AS totalQuantity, SUM(oi.line_total) AS totalRevenue " +
            "FROM order_items oi JOIN orders o ON o.id = oi.order_id " +
            "WHERE o.status NOT IN :excludedStatuses AND o.created_at >= :from AND o.created_at < :to " +
            "GROUP BY oi.product_id ORDER BY SUM(oi.line_total) DESC LIMIT :limit", nativeQuery = true)
    List<TopProductStat> topProductsByRevenue(@Param("excludedStatuses") List<String> excludedStatuses,
                                               @Param("from") OffsetDateTime from, @Param("to") OffsetDateTime to,
                                               @Param("limit") int limit);

    @Query(value = "SELECT c.name AS name, SUM(oi.line_total) AS revenue, SUM(oi.quantity) AS quantity " +
            "FROM order_items oi " +
            "JOIN orders o ON o.id = oi.order_id " +
            "JOIN products p ON p.id = oi.product_id " +
            "JOIN categories c ON c.id = p.category_id " +
            "WHERE o.status NOT IN :excludedStatuses AND o.created_at >= :from AND o.created_at < :to " +
            "GROUP BY c.name ORDER BY revenue DESC", nativeQuery = true)
    List<NamedSalesStat> salesByCategory(@Param("excludedStatuses") List<String> excludedStatuses,
                                          @Param("from") OffsetDateTime from, @Param("to") OffsetDateTime to);

    @Query(value = "SELECT COALESCE(b.name, 'No Brand') AS name, SUM(oi.line_total) AS revenue, SUM(oi.quantity) AS quantity " +
            "FROM order_items oi " +
            "JOIN orders o ON o.id = oi.order_id " +
            "JOIN products p ON p.id = oi.product_id " +
            "LEFT JOIN brands b ON b.id = p.brand_id " +
            "WHERE o.status NOT IN :excludedStatuses AND o.created_at >= :from AND o.created_at < :to " +
            "GROUP BY COALESCE(b.name, 'No Brand') ORDER BY revenue DESC", nativeQuery = true)
    List<NamedSalesStat> salesByBrand(@Param("excludedStatuses") List<String> excludedStatuses,
                                       @Param("from") OffsetDateTime from, @Param("to") OffsetDateTime to);

    // Approximation: uses each product's CURRENT purchase_price rather than the price at time
    // of sale (purchase price isn't snapshotted onto order_items, unlike selling price), so
    // gross profit for older orders will drift if a product's cost has changed since.
    @Query(value = "SELECT COALESCE(SUM((oi.unit_price_snapshot - COALESCE(p.purchase_price, 0)) * oi.quantity), 0) " +
            "FROM order_items oi " +
            "JOIN orders o ON o.id = oi.order_id " +
            "JOIN products p ON p.id = oi.product_id " +
            "WHERE o.status NOT IN :excludedStatuses AND o.created_at >= :from AND o.created_at < :to", nativeQuery = true)
    BigDecimal sumGrossProfit(@Param("excludedStatuses") List<String> excludedStatuses,
                              @Param("from") OffsetDateTime from, @Param("to") OffsetDateTime to);
}
