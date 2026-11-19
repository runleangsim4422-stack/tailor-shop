package com.leangsim.tailorshop.dto.fabric;

import com.leangsim.tailorshop.enums.FabricStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FabricDto {

    private Long id;
    private String fabricCode;
    private String name;
    private String material;
    private String color;
    private Long supplierId;
    private String supplierName;
    private BigDecimal costPerMeter;
    private BigDecimal availableMeter;
    private BigDecimal minimumMeter;
    private FabricStatus status;
    private String note;
    private Instant createdAt;
    private Instant updatedAt;
}
