package com.leangsim.tailorshop.entity;

import com.leangsim.tailorshop.enums.FabricTransactionType;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Immutable record of fabric stock movement.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "fabric_transactions", indexes = {
        @Index(name = "idx_fabric_transaction_fabric", columnList = "fabric_id"),
        @Index(name = "idx_fabric_transaction_reference", columnList = "reference_type, reference_id"),
        @Index(name = "idx_fabric_transaction_created_at", columnList = "created_at")
})
public class FabricTransaction extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "fabric_id", nullable = false)
    private Fabric fabric;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private FabricTransactionType type;

    @Column(name = "quantity", nullable = false)
    private BigDecimal quantity;

    @Column(name = "previous_quantity", nullable = false)
    private BigDecimal previousQuantity;

    @Column(name = "new_quantity", nullable = false)
    private BigDecimal newQuantity;

    @Column(name = "reference_type", length = 100)
    private String referenceType;

    @Column(name = "reference_id")
    private Long referenceId;

    @Column(name = "note")
    private String note;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
}