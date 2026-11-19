package com.leangsim.tailorshop.controller;

import com.leangsim.tailorshop.dto.common.ApiResponse;
import com.leangsim.tailorshop.dto.common.PageResponse;
import com.leangsim.tailorshop.dto.common.SearchCriteria;
import com.leangsim.tailorshop.dto.sale.*;
import com.leangsim.tailorshop.service.SaleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/sales")
@RequiredArgsConstructor
@Tag(name = "Sale", description = "Sales management API")
public class SaleController {

    private final SaleService saleService;

    @PostMapping
    @Operation(summary = "Create sale")
    public ResponseEntity<ApiResponse<SaleDto>> create(@RequestBody SaleCreateDto dto) {
        return ResponseEntity.ok(saleService.createSale(dto));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get sale by ID")
    public ResponseEntity<ApiResponse<SaleDto>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(saleService.getSaleById(id));
    }

    @GetMapping
    @Operation(summary = "Get all sales")
    public ResponseEntity<ApiResponse<PageResponse<SaleDto>>> getAll(SearchCriteria criteria) {
        return ResponseEntity.ok(saleService.getAllSales(criteria));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update sale")
    public ResponseEntity<ApiResponse<SaleDto>> update(@PathVariable Long id, @RequestBody SaleUpdateDto dto) {
        return ResponseEntity.ok(saleService.updateSale(id, dto));
    }

    @PatchMapping("/{id}/cancel")
    @Operation(summary = "Cancel sale")
    public ResponseEntity<ApiResponse<Void>> cancel(@PathVariable Long id) {
        return ResponseEntity.ok(saleService.cancelSale(id));
    }
}