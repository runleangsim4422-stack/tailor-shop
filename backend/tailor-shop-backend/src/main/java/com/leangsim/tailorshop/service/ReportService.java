package com.leangsim.tailorshop.service;

import com.leangsim.tailorshop.dto.common.ApiResponse;
import com.leangsim.tailorshop.dto.report.*;

public interface ReportService {
    ApiResponse<java.util.List<SalesReportDto>> getSalesReport(String dateFrom, String dateTo);
    ApiResponse<java.util.List<RevenueReportDto>> getRevenueReport(String dateFrom, String dateTo);
    ApiResponse<java.util.List<ExpenseReportDto>> getExpenseReport(String dateFrom, String dateTo);
    ApiResponse<java.util.List<ProfitReportDto>> getProfitReport(String dateFrom, String dateTo);
    ApiResponse<java.util.List<TailoringReportDto>> getTailoringReport(String dateFrom, String dateTo);
    ApiResponse<java.util.List<InventoryReportDto>> getInventoryReport();
}