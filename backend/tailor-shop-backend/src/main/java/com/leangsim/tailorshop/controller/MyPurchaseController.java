package com.leangsim.tailorshop.controller;

import com.leangsim.tailorshop.dto.common.ApiResponse;
import com.leangsim.tailorshop.dto.sale.CheckoutRequestDto;
import com.leangsim.tailorshop.dto.sale.SaleDto;
import com.leangsim.tailorshop.service.MyPurchaseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/my/purchases")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER')")
@Tag(name = "My Purchases", description = "Product purchases made by the logged-in customer")
public class MyPurchaseController {

    private final MyPurchaseService myPurchaseService;

    @PostMapping("/checkout")
    @Operation(summary = "Buy products and pay")
    public ResponseEntity<ApiResponse<SaleDto>> checkout(@Valid @RequestBody CheckoutRequestDto dto) {
        return ResponseEntity.ok(
                ApiResponse.success("Purchase completed successfully", myPurchaseService.checkout(dto)));
    }

    @GetMapping
    @Operation(summary = "List my purchases")
    public ResponseEntity<ApiResponse<List<SaleDto>>> list() {
        return ResponseEntity.ok(
                ApiResponse.success("Purchases retrieved successfully", myPurchaseService.myPurchases()));
    }
}