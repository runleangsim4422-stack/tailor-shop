package com.leangsim.tailorshop.repository;

import com.leangsim.tailorshop.entity.TailoringOrderStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TailoringOrderStatusHistoryRepository extends JpaRepository<TailoringOrderStatusHistory, Long>, JpaSpecificationExecutor<TailoringOrderStatusHistory> {
}