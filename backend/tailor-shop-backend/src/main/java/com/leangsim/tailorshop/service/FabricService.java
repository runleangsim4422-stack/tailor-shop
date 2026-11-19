package com.leangsim.tailorshop.service;

import com.leangsim.tailorshop.dto.common.ApiResponse;
import com.leangsim.tailorshop.dto.common.PageResponse;
import com.leangsim.tailorshop.dto.common.SearchCriteria;
import com.leangsim.tailorshop.dto.fabric.FabricDto;
import com.leangsim.tailorshop.dto.fabric.FabricCreateDto;
import com.leangsim.tailorshop.dto.fabric.FabricUpdateDto;

public interface FabricService {
    ApiResponse<FabricDto> createFabric(FabricCreateDto dto);
    ApiResponse<FabricDto> updateFabric(Long id, FabricUpdateDto dto);
    ApiResponse<Void> deleteFabric(Long id);
    ApiResponse<FabricDto> getFabricById(Long id);
    ApiResponse<PageResponse<FabricDto>> getAllFabrics(SearchCriteria criteria);
    ApiResponse<PageResponse<FabricDto>> findBySupplier(Long supplierId, SearchCriteria criteria);
    ApiResponse<Void> stockIn(Long fabricId, java.math.BigDecimal quantity, String note);
    ApiResponse<Void> stockOut(Long fabricId, java.math.BigDecimal quantity, String note);
}