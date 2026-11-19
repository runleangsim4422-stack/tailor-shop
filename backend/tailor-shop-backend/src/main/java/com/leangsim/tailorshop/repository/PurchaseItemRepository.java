package com.leangsim.tailorshop.repository;

import com.leangsim.tailorshop.entity.PurchaseItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface PurchaseItemRepository extends JpaRepository<PurchaseItem, Long>, JpaSpecificationExecutor<PurchaseItem> {
}