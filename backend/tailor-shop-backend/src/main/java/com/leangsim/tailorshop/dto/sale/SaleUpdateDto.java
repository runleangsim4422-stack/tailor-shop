package com.leangsim.tailorshop.dto.sale;

import com.leangsim.tailorshop.enums.PaymentStatus;
import com.leangsim.tailorshop.enums.SaleStatus;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SaleUpdateDto {

    @NotNull
    @PositiveOrZero
    private BigDecimal subtotal;

    @NotNull
    @PositiveOrZero
    private BigDecimal discount;

    @NotNull
    @PositiveOrZero
    private BigDecimal tax;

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

    private SaleStatus saleStatus;
}
