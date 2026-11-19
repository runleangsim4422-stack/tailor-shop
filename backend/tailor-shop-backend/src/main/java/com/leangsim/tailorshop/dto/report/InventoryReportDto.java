package com.leangsim.tailorshop.dto.report;

import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InventoryReportDto {

    private Long id;
    private String productCode;
    private String name;
    private int quantity;
    private int minimumStock;
    private boolean lowStock;
    private Instant updatedAt;
}
