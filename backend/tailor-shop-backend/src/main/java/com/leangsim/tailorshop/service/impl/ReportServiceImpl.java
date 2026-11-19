package com.leangsim.tailorshop.service.impl;

import com.leangsim.tailorshop.dto.common.ApiResponse;
import com.leangsim.tailorshop.dto.report.*;
import com.leangsim.tailorshop.entity.*;
import com.leangsim.tailorshop.repository.*;
import com.leangsim.tailorshop.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReportServiceImpl implements ReportService {

    private final SaleRepository saleRepository;
    private final ExpenseRepository expenseRepository;
    private final TailoringOrderRepository tailoringOrderRepository;
    private final ProductRepository productRepository;

    @Override
    public ApiResponse<List<SalesReportDto>> getSalesReport(String dateFrom, String dateTo) {
        Instant from = parseFrom(dateFrom);
        Instant to = parseTo(dateTo);
        List<SalesReportDto> reports = saleRepository.findAll().stream()
                .filter(s -> s.getCreatedAt() != null
                        && !s.getCreatedAt().isBefore(from)
                        && s.getCreatedAt().isBefore(to))
                .map(s -> new SalesReportDto(
                        s.getInvoiceNumber(),
                        s.getCustomer() != null ? s.getCustomer().getName() : "Walk-in Customer",
                        s.getTotal(),
                        s.getCreatedAt()))
                .toList();
        return ApiResponse.success("Sales report retrieved successfully", reports);
    }

    @Override
    public ApiResponse<List<RevenueReportDto>> getRevenueReport(String dateFrom, String dateTo) {
        Instant from = parseFrom(dateFrom);
        Instant to = parseTo(dateTo);
        List<Sale> sales = saleRepository.findAll().stream()
                .filter(s -> s.getCreatedAt() != null
                        && !s.getCreatedAt().isBefore(from)
                        && s.getCreatedAt().isBefore(to))
                .toList();

        Map<LocalDate, List<Sale>> groupedByDate = sales.stream()
                .collect(Collectors.groupingBy(
                        s -> s.getCreatedAt().atZone(ZoneOffset.UTC).toLocalDate()));

        List<RevenueReportDto> reports = groupedByDate.entrySet().stream()
                .map(entry -> {
                    BigDecimal revenue = entry.getValue().stream()
                            .map(Sale::getTotal)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);

                    // FIXED: use getProduct().getId() instead of getProductId()
                    BigDecimal cost = entry.getValue().stream()
                            .flatMap(s -> s.getItems().stream())
                            .map(item -> item.getProduct() != null ? item.getProduct().getId() : null)
                            .filter(Objects::nonNull)
                            .distinct()
                            .map(productRepository::findById)
                            .filter(Optional::isPresent)
                            .map(Optional::get)
                            .map(Product::getCostPrice)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);

                    return new RevenueReportDto(
                            entry.getKey(),
                            revenue,
                            cost,
                            revenue.subtract(cost));
                })
                .toList();

        return ApiResponse.success("Revenue report retrieved successfully", reports);
    }

    @Override
    public ApiResponse<List<ExpenseReportDto>> getExpenseReport(String dateFrom, String dateTo) {
        Instant from = parseFrom(dateFrom);
        Instant to = parseTo(dateTo);
        List<ExpenseReportDto> reports = expenseRepository.findAll().stream()
                .filter(e -> e.getExpenseDate() != null
                        && !e.getExpenseDate().isBefore(from)
                        && e.getExpenseDate().isBefore(to))
                .map(e -> new ExpenseReportDto(
                        e.getId(),
                        e.getExpenseNumber(),
                        e.getCategory(),
                        e.getAmount(),
                        e.getDescription(),
                        e.getExpenseDate()))
                .toList();
        return ApiResponse.success("Expense report retrieved successfully", reports);
    }

    @Override
    public ApiResponse<List<ProfitReportDto>> getProfitReport(String dateFrom, String dateTo) {
        Instant from = parseFrom(dateFrom);
        Instant to = parseTo(dateTo);

        List<Sale> sales = saleRepository.findAll().stream()
                .filter(s -> s.getCreatedAt() != null
                        && !s.getCreatedAt().isBefore(from)
                        && s.getCreatedAt().isBefore(to))
                .toList();

        Map<LocalDate, List<Sale>> groupedByDate = sales.stream()
                .collect(Collectors.groupingBy(
                        s -> s.getCreatedAt().atZone(ZoneOffset.UTC).toLocalDate()));

        Map<LocalDate, List<Expense>> expensesGroupedByDate = expenseRepository.findAll().stream()
                .filter(e -> e.getExpenseDate() != null
                        && !e.getExpenseDate().isBefore(from)
                        && e.getExpenseDate().isBefore(to))
                .collect(Collectors.groupingBy(
                        e -> e.getExpenseDate().atZone(ZoneOffset.UTC).toLocalDate()));

        List<ProfitReportDto> reports = groupedByDate.entrySet().stream()
                .map(entry -> {
                    BigDecimal revenue = entry.getValue().stream()
                            .map(Sale::getTotal)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    BigDecimal expense = expensesGroupedByDate
                            .getOrDefault(entry.getKey(), new ArrayList<>())
                            .stream()
                            .map(Expense::getAmount)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    return new ProfitReportDto(
                            entry.getKey(),
                            revenue,
                            expense,
                            revenue.subtract(expense));
                })
                .toList();

        return ApiResponse.success("Profit report retrieved successfully", reports);
    }

    @Override
    public ApiResponse<List<TailoringReportDto>> getTailoringReport(String dateFrom, String dateTo) {
        Instant from = parseFrom(dateFrom);
        Instant to = parseTo(dateTo);
        List<TailoringReportDto> reports = tailoringOrderRepository.findAll().stream()
                .filter(o -> o.getCreatedAt() != null
                        && !o.getCreatedAt().isBefore(from)
                        && o.getCreatedAt().isBefore(to))
                .map(o -> new TailoringReportDto(
                        o.getId(),
                        o.getOrderNumber(),
                        o.getCustomer() != null ? o.getCustomer().getName() : "Unknown",
                        o.getStatus(),
                        o.getTotalPrice(),
                        o.getDeadline(),
                        o.getCreatedAt()))
                .toList();
        return ApiResponse.success("Tailoring report retrieved successfully", reports);
    }

    @Override
    public ApiResponse<List<InventoryReportDto>> getInventoryReport() {
        List<InventoryReportDto> reports = productRepository.findAll().stream()
                .map(p -> new InventoryReportDto(
                        p.getId(),
                        p.getProductCode(),
                        p.getName(),
                        p.getQuantity(),
                        p.getMinimumStock(),
                        p.getQuantity() <= p.getMinimumStock(),
                        p.getUpdatedAt()))
                .toList();
        return ApiResponse.success("Inventory report retrieved successfully", reports);
    }

    // FIX: ថ្ងៃ From ទទេ = ចាប់ពីដើម (ពីមុនប្រើ EPOCH ដូចគ្នាទាំង From និង To ធ្វើឱ្យ report ទទេជានិច្ច)
    private Instant parseFrom(String date) {
        if (date == null || date.isBlank()) {
            return Instant.EPOCH;
        }
        return parseLocalDate(date).atStartOfDay(ZoneOffset.UTC).toInstant();
    }

    // FIX: ថ្ងៃ To ទទេ = គ្មានកំណត់ចុងក្រោយ ហើយថ្ងៃ To ដែលបានជ្រើសត្រូវរាប់បញ្ចូល (+1 ថ្ងៃ)
    private Instant parseTo(String date) {
        if (date == null || date.isBlank()) {
            return Instant.parse("9999-12-31T23:59:59Z");
        }
        return parseLocalDate(date).plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();
    }

    private LocalDate parseLocalDate(String date) {
        try {
            return LocalDate.parse(date, DateTimeFormatter.ISO_LOCAL_DATE);
        } catch (DateTimeParseException e) {
            throw new com.leangsim.tailorshop.exception.BadRequestException("Invalid date format. Use YYYY-MM-DD");
        }
    }
}