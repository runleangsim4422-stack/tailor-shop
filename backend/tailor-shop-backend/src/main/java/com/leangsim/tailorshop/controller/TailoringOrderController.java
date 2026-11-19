package com.leangsim.tailorshop.controller;

import com.leangsim.tailorshop.dto.common.ApiResponse;
import com.leangsim.tailorshop.dto.common.PageResponse;
import com.leangsim.tailorshop.dto.common.SearchCriteria;
import com.leangsim.tailorshop.dto.tailoring.*;
import com.leangsim.tailorshop.service.TailoringOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@Tag(name = "Tailoring Order", description = "Tailoring order management API")
public class TailoringOrderController {

    private final TailoringOrderService tailoringOrderService;

    @PostMapping
    @Operation(summary = "Create order")
    public ResponseEntity<ApiResponse<TailoringOrderDto>> create(@RequestBody TailoringOrderCreateDto dto) {
        return ResponseEntity.ok(tailoringOrderService.createOrder(dto));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get order by ID")
    public ResponseEntity<ApiResponse<TailoringOrderDto>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(tailoringOrderService.getOrderById(id));
    }

    @GetMapping
    @Operation(summary = "Get all orders")
    public ResponseEntity<ApiResponse<PageResponse<TailoringOrderDto>>> getAll(SearchCriteria criteria) {
        return ResponseEntity.ok(tailoringOrderService.getAllOrders(criteria));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update order")
    public ResponseEntity<ApiResponse<TailoringOrderDto>> update(@PathVariable Long id, @RequestBody TailoringOrderUpdateDto dto) {
        return ResponseEntity.ok(tailoringOrderService.updateOrder(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete order")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        return ResponseEntity.ok(tailoringOrderService.deleteOrder(id));
    }

    @PatchMapping("/{id}/assign-tailor")
    @Operation(summary = "Assign tailor to order")
    public ResponseEntity<ApiResponse<TailoringOrderDto>> assignTailor(@PathVariable Long id, @RequestParam Long tailorId) {
        return ResponseEntity.ok(tailoringOrderService.assignTailor(id, tailorId));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Change order status")
    public ResponseEntity<ApiResponse<TailoringOrderDto>> changeStatus(@PathVariable Long id, @RequestBody OrderStatusChangeDto dto) {
        return ResponseEntity.ok(tailoringOrderService.changeStatus(id, dto));
    }

    @PostMapping("/{id}/payment")
    @Operation(summary = "Add payment to order")
    public ResponseEntity<ApiResponse<TailoringOrderDto>> addPayment(@PathVariable Long id, @RequestBody BigDecimal amount) {
        return ResponseEntity.ok(tailoringOrderService.addPayment(id, amount));
    }
}