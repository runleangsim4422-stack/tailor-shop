package com.leangsim.tailorshop.dto.dashboard;

import com.leangsim.tailorshop.dto.product.ProductLowStockDto;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardDto {

    private BigDecimal todaySales;
    private BigDecimal todayRevenue;
    private BigDecimal monthlyRevenue;
    private BigDecimal monthlyExpense;
    private BigDecimal netProfit;
    private Long pendingTailoringOrders;
    private Long completedTailoringOrders;
    private Long delayedTailoringOrders;
    private List<ProductLowStockDto> lowStockProducts;
    private List<OutstandingPaymentDto> outstandingPayments;
    private List<TopProductDto> topSellingProducts;
    private List<TopCustomerDto> topCustomers;
}
