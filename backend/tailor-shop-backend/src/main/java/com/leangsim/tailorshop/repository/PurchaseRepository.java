package com.leangsim.tailorshop.repository;

import com.leangsim.tailorshop.entity.Purchase;
import com.leangsim.tailorshop.enums.PaymentStatus;
import com.leangsim.tailorshop.enums.PurchaseStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface PurchaseRepository extends JpaRepository<Purchase, Long>, JpaSpecificationExecutor<Purchase> {

    Optional<Purchase> findByPurchaseNumber(String purchaseNumber);

    List<Purchase> findBySupplierIdOrderByPurchaseDateDesc(Long supplierId);

    List<Purchase> findByPurchaseStatusOrderByPurchaseDateDesc(PurchaseStatus status);

    List<Purchase> findByPaymentStatusOrderByPurchaseDateDesc(PaymentStatus paymentStatus);
}