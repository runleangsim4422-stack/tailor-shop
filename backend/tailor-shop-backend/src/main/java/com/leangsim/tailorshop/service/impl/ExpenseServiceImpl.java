package com.leangsim.tailorshop.service.impl;

import com.leangsim.tailorshop.dto.common.ApiResponse;
import com.leangsim.tailorshop.dto.common.PageResponse;
import com.leangsim.tailorshop.dto.common.SearchCriteria;
import com.leangsim.tailorshop.dto.expense.ExpenseDto;
import com.leangsim.tailorshop.dto.expense.ExpenseCreateDto;
import com.leangsim.tailorshop.dto.expense.ExpenseUpdateDto;
import com.leangsim.tailorshop.entity.Expense;
import com.leangsim.tailorshop.mapper.ExpenseMapper;
import com.leangsim.tailorshop.repository.ExpenseRepository;
import com.leangsim.tailorshop.service.ExpenseService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class ExpenseServiceImpl implements ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final ExpenseMapper expenseMapper;

    @Override
    @Transactional
    public ApiResponse<ExpenseDto> createExpense(ExpenseCreateDto dto) {
        Expense expense = expenseMapper.toEntity(dto);
        expense.setExpenseNumber(generateExpenseNumber());
        expense.setCreatedAt(java.time.Instant.now());
        expense.setUpdatedAt(java.time.Instant.now());
        Expense savedExpense = expenseRepository.save(expense);
        return ApiResponse.success("Expense created successfully", expenseMapper.toDto(savedExpense));
    }

    @Override
    @Transactional
    public ApiResponse<ExpenseDto> updateExpense(Long id, ExpenseUpdateDto dto) {
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Expense not found"));
        expenseMapper.updateEntityFromDto(dto, expense);
        expense.setUpdatedAt(java.time.Instant.now());
        Expense savedExpense = expenseRepository.save(expense);
        return ApiResponse.success("Expense updated successfully", expenseMapper.toDto(savedExpense));
    }

    @Override
    @Transactional
    public ApiResponse<Void> deleteExpense(Long id) {
        if (!expenseRepository.existsById(id)) {
            throw new RuntimeException("Expense not found");
        }
        expenseRepository.deleteById(id);
        return ApiResponse.success("Expense deleted successfully", null);
    }

    @Override
    public ApiResponse<ExpenseDto> getExpenseById(Long id) {
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Expense not found"));
        return ApiResponse.success("Expense retrieved successfully", expenseMapper.toDto(expense));
    }

    @Override
    public ApiResponse<PageResponse<ExpenseDto>> getAllExpenses(SearchCriteria criteria) {
        Pageable pageable = criteria == null ? PageRequest.of(0, 20) : PageRequest.of(criteria.getPage() != null ? criteria.getPage() : 0, criteria.getSize() != null ? criteria.getSize() : 20);
        Page<Expense> page = expenseRepository.findAll(pageable);
        PageResponse<ExpenseDto> response = new PageResponse<>(
                page.getContent().stream().map(expenseMapper::toDto).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
        return ApiResponse.success("Expenses retrieved successfully", response);
    }

    private String generateExpenseNumber() {
        return "EXP-" + java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
    }
}