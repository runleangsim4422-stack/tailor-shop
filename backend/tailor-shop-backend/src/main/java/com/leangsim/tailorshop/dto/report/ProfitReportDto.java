package com.leangsim.tailorshop.dto.report;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProfitReportDto {

    private LocalDate date;
    private BigDecimal revenue;
    private BigDecimal expenses;
    private BigDecimal netProfit;
}
