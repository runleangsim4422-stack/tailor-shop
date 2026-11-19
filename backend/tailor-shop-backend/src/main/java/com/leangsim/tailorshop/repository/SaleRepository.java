package com.leangsim.tailorshop.repository;

import com.leangsim.tailorshop.entity.Sale;
import com.leangsim.tailorshop.enums.PaymentStatus;
import com.leangsim.tailorshop.enums.SaleStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface SaleRepository extends JpaRepository<Sale, Long>, JpaSpecificationExecutor<Sale> {

    Optional<Sale> findByInvoiceNumber(String invoiceNumber);

    List<Sale> findBySellerIdOrderByCreatedAtDesc(Long sellerId);

    List<Sale> findByPaymentStatusOrderByCreatedAtDesc(PaymentStatus paymentStatus);

    List<Sale> findBySaleStatusOrderByCreatedAtDesc(SaleStatus saleStatus);

    List<Sale> findByCustomerIdOrderByCreatedAtDesc(Long customerId);

}