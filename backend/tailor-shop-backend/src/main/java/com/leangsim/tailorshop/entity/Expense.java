package com.leangsim.tailorshop.entity;

import com.leangsim.tailorshop.enums.ExpenseCategory;
import com.leangsim.tailorshop.enums.PaymentMethod;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Shop expense record.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "expenses", indexes = {
        @Index(name = "idx_expenses_number", columnList = "expense_number"),
        @Index(name = "idx_expenses_category", columnList = "category"),
        @Index(name = "idx_expenses_date", columnList = "expense_date")
})
public class Expense extends BaseEntity {

    @Column(name = "expense_number", nullable = false, unique = true)
    private String expenseNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false)
    private ExpenseCategory category;

    @Column(name = "amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(name = "description")
    private String description;

    @Column(name = "expense_date", nullable = false)
    private Instant expenseDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method")
    private PaymentMethod paymentMethod;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;
}