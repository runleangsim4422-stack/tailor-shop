package com.leangsim.tailorshop.entity;

import com.leangsim.tailorshop.enums.FabricStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Fabric inventory used for tailoring orders.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "fabrics", indexes = {
        @Index(name = "idx_fabrics_code", columnList = "fabric_code"),
        @Index(name = "idx_fabrics_supplier", columnList = "supplier_id"),
        @Index(name = "idx_fabrics_material", columnList = "material"),
        @Index(name = "idx_fabrics_color", columnList = "color")
})
public class Fabric extends BaseEntity {

    @Column(name = "fabric_code", nullable = false, unique = true)
    private String fabricCode;

    @Column(name = "name", nullable = false, length = 200)
    private String name;

    @Column(name = "material", nullable = false, length = 100)
    private String material;

    @Column(name = "color", nullable = false, length = 50)
    private String color;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;

    @Column(name = "cost_per_meter", nullable = false, precision = 12, scale = 2)
    private BigDecimal costPerMeter;

    @Column(name = "available_meter", nullable = false)
    private BigDecimal availableMeter;

    @Column(name = "minimum_meter", nullable = false)
    private BigDecimal minimumMeter;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private FabricStatus status = FabricStatus.ACTIVE;

    @Column(name = "note")
    private String note;

    @OneToMany(mappedBy = "fabric", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<FabricTransaction> fabricTransactions = new ArrayList<>();

    // NO tailoringOrders list — TailoringOrder uses Long fabricId, not Fabric entity
    // NO addFabricTransaction / addTailoringOrder methods
}