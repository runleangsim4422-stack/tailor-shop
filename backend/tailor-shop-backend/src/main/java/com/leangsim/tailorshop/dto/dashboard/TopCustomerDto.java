package com.leangsim.tailorshop.dto.dashboard;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TopCustomerDto {

    private Long id;
    private String name;
    private BigDecimal totalSpent;
}
