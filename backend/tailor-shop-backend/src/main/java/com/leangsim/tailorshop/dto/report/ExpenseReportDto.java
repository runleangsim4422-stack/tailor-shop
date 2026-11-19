package com.leangsim.tailorshop.dto.report;

import com.leangsim.tailorshop.enums.ExpenseCategory;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExpenseReportDto {

    private Long id;
    private String expenseNumber;
    private ExpenseCategory category;
    private BigDecimal amount;
    private String description;
    private Instant expenseDate;
}
