package com.leangsim.tailorshop.dto.purchase;

import com.leangsim.tailorshop.enums.PaymentStatus;
import com.leangsim.tailorshop.enums.PurchaseStatus;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PurchaseUpdateDto {

    @NotNull
    @PositiveOrZero
    private BigDecimal subtotal;

    @NotNull
    @PositiveOrZero
    private BigDecimal discount;

    @NotNull
    @Positive
    private BigDecimal total;

    @NotNull
    @PositiveOrZero
    private BigDecimal paidAmount;

    @NotNull
    @PositiveOrZero
    private BigDecimal remainingAmount;

    private PaymentStatus paymentStatus;

    private PurchaseStatus purchaseStatus;
}
