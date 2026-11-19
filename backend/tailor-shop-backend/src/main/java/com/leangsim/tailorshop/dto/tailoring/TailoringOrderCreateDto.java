package com.leangsim.tailorshop.dto.tailoring;

import com.leangsim.tailorshop.enums.OrderPriority;
import com.leangsim.tailorshop.enums.OrderStatus;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TailoringOrderCreateDto {

    @NotNull
    private Long customerId;

    @NotBlank
    private String garmentType;

    private Long fabricId;

    private String color;

    private String style;

    private String description;

    @NotNull
    @Positive
    private int quantity;

    @NotNull
    @Positive
    private BigDecimal unitPrice;

    @NotNull
    @Positive
    private BigDecimal totalPrice;

    @NotNull
    @PositiveOrZero
    private BigDecimal deposit;

    @NotNull
    @PositiveOrZero
    private BigDecimal remainingAmount;

    @NotNull
    private Instant deadline;

    @NotNull
    private OrderPriority priority;

    @NotNull
    private OrderStatus status;

    private String note;
}
