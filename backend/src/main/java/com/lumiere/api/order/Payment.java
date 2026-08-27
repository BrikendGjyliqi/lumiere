package com.lumiere.api.order;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "payments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Payment {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private Order order;

    // Exactly one of order/opticalOrder is set — enforced by chk_payments_single_reference
    // in V6, so this one table serves both regular and optical orders.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "optical_order_id")
    private com.lumiere.api.opticalorder.OpticalOrder opticalOrder;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    private String method;

    @Column(name = "paid_at")
    private OffsetDateTime paidAt;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @PrePersist
    void onCreate() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        if (paidAt == null) {
            paidAt = OffsetDateTime.now();
        }
    }
}
