package com.leangsim.tailorshop.repository;

import com.leangsim.tailorshop.entity.TailoringOrder;
import com.leangsim.tailorshop.entity.TailoringOrderStatusHistory;
import com.leangsim.tailorshop.enums.OrderPriority;
import com.leangsim.tailorshop.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface TailoringOrderRepository extends JpaRepository<TailoringOrder, Long>, JpaSpecificationExecutor<TailoringOrder> {

    // Load customer, tailor, measurement in the same query (fixes LazyInitializationException + N+1)
    @Override
    @EntityGraph(attributePaths = {"customer", "tailor", "measurement"})
    Page<TailoringOrder> findAll(Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"customer", "tailor", "measurement"})
    List<TailoringOrder> findAll();

    Optional<TailoringOrder> findByOrderNumber(String orderNumber);

    List<TailoringOrder> findByCustomerIdOrderByCreatedAtDesc(Long customerId);

    List<TailoringOrder> findByTailorIdOrderByCreatedAtDesc(Long tailorId);

    List<TailoringOrder> findByMeasurementIdAndCustomerId(Long measurementId, Long customerId);

    List<TailoringOrder> findByStatusOrderByCreatedAtDesc(OrderStatus status);

    List<TailoringOrder> findByPriorityOrderByCreatedAtDesc(OrderPriority priority);

    List<TailoringOrder> findByDeadlineBefore(Instant deadline);

    List<TailoringOrder> findByStatusInOrderByCreatedAtDesc(List<OrderStatus> statuses);
}