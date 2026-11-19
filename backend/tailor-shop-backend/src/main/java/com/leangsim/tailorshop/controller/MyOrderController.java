package com.leangsim.tailorshop.controller;

import com.leangsim.tailorshop.dto.common.ApiResponse;
import com.leangsim.tailorshop.dto.tailoring.MyOrderCreateDto;
import com.leangsim.tailorshop.dto.tailoring.TailoringOrderDto;
import com.leangsim.tailorshop.service.MyOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/my/orders")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER')")
@Tag(name = "My Orders", description = "Tailoring orders placed by the logged-in customer")
public class MyOrderController {

    private final MyOrderService myOrderService;

    @PostMapping
    @Operation(summary = "Place a tailoring order")
    public ResponseEntity<ApiResponse<TailoringOrderDto>> create(@Valid @RequestBody MyOrderCreateDto dto) {
        return ResponseEntity.ok(
                ApiResponse.success("Order placed successfully", myOrderService.create(dto)));
    }

    @GetMapping
    @Operation(summary = "List my tailoring orders")
    public ResponseEntity<ApiResponse<List<TailoringOrderDto>>> list() {
        return ResponseEntity.ok(
                ApiResponse.success("Orders retrieved successfully", myOrderService.myOrders()));
    }
}