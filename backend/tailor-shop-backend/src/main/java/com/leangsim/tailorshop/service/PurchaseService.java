package com.leangsim.tailorshop.service;

import com.leangsim.tailorshop.dto.common.ApiResponse;
import com.leangsim.tailorshop.dto.common.PageResponse;
import com.leangsim.tailorshop.dto.common.SearchCriteria;
import com.leangsim.tailorshop.dto.purchase.PurchaseDto;
import com.leangsim.tailorshop.dto.purchase.PurchaseCreateDto;
import com.leangsim.tailorshop.dto.purchase.PurchaseUpdateDto;

public interface PurchaseService {
    ApiResponse<PurchaseDto> createPurchase(PurchaseCreateDto dto);
    ApiResponse<PurchaseDto> updatePurchase(Long id, PurchaseUpdateDto dto);
    ApiResponse<Void> deletePurchase(Long id);
    ApiResponse<PurchaseDto> getPurchaseById(Long id);
    ApiResponse<PageResponse<PurchaseDto>> getAllPurchases(SearchCriteria criteria);
    ApiResponse<PurchaseDto> receivePurchase(Long id);
}