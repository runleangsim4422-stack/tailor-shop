package com.leangsim.tailorshop.dto.tailoring;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/**
 * Request body for a USER ordering tailoring.
 * Price, deposit, status and priority are NOT accepted here:
 * the server sets them (price is quoted later by ADMIN/SELLER).
 */
@Getter
@Setter
@NoArgsConstructor
public class MyOrderCreateDto {

    @NotBlank(message = "Garment type is required")
    private String garmentType;

    private String color;

    private String style;

    private String description;

    @Min(value = 1, message = "Quantity must be at least 1")
    private int quantity = 1;

    @NotNull(message = "Deadline is required")
    private Instant deadline;

    private String note;

    /** Optional. Leave null if the customer will be measured at the shop. */
    @Valid
    private MyMeasurementDto measurement;
}