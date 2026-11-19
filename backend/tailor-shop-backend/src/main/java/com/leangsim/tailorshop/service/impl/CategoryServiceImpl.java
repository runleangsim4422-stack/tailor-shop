package com.leangsim.tailorshop.service.impl;

import com.leangsim.tailorshop.dto.common.ApiResponse;
import com.leangsim.tailorshop.dto.common.PageResponse;
import com.leangsim.tailorshop.dto.common.SearchCriteria;
import com.leangsim.tailorshop.dto.category.CategoryDto;
import com.leangsim.tailorshop.entity.Category;
import com.leangsim.tailorshop.mapper.CategoryMapper;
import com.leangsim.tailorshop.repository.CategoryRepository;
import com.leangsim.tailorshop.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    @Override
    @Transactional
    public ApiResponse<CategoryDto> createCategory(com.leangsim.tailorshop.dto.category.CategoryCreateDto dto) {
        if (categoryRepository.findByName(dto.getName()).isPresent()) {
            throw new RuntimeException("Category already exists");
        }
        Category category = new Category();
        category.setName(dto.getName());
        category.setDescription(dto.getDescription());
        Category savedCategory = categoryRepository.save(category);
        return ApiResponse.success("Category created successfully", categoryMapper.toDto(savedCategory));
    }

    @Override
    @Transactional
    public ApiResponse<CategoryDto> updateCategory(Long id, com.leangsim.tailorshop.dto.category.CategoryUpdateDto dto) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found"));
        category.setName(dto.getName());
        category.setDescription(dto.getDescription());
        Category savedCategory = categoryRepository.save(category);
        return ApiResponse.success("Category updated successfully", categoryMapper.toDto(savedCategory));
    }

    @Override
    @Transactional
    public ApiResponse<Void> deleteCategory(Long id) {
        if (!categoryRepository.existsById(id)) {
            throw new RuntimeException("Category not found");
        }
        categoryRepository.deleteById(id);
        return ApiResponse.success("Category deleted successfully", null);
    }

    @Override
    public ApiResponse<CategoryDto> getCategoryById(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found"));
        return ApiResponse.success("Category retrieved successfully", categoryMapper.toDto(category));
    }

    @Override
    public ApiResponse<PageResponse<CategoryDto>> getAllCategories(SearchCriteria criteria) {
        Pageable pageable = criteria == null ? PageRequest.of(0, 20) : PageRequest.of(criteria.getPage() != null ? criteria.getPage() : 0, criteria.getSize() != null ? criteria.getSize() : 20);
        Page<Category> page = categoryRepository.findAll(pageable);
        PageResponse<CategoryDto> response = new PageResponse<>(
                page.getContent().stream().map(categoryMapper::toDto).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
        return ApiResponse.success("Categories retrieved successfully", response);
    }
}