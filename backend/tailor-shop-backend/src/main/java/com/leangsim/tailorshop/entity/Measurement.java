package com.leangsim.tailorshop.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Customer measurement record. Each record is immutable in history —
 * new measurements are always appended, never overwrite old ones.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "measurements", indexes = {
        @Index(name = "idx_measurements_customer", columnList = "customer_id"),
        @Index(name = "idx_measurements_name", columnList = "measurement_name")
})
public class Measurement extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(name = "measurement_name", nullable = false, length = 100)
    private String measurementName;

    @Column(name = "shoulder_width")
    private BigDecimal shoulderWidth;
    @Column(name = "chest")
    private BigDecimal chest;
    @Column(name = "waist")
    private BigDecimal waist;
    @Column(name = "hip")
    private BigDecimal hip;
    @Column(name = "neck")
    private BigDecimal neck;
    @Column(name = "sleeve_length")
    private BigDecimal sleeveLength;
    @Column(name = "shirt_length")
    private BigDecimal shirtLength;
    @Column(name = "armhole")
    private BigDecimal armhole;
    @Column(name = "bicep")
    private BigDecimal bicep;
    @Column(name = "wrist")
    private BigDecimal wrist;
    @Column(name = "pants_waist")
    private BigDecimal pantsWaist;
    @Column(name = "pants_hip")
    private BigDecimal pantsHip;
    @Column(name = "pants_length")
    private BigDecimal pantsLength;
    @Column(name = "thigh")
    private BigDecimal thigh;
    @Column(name = "knee")
    private BigDecimal knee;
    @Column(name = "bottom")
    private BigDecimal bottom;
    @Column(name = "inseam")
    private BigDecimal inseam;
    @Column(name = "rise")
    private BigDecimal rise;

    @Column(name = "note")
    private String note;

    @OneToMany(mappedBy = "measurement", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<TailoringOrder> tailoringOrders = new ArrayList<>();

    public void addOrder(TailoringOrder order) {
        if (!this.tailoringOrders.contains(order)) {
            this.tailoringOrders.add(order);
            order.setMeasurement(this);
        }
    }
}