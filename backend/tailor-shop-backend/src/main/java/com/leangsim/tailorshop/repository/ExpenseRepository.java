package com.leangsim.tailorshop.repository;

import com.leangsim.tailorshop.entity.Expense;
import com.leangsim.tailorshop.entity.User;
import com.leangsim.tailorshop.enums.ExpenseCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long>, JpaSpecificationExecutor<Expense> {

    List<Expense> findByCategoryOrderByExpenseDateDesc(ExpenseCategory category);

    List<Expense> findByCreatedByOrderByCreatedAtDesc(User user);

    List<Expense> findByExpenseDateBetween(Instant dateFrom, Instant dateTo);
}