package com.leangsim.tailorshop.dto.purchase;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PurchaseItemDto {

    private Long id;
    private Long purchaseId;
    private Long productId;
    private Long fabricId;
    private int quantity;
    private BigDecimal unitCost;
    private BigDecimal subtotal;
}
