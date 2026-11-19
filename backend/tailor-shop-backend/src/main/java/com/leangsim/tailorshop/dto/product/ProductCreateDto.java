package com.leangsim.tailorshop.dto.product;

import com.leangsim.tailorshop.enums.ProductStatus;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductCreateDto {

    @NotBlank
    private String productCode;

    @NotBlank
    private String name;

    @NotNull
    private Long categoryId;

    @NotNull
    private Long brandId;

    private String description;

    @NotNull
    @Positive(message = "Cost price must be positive")
    private BigDecimal costPrice;

    @NotNull
    @Positive(message = "Selling price must be positive")
    private BigDecimal sellingPrice;

    @NotNull
    @PositiveOrZero(message = "Quantity cannot be negative")
    private int quantity;

    @NotNull
    @PositiveOrZero(message = "Minimum stock cannot be negative")
    private int minimumStock;

    private String size;
    private String color;
    private String material;

    private ProductStatus status = ProductStatus.ACTIVE;
}