package com.leangsim.tailorshop.entity;

import com.leangsim.tailorshop.enums.Gender;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Customer of the tailor shop.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "customers", indexes = {
        @Index(name = "idx_customers_code", columnList = "customer_code"),
        @Index(name = "idx_customers_phone", columnList = "phone"),
        @Index(name = "idx_customers_name", columnList = "name")
})
public class Customer extends BaseEntity {

    @Column(name = "customer_code", nullable = false, unique = true)
    private String customerCode;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "phone", nullable = false)
    private String phone;

    @Column(name = "email", length = 100)
    private String email;

    @Column(name = "address")
    private String address;

    @Enumerated(EnumType.STRING)
    @Column(name = "gender", nullable = false)
    private Gender gender;

    @Column(name = "note")
    private String note;

    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Measurement> measurements = new ArrayList<>();

    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<TailoringOrder> tailoringOrders = new ArrayList<>();

    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Sale> sales = new ArrayList<>();

    public void addMeasurement(Measurement measurement) {
        if (!this.measurements.contains(measurement)) {
            this.measurements.add(measurement);
            measurement.setCustomer(this);
        }
    }

    public void addOrder(TailoringOrder order) {
        if (!this.tailoringOrders.contains(order)) {
            this.tailoringOrders.add(order);
            order.setCustomer(this);
        }
    }

    public void addSale(Sale sale) {
        if (!this.sales.contains(sale)) {
            this.sales.add(sale);
            sale.setCustomer(this);
        }
    }
}