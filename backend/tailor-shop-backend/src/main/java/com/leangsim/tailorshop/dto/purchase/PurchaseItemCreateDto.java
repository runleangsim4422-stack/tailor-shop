package com.leangsim.tailorshop.dto.purchase;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PurchaseItemCreateDto {

    @NotNull
    private Long purchaseId;

    @NotNull
    private Long productId;

    private Long fabricId;

    @NotNull
    @Positive
    private int quantity;

    @NotNull
    @Positive
    private BigDecimal unitCost;

    @NotNull
    @Positive
    private BigDecimal subtotal;
}
