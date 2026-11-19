package com.leangsim.tailorshop.controller;

import com.leangsim.tailorshop.dto.common.ApiResponse;
import com.leangsim.tailorshop.dto.common.PageResponse;
import com.leangsim.tailorshop.dto.common.SearchCriteria;
import com.leangsim.tailorshop.dto.payment.*;
import com.leangsim.tailorshop.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
@Tag(name = "Payment", description = "Payment management API")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    public ResponseEntity<ApiResponse<PaymentDto>> create(@RequestBody PaymentCreateDto dto) {
        return ResponseEntity.ok(paymentService.createPayment(dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PaymentDto>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(paymentService.getPaymentById(id));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<PaymentDto>>> getAll(SearchCriteria criteria) {
        return ResponseEntity.ok(paymentService.getAllPayments(criteria));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<PaymentDto>> update(@PathVariable Long id, @RequestBody PaymentUpdateDto dto) {
        return ResponseEntity.ok(paymentService.updatePayment(id, dto));
    }
}