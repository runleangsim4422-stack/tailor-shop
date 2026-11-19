package com.leangsim.tailorshop.service;

import com.leangsim.tailorshop.dto.common.ApiResponse;
import com.leangsim.tailorshop.dto.common.PageResponse;
import com.leangsim.tailorshop.dto.common.SearchCriteria;
import com.leangsim.tailorshop.dto.sale.*;

public interface SaleService {
    ApiResponse<SaleDto> createSale(SaleCreateDto dto);
    ApiResponse<SaleDto> updateSale(Long id, SaleUpdateDto dto);
    ApiResponse<Void> cancelSale(Long id);
    ApiResponse<SaleDto> getSaleById(Long id);
    ApiResponse<PageResponse<SaleDto>> getAllSales(SearchCriteria criteria);
}