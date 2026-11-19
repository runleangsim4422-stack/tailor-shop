package com.leangsim.tailorshop.entity;

import com.leangsim.tailorshop.enums.OrderStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

/**
 * Immutable history record for every tailoring order status change.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "tailoring_order_status_history", indexes = {
        @Index(name = "idx_status_history_order", columnList = "tailoring_order_id"),
        @Index(name = "idx_status_history_changed_at", columnList = "changed_at")
})
public class TailoringOrderStatusHistory extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tailoring_order_id", nullable = false)
    private TailoringOrder tailoringOrder;

    @Enumerated(EnumType.STRING)
    @Column(name = "old_status")
    private OrderStatus oldStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "new_status", nullable = false)
    private OrderStatus newStatus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "changed_by")
    private User changedBy;

    @Column(name = "note")
    private String note;

    @Column(name = "changed_at", nullable = false)
    private Instant changedAt;
}