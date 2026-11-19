package com.leangsim.tailorshop.dto.sale;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SaleItemCreateDto {

    @NotNull
    private Long productId;

    @NotNull
    @Positive
    private int quantity;

    @NotNull
    @Positive
    private BigDecimal unitPrice;

    @NotNull
    @PositiveOrZero
    private BigDecimal discount;

    @NotNull
    @Positive
    private BigDecimal subtotal;
}
