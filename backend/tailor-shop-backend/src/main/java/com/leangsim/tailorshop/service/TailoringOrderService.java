package com.leangsim.tailorshop.service;

import com.leangsim.tailorshop.dto.common.ApiResponse;
import com.leangsim.tailorshop.dto.common.PageResponse;
import com.leangsim.tailorshop.dto.common.SearchCriteria;
import com.leangsim.tailorshop.dto.tailoring.*;

import java.math.BigDecimal;
import java.util.List;

public interface TailoringOrderService {
    ApiResponse<TailoringOrderDto> createOrder(TailoringOrderCreateDto dto);
    ApiResponse<TailoringOrderDto> updateOrder(Long id, TailoringOrderUpdateDto dto);
    ApiResponse<Void> deleteOrder(Long id);
    ApiResponse<TailoringOrderDto> getOrderById(Long id);
    ApiResponse<PageResponse<TailoringOrderDto>> getAllOrders(SearchCriteria criteria);
    ApiResponse<TailoringOrderDto> assignTailor(Long id, Long tailorId);
    ApiResponse<TailoringOrderDto> changeStatus(Long id, OrderStatusChangeDto dto);
    ApiResponse<TailoringOrderDto> addPayment(Long id, BigDecimal amount);
    ApiResponse<BigDecimal> calculateBalance(Long id);
    ApiResponse<PageResponse<TailoringOrderDto>> searchOrders(TailoringOrderSearchDto dto);
}