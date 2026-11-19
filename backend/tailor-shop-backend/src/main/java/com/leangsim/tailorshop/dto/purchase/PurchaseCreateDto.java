package com.leangsim.tailorshop.dto.purchase;

import com.leangsim.tailorshop.enums.PurchaseStatus;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PurchaseCreateDto {

    @NotNull
    private Long supplierId;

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

    @NotNull
    private PurchaseStatus purchaseStatus;

    @NotNull
    private Instant purchaseDate;
}
