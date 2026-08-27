package com.lumiere.api.order;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface OrderStatusHistoryRepository extends JpaRepository<OrderStatusHistory, UUID> {

    List<OrderStatusHistory> findByOrderIdOrderByChangedAtAsc(UUID orderId);

    // Excludes PENDING — that's the "order placed" row already surfaced as an ORDER_CREATED
    // activity item, so including it here would double up the same event in the feed.
    List<OrderStatusHistory> findTop20ByStatusNotOrderByChangedAtDesc(OrderStatus status);
}
