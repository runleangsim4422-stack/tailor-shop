package com.leangsim.tailorshop.service.impl;

import com.leangsim.tailorshop.dto.common.ApiResponse;
import com.leangsim.tailorshop.dto.common.PageResponse;
import com.leangsim.tailorshop.dto.common.SearchCriteria;
import com.leangsim.tailorshop.dto.payment.PaymentDto;
import com.leangsim.tailorshop.dto.payment.PaymentCreateDto;
import com.leangsim.tailorshop.dto.payment.PaymentUpdateDto;
import com.leangsim.tailorshop.entity.Payment;
import com.leangsim.tailorshop.mapper.PaymentMapper;
import com.leangsim.tailorshop.repository.PaymentRepository;
import com.leangsim.tailorshop.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final PaymentMapper paymentMapper;

    @Override
    @Transactional
    public ApiResponse<PaymentDto> createPayment(PaymentCreateDto dto) {
        Payment payment = new Payment();
        payment.setPaymentNumber(generatePaymentNumber());
        payment.setReferenceType(dto.getReferenceType());
        payment.setReferenceId(dto.getReferenceId());
        payment.setPaymentMethod(dto.getPaymentMethod());
        payment.setAmount(dto.getAmount());
        payment.setNote(dto.getNote());
        payment.setCreatedAt(Instant.now());
        Payment savedPayment = paymentRepository.save(payment);
        return ApiResponse.success("Payment created successfully", paymentMapper.toDto(savedPayment));
    }

    @Override
    @Transactional
    public ApiResponse<PaymentDto> updatePayment(Long id, PaymentUpdateDto dto) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
        payment.setAmount(dto.getAmount());
        payment.setNote(dto.getNote());
        Payment savedPayment = paymentRepository.save(payment);
        return ApiResponse.success("Payment updated successfully", paymentMapper.toDto(savedPayment));
    }

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<PaymentDto> getPaymentById(Long id) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
        return ApiResponse.success("Payment retrieved successfully", paymentMapper.toDto(payment));
    }

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<PageResponse<PaymentDto>> getAllPayments(SearchCriteria criteria) {
        Pageable pageable = criteria == null ? PageRequest.of(0, 20) : PageRequest.of(criteria.getPage() != null ? criteria.getPage() : 0, criteria.getSize() != null ? criteria.getSize() : 20);
        Page<Payment> page = paymentRepository.findAll(pageable);
        PageResponse<PaymentDto> response = new PageResponse<>(
                page.getContent().stream().map(paymentMapper::toDto).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
        return ApiResponse.success("Payments retrieved successfully", response);
    }

    private String generatePaymentNumber() {
        return "PAY-" + java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
    }
}