package com.leangsim.tailorshop.repository;

import com.leangsim.tailorshop.entity.Payment;
import com.leangsim.tailorshop.enums.PaymentType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long>, JpaSpecificationExecutor<Payment> {

    // Load createdBy in the same query (fixes LazyInitializationException + N+1)
    @Override
    @EntityGraph(attributePaths = {"createdBy"})
    Page<Payment> findAll(Pageable pageable);

    Optional<Payment> findByReferenceTypeAndReferenceId(PaymentType referenceType, Long referenceId);

    List<Payment> findBySaleId(Long saleId);

    List<Payment> findByTailoringOrderId(Long tailoringOrderId);
}