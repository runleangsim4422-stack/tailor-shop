package com.leangsim.tailorshop.dto.measurement;

import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MeasurementDto {

    private Long id;
    private Long customerId;
    private String measurementName;
    private BigDecimal shoulderWidth;
    private BigDecimal chest;
    private BigDecimal waist;
    private BigDecimal hip;
    private BigDecimal neck;
    private BigDecimal sleeveLength;
    private BigDecimal shirtLength;
    private BigDecimal armhole;
    private BigDecimal bicep;
    private BigDecimal wrist;
    private BigDecimal pantsWaist;
    private BigDecimal pantsHip;
    private BigDecimal pantsLength;
    private BigDecimal thigh;
    private BigDecimal knee;
    private BigDecimal bottom;
    private BigDecimal inseam;
    private BigDecimal rise;
    private String note;
    private Instant createdAt;
    private Instant updatedAt;
}