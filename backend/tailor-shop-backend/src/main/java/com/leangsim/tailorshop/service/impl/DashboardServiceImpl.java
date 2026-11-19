package com.leangsim.tailorshop.service.impl;

import com.leangsim.tailorshop.dto.common.ApiResponse;
import com.leangsim.tailorshop.dto.dashboard.DashboardDto;
import com.leangsim.tailorshop.dto.dashboard.OutstandingPaymentDto;
import com.leangsim.tailorshop.dto.dashboard.TopCustomerDto;
import com.leangsim.tailorshop.dto.dashboard.TopProductDto;
import com.leangsim.tailorshop.dto.product.ProductLowStockDto;
import com.leangsim.tailorshop.entity.*;
import com.leangsim.tailorshop.enums.*;
import com.leangsim.tailorshop.repository.*;
import com.leangsim.tailorshop.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final SaleRepository saleRepository;
    private final ExpenseRepository expenseRepository;
    private final TailoringOrderRepository tailoringOrderRepository;
    private final ProductRepository productRepository;
    private final PaymentRepository paymentRepository;
    private final CustomerRepository customerRepository;

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<DashboardDto> getDashboardData() {
        Instant todayStart = java.time.LocalDate.now().atStartOfDay(java.time.ZoneOffset.UTC).toInstant();
        Instant monthStart = java.time.LocalDate.now().withDayOfMonth(1).atStartOfDay(java.time.ZoneOffset.UTC).toInstant();

        List<Sale> sales = saleRepository.findAll();
        List<Expense> expenses = expenseRepository.findAll();
        List<TailoringOrder> orders = tailoringOrderRepository.findAll();
        List<Product> products = productRepository.findAll();

        DashboardDto dto = new DashboardDto();

        dto.setTodaySales(sales.stream()
                .filter(s -> s.getCreatedAt() != null && s.getCreatedAt().isAfter(todayStart))
                .map(Sale::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add));

        dto.setTodayRevenue(sales.stream()
                .filter(s -> s.getCreatedAt() != null && s.getCreatedAt().isAfter(todayStart))
                .map(Sale::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add));

        dto.setMonthlyRevenue(sales.stream()
                .filter(s -> s.getCreatedAt() != null && s.getCreatedAt().isAfter(monthStart))
                .map(Sale::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add));

        dto.setMonthlyExpense(expenses.stream()
                .filter(e -> e.getExpenseDate() != null && e.getExpenseDate().isAfter(monthStart))
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add));

        // FIXED: use getProduct().getId() instead of getProductId()
        BigDecimal costOfGoods = sales.stream()
                .flatMap(s -> s.getItems().stream())
                .map(item -> item.getProduct() != null ? item.getProduct().getId() : null)
                .filter(Objects::nonNull)
                .distinct()
                .map(productRepository::findById)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .map(Product::getCostPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        dto.setNetProfit(dto.getMonthlyRevenue().subtract(costOfGoods).subtract(dto.getMonthlyExpense()));

        dto.setPendingTailoringOrders(orders.stream()
                .filter(o -> o.getStatus() == OrderStatus.PENDING || o.getStatus() == OrderStatus.MEASUREMENT_TAKEN ||
                        o.getStatus() == OrderStatus.CUTTING || o.getStatus() == OrderStatus.SEWING ||
                        o.getStatus() == OrderStatus.FITTING || o.getStatus() == OrderStatus.ADJUSTMENT)
                .count());

        dto.setCompletedTailoringOrders(orders.stream()
                .filter(o -> o.getStatus() == OrderStatus.COMPLETED || o.getStatus() == OrderStatus.DELIVERED)
                .count());

        dto.setDelayedTailoringOrders(orders.stream()
                .filter(o -> o.getDeadline() != null && o.getDeadline().isBefore(Instant.now()) &&
                        o.getStatus() != OrderStatus.COMPLETED && o.getStatus() != OrderStatus.DELIVERED)
                .count());

        dto.setLowStockProducts(products.stream()
                .filter(p -> p.getQuantity() <= p.getMinimumStock())
                .map(p -> new ProductLowStockDto(p.getId(), p.getProductCode(), p.getName(),
                        p.getQuantity(), p.getMinimumStock(), p.getSellingPrice(), p.getUpdatedAt()))
                .toList());

        dto.setOutstandingPayments(paymentRepository.findAll().stream()
                .filter(p -> p.getAmount() != null)
                .map(p -> new OutstandingPaymentDto(p.getId(), p.getReferenceType().name(),
                        p.getReferenceId(), p.getAmount()))
                .toList());

        // FIXED: groupingBy product id via getProduct()
        dto.setTopSellingProducts(sales.stream()
                .flatMap(s -> s.getItems().stream())
                .collect(Collectors.groupingBy(item ->
                        item.getProduct() != null ? item.getProduct().getId() : 0L))
                .entrySet().stream()
                .sorted((a, b) -> Integer.compare(
                        b.getValue().stream().mapToInt(SaleItem::getQuantity).sum(),
                        a.getValue().stream().mapToInt(SaleItem::getQuantity).sum()))
                .limit(10)
                .map(entry -> {
                    Product product = productRepository.findById(entry.getKey()).orElse(null);
                    int quantity = entry.getValue().stream().mapToInt(SaleItem::getQuantity).sum();
                    BigDecimal revenue = entry.getValue().stream()
                            .map(SaleItem::getSubtotal)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    return new TopProductDto(entry.getKey(),
                            product != null ? product.getName() : "Unknown",
                            quantity, revenue);
                })
                .toList());

        dto.setTopCustomers(customerRepository.findAll().stream()
                .sorted((a, b) -> {
                    BigDecimal totalA = a.getSales().stream().map(Sale::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
                    BigDecimal totalB = b.getSales().stream().map(Sale::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
                    return totalB.compareTo(totalA);
                })
                .limit(10)
                .map(c -> new TopCustomerDto(c.getId(), c.getName(),
                        c.getSales().stream().map(Sale::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add)))
                .toList());

        return ApiResponse.success("Dashboard data retrieved successfully", dto);
    }
}