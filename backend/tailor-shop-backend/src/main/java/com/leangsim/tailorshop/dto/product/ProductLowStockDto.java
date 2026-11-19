package com.leangsim.tailorshop.dto.product;

import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductLowStockDto {

    private Long id;
    private String productCode;
    private String name;
    private int quantity;
    private int minimumStock;
    private BigDecimal sellingPrice;
    private Instant updatedAt;
}