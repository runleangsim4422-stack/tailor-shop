package com.leangsim.tailorshop.controller;

import com.leangsim.tailorshop.dto.common.ApiResponse;
import com.leangsim.tailorshop.dto.report.*;
import com.leangsim.tailorshop.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
@Tag(name = "Report", description = "Reporting API")
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/sales")
    @Operation(summary = "Sales report")
    public ResponseEntity<ApiResponse<List<SalesReportDto>>> getSalesReport(
            @RequestParam(required = false) String dateFrom,
            @RequestParam(required = false) String dateTo) {
        return ResponseEntity.ok(reportService.getSalesReport(dateFrom, dateTo));
    }

    @GetMapping("/revenue")
    @Operation(summary = "Revenue report")
    public ResponseEntity<ApiResponse<List<RevenueReportDto>>> getRevenueReport(
            @RequestParam(required = false) String dateFrom,
            @RequestParam(required = false) String dateTo) {
        return ResponseEntity.ok(reportService.getRevenueReport(dateFrom, dateTo));
    }

    @GetMapping("/expenses")
    @Operation(summary = "Expense report")
    public ResponseEntity<ApiResponse<List<ExpenseReportDto>>> getExpenseReport(
            @RequestParam(required = false) String dateFrom,
            @RequestParam(required = false) String dateTo) {
        return ResponseEntity.ok(reportService.getExpenseReport(dateFrom, dateTo));
    }

    @GetMapping("/profit")
    @Operation(summary = "Profit report")
    public ResponseEntity<ApiResponse<List<ProfitReportDto>>> getProfitReport(
            @RequestParam(required = false) String dateFrom,
            @RequestParam(required = false) String dateTo) {
        return ResponseEntity.ok(reportService.getProfitReport(dateFrom, dateTo));
    }

    @GetMapping("/tailoring")
    @Operation(summary = "Tailoring report")
    public ResponseEntity<ApiResponse<List<TailoringReportDto>>> getTailoringReport(
            @RequestParam(required = false) String dateFrom,
            @RequestParam(required = false) String dateTo) {
        return ResponseEntity.ok(reportService.getTailoringReport(dateFrom, dateTo));
    }

    @GetMapping("/inventory")
    @Operation(summary = "Inventory report")
    public ResponseEntity<ApiResponse<List<InventoryReportDto>>> getInventoryReport() {
        return ResponseEntity.ok(reportService.getInventoryReport());
    }
}