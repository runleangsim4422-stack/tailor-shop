package com.leangsim.tailorshop.service;

import com.leangsim.tailorshop.dto.common.ApiResponse;
import com.leangsim.tailorshop.dto.common.PageResponse;
import com.leangsim.tailorshop.dto.common.SearchCriteria;
import com.leangsim.tailorshop.dto.category.CategoryDto;

public interface CategoryService {
    ApiResponse<CategoryDto> createCategory(com.leangsim.tailorshop.dto.category.CategoryCreateDto dto);
    ApiResponse<CategoryDto> updateCategory(Long id, com.leangsim.tailorshop.dto.category.CategoryUpdateDto dto);
    ApiResponse<Void> deleteCategory(Long id);
    ApiResponse<CategoryDto> getCategoryById(Long id);
    ApiResponse<PageResponse<CategoryDto>> getAllCategories(SearchCriteria criteria);
}