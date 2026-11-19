package com.leangsim.tailorshop.dto.expense;

import com.leangsim.tailorshop.enums.ExpenseCategory;
import com.leangsim.tailorshop.enums.PaymentMethod;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExpenseCreateDto {

    @NotNull
    private ExpenseCategory category;

    @NotNull
    @Positive
    private BigDecimal amount;

    private String description;

    @NotNull
    private Instant expenseDate;

    private PaymentMethod paymentMethod;
}
