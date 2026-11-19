package com.leangsim.tailorshop.dto.common;

/**
 * Common validation messages used across the application.
 */
public final class ValidationMessages {

    private ValidationMessages() {
    }

    public static final String NOT_BLANK = "Field is required";
    public static final String NOT_NULL = "Field is required";
    public static final String POSITIVE = "Value must be positive";
    public static final String POSITIVE_OR_ZERO = "Value cannot be negative";
    public static final String EMAIL = "Invalid email address";
    public static final String PHONE = "Invalid phone number";
}