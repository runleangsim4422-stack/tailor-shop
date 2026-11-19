package com.leangsim.tailorshop.dto.fabric;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FabricCreateDto {

    @NotBlank
    private String fabricCode;

    @NotBlank
    private String name;

    @NotBlank
    private String material;

    @NotBlank
    private String color;

    @NotNull
    private Long supplierId;

    @NotNull
    @Positive(message = "Cost per meter must be positive")
    private BigDecimal costPerMeter;

    @NotNull
    @PositiveOrZero(message = "Available meter cannot be negative")
    private BigDecimal availableMeter;

    @NotNull
    @PositiveOrZero(message = "Minimum meter cannot be negative")
    private BigDecimal minimumMeter;

    private String note;
}
