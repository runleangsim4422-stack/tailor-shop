package com.leangsim.tailorshop.dto.dashboard;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OutstandingPaymentDto {

    private Long id;
    private String referenceType;
    private Long referenceId;
    private BigDecimal amount;
}
