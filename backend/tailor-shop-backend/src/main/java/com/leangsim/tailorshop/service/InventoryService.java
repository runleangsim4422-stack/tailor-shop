package com.leangsim.tailorshop.service;

import com.leangsim.tailorshop.dto.common.ApiResponse;
import com.leangsim.tailorshop.dto.inventory.InventoryTransactionDto;
import com.leangsim.tailorshop.dto.inventory.StockAdjustmentRequest;
import com.leangsim.tailorshop.dto.inventory.StockInRequest;
import com.leangsim.tailorshop.dto.inventory.StockOutRequest;
import com.leangsim.tailorshop.entity.InventoryTransaction;

import java.util.List;

public interface InventoryService {
    ApiResponse<InventoryTransactionDto> stockIn(StockInRequest request);
    ApiResponse<InventoryTransactionDto> stockOut(StockOutRequest request);
    ApiResponse<InventoryTransactionDto> adjustStock(StockAdjustmentRequest request);
    ApiResponse<InventoryTransactionDto> recordDamage(Long productId, int quantity, String note);
    ApiResponse<InventoryTransactionDto> recordReturn(Long productId, int quantity, String note);
    ApiResponse<java.util.List<InventoryTransactionDto>> getTransactionsByProductId(Long productId);
    ApiResponse<java.util.List<InventoryTransactionDto>> getTransactionsByReference(String referenceType, Long referenceId);
}