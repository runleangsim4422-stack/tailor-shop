package com.leangsim.tailorshop.dto.report;

import com.leangsim.tailorshop.enums.OrderStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TailoringReportDto {

    private Long id;
    private String orderNumber;
    private String customerName;
    private OrderStatus status;
    private BigDecimal totalPrice;
    private Instant deadline;
    private Instant createdAt;
}
