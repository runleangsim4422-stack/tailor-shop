package com.leangsim.tailorshop.entity;

import com.leangsim.tailorshop.enums.SupplierStatus;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Supplier of fabrics and materials.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "suppliers", indexes = {
        @Index(name = "idx_suppliers_code", columnList = "supplier_code"),
        @Index(name = "idx_suppliers_name", columnList = "name"),
        @Index(name = "idx_suppliers_phone", columnList = "phone")
})
public class Supplier extends BaseEntity {

    @Column(name = "supplier_code", nullable = false, unique = true)
    private String supplierCode;

    @Column(name = "name", nullable = false, length = 200)
    private String name;

    @Column(name = "company_name", length = 200)
    private String companyName;

    @Column(name = "phone", nullable = false)
    private String phone;

    @Column(name = "email", length = 100)
    private String email;

    @Column(name = "address")
    private String address;

    @Column(name = "note")
    private String note;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private SupplierStatus status = SupplierStatus.ACTIVE;

    @OneToMany(mappedBy = "supplier", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Fabric> fabrics = new ArrayList<>();

    @OneToMany(mappedBy = "supplier", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Purchase> purchases = new ArrayList<>();

    public void addFabric(Fabric fabric) {
        if (!this.fabrics.contains(fabric)) {
            this.fabrics.add(fabric);
            fabric.setSupplier(this);
        }
    }

    public void addPurchase(Purchase purchase) {
        if (!this.purchases.contains(purchase)) {
            this.purchases.add(purchase);
            purchase.setSupplier(this);
        }
    }
}