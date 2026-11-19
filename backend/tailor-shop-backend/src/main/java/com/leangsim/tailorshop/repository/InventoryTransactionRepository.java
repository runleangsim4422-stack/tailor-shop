package com.leangsim.tailorshop.repository;

import com.leangsim.tailorshop.entity.InventoryTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface InventoryTransactionRepository extends JpaRepository<InventoryTransaction, Long>, JpaSpecificationExecutor<InventoryTransaction> {

    java.util.List<InventoryTransaction> findByProductIdOrderByCreatedAtDesc(Long productId);

    java.util.List<InventoryTransaction> findByReferenceTypeAndReferenceId(String referenceType, Long referenceId);
}