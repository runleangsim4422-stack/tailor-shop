package com.leangsim.tailorshop.service;

import com.leangsim.tailorshop.dto.common.ApiResponse;
import com.leangsim.tailorshop.dto.common.PageResponse;
import com.leangsim.tailorshop.dto.common.SearchCriteria;
import com.leangsim.tailorshop.dto.payment.PaymentDto;
import com.leangsim.tailorshop.dto.payment.PaymentCreateDto;
import com.leangsim.tailorshop.dto.payment.PaymentUpdateDto;

public interface PaymentService {
    ApiResponse<PaymentDto> createPayment(PaymentCreateDto dto);
    ApiResponse<PaymentDto> updatePayment(Long id, PaymentUpdateDto dto);
    ApiResponse<PaymentDto> getPaymentById(Long id);
    ApiResponse<PageResponse<PaymentDto>> getAllPayments(SearchCriteria criteria);
}