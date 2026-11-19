package com.leangsim.tailorshop.dto.tailoring;

import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Body measurements (cm) entered by a USER when ordering.
 * Field names match the Measurement entity so BeanUtils can copy them.
 */
@Getter
@Setter
@NoArgsConstructor
public class MyMeasurementDto {

    private String measurementName;

    @PositiveOrZero private BigDecimal shoulderWidth;
    @PositiveOrZero private BigDecimal chest;
    @PositiveOrZero private BigDecimal waist;
    @PositiveOrZero private BigDecimal hip;
    @PositiveOrZero private BigDecimal neck;
    @PositiveOrZero private BigDecimal sleeveLength;
    @PositiveOrZero private BigDecimal shirtLength;
    @PositiveOrZero private BigDecimal armhole;
    @PositiveOrZero private BigDecimal bicep;
    @PositiveOrZero private BigDecimal wrist;
    @PositiveOrZero private BigDecimal pantsWaist;
    @PositiveOrZero private BigDecimal pantsHip;
    @PositiveOrZero private BigDecimal pantsLength;
    @PositiveOrZero private BigDecimal thigh;
    @PositiveOrZero private BigDecimal knee;
    @PositiveOrZero private BigDecimal bottom;
    @PositiveOrZero private BigDecimal inseam;
    @PositiveOrZero private BigDecimal rise;

    private String note;
}