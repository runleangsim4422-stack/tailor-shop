package com.leangsim.tailorshop.dto.expense;

import com.leangsim.tailorshop.enums.ExpenseCategory;
import com.leangsim.tailorshop.enums.PaymentMethod;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExpenseDto {

    private Long id;
    private String expenseNumber;
    private ExpenseCategory category;
    private BigDecimal amount;
    private String description;
    private Instant expenseDate;
    private PaymentMethod paymentMethod;
    private String createdBy;
    private Instant createdAt;
    private Instant updatedAt;
}
