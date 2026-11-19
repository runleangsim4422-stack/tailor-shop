package com.leangsim.tailorshop.controller;

import com.leangsim.tailorshop.dto.common.ApiResponse;
import com.leangsim.tailorshop.dto.common.PageResponse;
import com.leangsim.tailorshop.dto.common.SearchCriteria;
import com.leangsim.tailorshop.dto.purchase.*;
import com.leangsim.tailorshop.service.PurchaseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/purchases")
@RequiredArgsConstructor
@Tag(name = "Purchase", description = "Purchase management API")
public class PurchaseController {

    private final PurchaseService purchaseService;

    @PostMapping
    public ResponseEntity<ApiResponse<PurchaseDto>> create(@RequestBody PurchaseCreateDto dto) {
        return ResponseEntity.ok(purchaseService.createPurchase(dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PurchaseDto>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(purchaseService.getPurchaseById(id));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<PurchaseDto>>> getAll(SearchCriteria criteria) {
        return ResponseEntity.ok(purchaseService.getAllPurchases(criteria));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<PurchaseDto>> update(@PathVariable Long id, @RequestBody PurchaseUpdateDto dto) {
        return ResponseEntity.ok(purchaseService.updatePurchase(id, dto));
    }

    @PatchMapping("/{id}/receive")
    public ResponseEntity<ApiResponse<PurchaseDto>> receive(@PathVariable Long id) {
        return ResponseEntity.ok(purchaseService.receivePurchase(id));
    }
}