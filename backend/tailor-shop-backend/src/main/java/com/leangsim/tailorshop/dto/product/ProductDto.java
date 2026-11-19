package com.leangsim.tailorshop.dto.product;

import com.leangsim.tailorshop.enums.ProductStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductDto {

    private Long id;
    private String productCode;
    private String name;
    private Long categoryId;
    private Long brandId;
    private String description;
    private String imageUrl;
    private BigDecimal costPrice;
    private BigDecimal sellingPrice;
    private int quantity;
    private int minimumStock;
    private String size;
    private String color;
    private String material;
    private ProductStatus status;
    private Instant createdAt;
    private Instant updatedAt;
}