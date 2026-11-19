package com.leangsim.tailorshop.service;

import com.leangsim.tailorshop.dto.common.ApiResponse;
import com.leangsim.tailorshop.dto.common.PageResponse;
import com.leangsim.tailorshop.dto.common.SearchCriteria;
import com.leangsim.tailorshop.dto.expense.ExpenseDto;
import com.leangsim.tailorshop.dto.expense.ExpenseCreateDto;
import com.leangsim.tailorshop.dto.expense.ExpenseUpdateDto;

public interface ExpenseService {
    ApiResponse<ExpenseDto> createExpense(ExpenseCreateDto dto);
    ApiResponse<ExpenseDto> updateExpense(Long id, ExpenseUpdateDto dto);
    ApiResponse<Void> deleteExpense(Long id);
    ApiResponse<ExpenseDto> getExpenseById(Long id);
    ApiResponse<PageResponse<ExpenseDto>> getAllExpenses(SearchCriteria criteria);
}