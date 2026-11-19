package com.leangsim.tailorshop.dto.dashboard;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TopProductDto {

    private Long id;
    private String name;
    private int quantitySold;
    private BigDecimal totalRevenue;
}
