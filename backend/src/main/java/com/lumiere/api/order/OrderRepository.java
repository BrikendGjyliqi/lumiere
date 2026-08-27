package com.lumiere.api.order;

import com.lumiere.api.reports.projection.RevenuePeriod;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<Order, UUID>, JpaSpecificationExecutor<Order> {

    Page<Order> findByUserIdOrderByCreatedAtDesc(UUID userId, Pageable pageable);

    Optional<Order> findByIdAndUserId(UUID id, UUID userId);

    @Query(value = "SELECT nextval('order_number_seq')", nativeQuery = true)
    Long nextOrderNumberSequence();

    @Query("SELECT o.userId AS userId, COUNT(o) AS orderCount, SUM(o.total) AS totalSpent " +
            "FROM Order o WHERE o.userId IN :userIds GROUP BY o.userId")
    List<CustomerOrderStats> sumStatsByUserIds(@Param("userIds") List<UUID> userIds);

    @Query("SELECT COALESCE(SUM(o.total), 0) FROM Order o " +
            "WHERE o.status NOT IN :excludedStatuses AND o.createdAt >= :from AND o.createdAt < :to")
    BigDecimal sumRevenue(@Param("excludedStatuses") List<OrderStatus> excludedStatuses,
                           @Param("from") OffsetDateTime from, @Param("to") OffsetDateTime to);

    @Query("SELECT COUNT(o) FROM Order o WHERE o.createdAt >= :from AND o.createdAt < :to")
    long countOrders(@Param("from") OffsetDateTime from, @Param("to") OffsetDateTime to);

    long countByStatus(OrderStatus status);

    @Query(value = "SELECT date_trunc(:granularity, created_at) AS period, SUM(total) AS revenue " +
            "FROM orders WHERE status NOT IN :excludedStatuses AND created_at >= :from AND created_at < :to " +
            "GROUP BY period ORDER BY period", nativeQuery = true)
    List<RevenuePeriod> revenueSeries(@Param("granularity") String granularity,
                                       @Param("excludedStatuses") List<String> excludedStatuses,
                                       @Param("from") OffsetDateTime from, @Param("to") OffsetDateTime to);

    // Sum, across all non-cancelled orders, of (total - amount paid) wherever that's positive —
    // i.e. total outstanding receivables right now (not scoped to a date range).
    @Query(value = "SELECT COALESCE(SUM(remaining), 0) FROM (" +
            "  SELECT o.id, o.total - COALESCE(SUM(p.amount), 0) AS remaining " +
            "  FROM orders o LEFT JOIN payments p ON p.order_id = o.id " +
            "  WHERE o.status <> 'CANCELLED' " +
            "  GROUP BY o.id, o.total " +
            "  HAVING o.total - COALESCE(SUM(p.amount), 0) > 0" +
            ") sub", nativeQuery = true)
    BigDecimal sumOutstandingPayments();

    List<Order> findTop20ByOrderByCreatedAtDesc();
}
