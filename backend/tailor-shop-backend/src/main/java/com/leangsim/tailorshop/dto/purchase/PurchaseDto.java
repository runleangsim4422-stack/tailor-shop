package com.leangsim.tailorshop.dto.purchase;

import com.leangsim.tailorshop.enums.PaymentStatus;
import com.leangsim.tailorshop.enums.PurchaseStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PurchaseDto {

    private Long id;
    private String purchaseNumber;
    private Long supplierId;
    private String supplierName;
    private BigDecimal subtotal;
    private BigDecimal discount;
    private BigDecimal total;
    private BigDecimal paidAmount;
    private BigDecimal remainingAmount;
    private PaymentStatus paymentStatus;
    private PurchaseStatus purchaseStatus;
    private Instant purchaseDate;
    private String createdBy;
    private Instant createdAt;
}
