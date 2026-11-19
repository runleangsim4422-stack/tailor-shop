package com.leangsim.tailorshop.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Validates that numeric values are strictly positive.
 */
public class PositiveValidator implements ConstraintValidator<jakarta.validation.constraints.Positive, Number> {

    @Override
    public boolean isValid(Number value, ConstraintValidatorContext context) {
        return value != null && value.doubleValue() > 0;
    }
}