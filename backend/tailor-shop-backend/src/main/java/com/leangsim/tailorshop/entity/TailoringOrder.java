package com.leangsim.tailorshop.entity;

import com.leangsim.tailorshop.enums.OrderPriority;
import com.leangsim.tailorshop.enums.OrderStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Tailoring order — core business entity.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "tailoring_orders", indexes = {
        @Index(name = "idx_orders_number", columnList = "order_number"),
        @Index(name = "idx_orders_customer", columnList = "customer_id"),
        @Index(name = "idx_orders_tailor", columnList = "tailor_id"),
        @Index(name = "idx_orders_measurement", columnList = "measurement_id"),
        @Index(name = "idx_orders_fabric", columnList = "fabric_id"),
        @Index(name = "idx_orders_status", columnList = "status"),
        @Index(name = "idx_orders_deadline", columnList = "deadline")
})
public class TailoringOrder extends BaseEntity {

    @Column(name = "order_number", nullable = false, unique = true)
    private String orderNumber;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tailor_id")
    private User tailor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "measurement_id")
    private Measurement measurement;

    @Column(name = "garment_type", nullable = false, length = 100)
    private String garmentType;

    @Column(name = "fabric_id")
    private Long fabricId;

    @Column(name = "color", length = 50)
    private String color;

    @Column(name = "style", length = 100)
    private String style;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "quantity", nullable = false)
    private int quantity;

    @Column(name = "unit_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    @Column(name = "total_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalPrice;

    @Column(name = "deposit", nullable = false, precision = 12, scale = 2)
    private BigDecimal deposit;

    @Column(name = "remaining_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal remainingAmount;

    @Column(name = "deadline", nullable = false)
    private Instant deadline;

    @Enumerated(EnumType.STRING)
    @Column(name = "priority", nullable = false)
    private OrderPriority priority = OrderPriority.NORMAL;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private OrderStatus status = OrderStatus.PENDING;

    @Column(name = "note")
    private String note;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @OneToMany(mappedBy = "tailoringOrder", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Payment> payments = new ArrayList<>();

    @OneToMany(mappedBy = "tailoringOrder", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<TailoringOrderStatusHistory> statusHistory = new ArrayList<>();

    public void addPayment(Payment payment) {
        if (!this.payments.contains(payment)) {
            this.payments.add(payment);
            payment.setTailoringOrder(this);
        }
    }

    public void addStatusHistory(TailoringOrderStatusHistory history) {
        if (!this.statusHistory.contains(history)) {
            this.statusHistory.add(history);
            history.setTailoringOrder(this);
        }
    }
}