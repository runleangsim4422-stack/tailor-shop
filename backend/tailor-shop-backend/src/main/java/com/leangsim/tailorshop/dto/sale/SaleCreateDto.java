package com.leangsim.tailorshop.dto.sale;

import com.leangsim.tailorshop.enums.SaleStatus;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SaleCreateDto {

    private Long customerId;

    @NotNull
    @Positive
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

    @NotNull
    private SaleStatus saleStatus;

    private List<SaleItemCreateDto> items;
}
