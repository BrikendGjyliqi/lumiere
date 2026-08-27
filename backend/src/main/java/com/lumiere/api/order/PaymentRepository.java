package com.lumiere.api.order;

import com.lumiere.api.reports.projection.NamedSalesStat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public interface PaymentRepository extends JpaRepository<Payment, UUID> {

    List<Payment> findByOrderIdOrderByPaidAtAsc(UUID orderId);

    List<Payment> findByOpticalOrderIdOrderByPaidAtAsc(UUID opticalOrderId);

    default BigDecimal sumPaidForOrder(UUID orderId) {
        return findByOrderIdOrderByPaidAtAsc(orderId).stream()
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    default BigDecimal sumPaidForOpticalOrder(UUID opticalOrderId) {
        return findByOpticalOrderIdOrderByPaidAtAsc(opticalOrderId).stream()
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Query("SELECT COALESCE(p.method, 'UNKNOWN') AS name, SUM(p.amount) AS revenue, COUNT(p) AS quantity " +
            "FROM Payment p WHERE p.paidAt >= :from AND p.paidAt < :to " +
            "GROUP BY COALESCE(p.method, 'UNKNOWN') ORDER BY SUM(p.amount) DESC")
    List<NamedSalesStat> salesByPaymentMethod(@Param("from") OffsetDateTime from, @Param("to") OffsetDateTime to);
}
