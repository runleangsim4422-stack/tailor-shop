package com.leangsim.tailorshop.dto.report;

import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SalesReportDto {

    private String invoiceNumber;
    private String customerName;
    private BigDecimal total;
    private Instant createdAt;
}
