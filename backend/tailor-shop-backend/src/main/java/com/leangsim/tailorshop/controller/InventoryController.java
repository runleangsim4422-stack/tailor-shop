package com.leangsim.tailorshop.controller;

import com.leangsim.tailorshop.dto.common.ApiResponse;
import com.leangsim.tailorshop.dto.inventory.InventoryTransactionDto;
import com.leangsim.tailorshop.dto.inventory.StockAdjustmentRequest;
import com.leangsim.tailorshop.dto.inventory.StockInRequest;
import com.leangsim.tailorshop.dto.inventory.StockOutRequest;
import com.leangsim.tailorshop.service.InventoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/inventory")
@RequiredArgsConstructor
@Tag(name = "Inventory", description = "Inventory management API")
public class InventoryController {

    private final InventoryService inventoryService;

    @PostMapping("/stock-in")
    @PreAuthorize("hasAuthority('INVENTORY_CREATE')")
    @Operation(summary = "Stock in")
    public ResponseEntity<ApiResponse<InventoryTransactionDto>> stockIn(
            @Valid @RequestBody StockInRequest request) {

        return ResponseEntity.ok(
                inventoryService.stockIn(request)
        );
    }

    @PostMapping("/stock-out")
    @PreAuthorize("hasAuthority('INVENTORY_UPDATE')")
    @Operation(summary = "Stock out")
    public ResponseEntity<ApiResponse<InventoryTransactionDto>> stockOut(
            @Valid @RequestBody StockOutRequest request) {

        return ResponseEntity.ok(
                inventoryService.stockOut(request)
        );
    }

    @PostMapping("/adjust")
    @PreAuthorize("hasAuthority('INVENTORY_UPDATE')")
    @Operation(summary = "Adjust stock")
    public ResponseEntity<ApiResponse<InventoryTransactionDto>> adjustStock(
            @Valid @RequestBody StockAdjustmentRequest request) {

        return ResponseEntity.ok(
                inventoryService.adjustStock(request)
        );
    }

    @GetMapping("/product/{productId}")
    @PreAuthorize("hasAuthority('INVENTORY_READ')")
    @Operation(summary = "Get inventory transactions by product")
    public ResponseEntity<ApiResponse<List<InventoryTransactionDto>>> getByProduct(
            @PathVariable Long productId) {

        return ResponseEntity.ok(
                inventoryService.getTransactionsByProductId(productId)
        );
    }
}