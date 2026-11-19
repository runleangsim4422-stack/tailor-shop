package com.leangsim.tailorshop.service.impl;

import com.leangsim.tailorshop.dto.common.ApiResponse;
import com.leangsim.tailorshop.dto.common.PageResponse;
import com.leangsim.tailorshop.dto.common.SearchCriteria;
import com.leangsim.tailorshop.dto.supplier.SupplierDto;
import com.leangsim.tailorshop.dto.supplier.SupplierCreateDto;
import com.leangsim.tailorshop.dto.supplier.SupplierUpdateDto;
import com.leangsim.tailorshop.entity.Supplier;
import com.leangsim.tailorshop.mapper.SupplierMapper;
import com.leangsim.tailorshop.repository.SupplierRepository;
import com.leangsim.tailorshop.service.SupplierService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class SupplierServiceImpl implements SupplierService {

    private final SupplierRepository supplierRepository;
    private final SupplierMapper supplierMapper;

    @Override
    @Transactional
    public ApiResponse<SupplierDto> createSupplier(SupplierCreateDto dto) {
        if (supplierRepository.existsBySupplierCode(dto.getSupplierCode())) {
            throw new RuntimeException("Supplier code already exists");
        }
        Supplier supplier = supplierMapper.toEntity(dto);
        Supplier savedSupplier = supplierRepository.save(supplier);
        return ApiResponse.success("Supplier created successfully", supplierMapper.toDto(savedSupplier));
    }

    @Override
    @Transactional
    public ApiResponse<SupplierDto> updateSupplier(Long id, SupplierUpdateDto dto) {
        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Supplier not found"));
        supplierMapper.updateEntityFromDto(dto, supplier);
        Supplier savedSupplier = supplierRepository.save(supplier);
        return ApiResponse.success("Supplier updated successfully", supplierMapper.toDto(savedSupplier));
    }

    @Override
    @Transactional
    public ApiResponse<Void> deleteSupplier(Long id) {
        if (!supplierRepository.existsById(id)) {
            throw new RuntimeException("Supplier not found");
        }
        supplierRepository.deleteById(id);
        return ApiResponse.success("Supplier deleted successfully", null);
    }

    @Override
    public ApiResponse<SupplierDto> getSupplierById(Long id) {
        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Supplier not found"));
        return ApiResponse.success("Supplier retrieved successfully", supplierMapper.toDto(supplier));
    }

    @Override
    public ApiResponse<PageResponse<SupplierDto>> getAllSuppliers(SearchCriteria criteria) {
        Pageable pageable = buildPageable(criteria);
        Page<Supplier> page = supplierRepository.findAll(pageable);
        PageResponse<SupplierDto> response = new PageResponse<>(
                page.getContent().stream().map(supplierMapper::toDto).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
        return ApiResponse.success("Suppliers retrieved successfully", response);
    }

    private Pageable buildPageable(SearchCriteria criteria) {
        if (criteria == null) {
            return PageRequest.of(0, 20);
        }
        Sort sort = Sort.unsorted();
        if (criteria.getSort() != null && !criteria.getSort().isBlank()) {
            sort = Sort.by(criteria.getSort());
        }
        return PageRequest.of(criteria.getPage() != null ? criteria.getPage() : 0,
                criteria.getSize() != null ? criteria.getSize() : 20, sort);
    }
}