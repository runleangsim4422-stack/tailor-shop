package com.leangsim.tailorshop.service;

import com.leangsim.tailorshop.dto.common.ApiResponse;
import com.leangsim.tailorshop.dto.common.PageResponse;
import com.leangsim.tailorshop.dto.common.SearchCriteria;
import com.leangsim.tailorshop.dto.brand.BrandDto;

public interface BrandService {
    ApiResponse<BrandDto> createBrand(com.leangsim.tailorshop.dto.brand.BrandCreateDto dto);
    ApiResponse<BrandDto> updateBrand(Long id, com.leangsim.tailorshop.dto.brand.BrandUpdateDto dto);
    ApiResponse<Void> deleteBrand(Long id);
    ApiResponse<BrandDto> getBrandById(Long id);
    ApiResponse<PageResponse<BrandDto>> getAllBrands(SearchCriteria criteria);
}