package com.leangsim.tailorshop.dto.sale;

import com.leangsim.tailorshop.enums.PaymentStatus;
import com.leangsim.tailorshop.enums.SaleStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SaleDto {

    private Long id;
    private String invoiceNumber;
    private Long customerId;
    private String customerName;
    private Long sellerId;
    private String sellerName;
    private BigDecimal subtotal;
    private BigDecimal discount;
    private BigDecimal tax;
    private BigDecimal total;
    private BigDecimal paidAmount;
    private BigDecimal remainingAmount;
    private PaymentStatus paymentStatus;
    private SaleStatus saleStatus;
    private Instant createdAt;
}
