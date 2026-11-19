package com.leangsim.tailorshop.service;

import com.leangsim.tailorshop.dto.common.ApiResponse;
import com.leangsim.tailorshop.dto.common.PageResponse;
import com.leangsim.tailorshop.dto.common.SearchCriteria;
import com.leangsim.tailorshop.dto.supplier.SupplierDto;
import com.leangsim.tailorshop.dto.supplier.SupplierCreateDto;
import com.leangsim.tailorshop.dto.supplier.SupplierUpdateDto;

public interface SupplierService {
    ApiResponse<SupplierDto> createSupplier(SupplierCreateDto dto);
    ApiResponse<SupplierDto> updateSupplier(Long id, SupplierUpdateDto dto);
    ApiResponse<Void> deleteSupplier(Long id);
    ApiResponse<SupplierDto> getSupplierById(Long id);
    ApiResponse<PageResponse<SupplierDto>> getAllSuppliers(SearchCriteria criteria);
}