package com.leangsim.tailorshop.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.math.BigDecimal;

/**
 * Validates that numeric values are positive or zero.
 */
public class PositiveOrZeroValidator implements ConstraintValidator<jakarta.validation.constraints.PositiveOrZero, Number> {

    @Override
    public boolean isValid(Number value, ConstraintValidatorContext context) {
        return value == null || value.doubleValue() >= 0;
    }
}