package com.leangsim.tailorshop.repository;

import com.leangsim.tailorshop.entity.FabricTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface FabricTransactionRepository extends JpaRepository<FabricTransaction, Long>, JpaSpecificationExecutor<FabricTransaction> {
}