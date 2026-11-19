package com.leangsim.tailorshop.enums;

/**
 * Tailoring order status workflow.
 * Order must follow a linear progression through valid transitions.
 */
public enum OrderStatus {
    PENDING,
    MEASUREMENT_TAKEN,
    CUTTING,
    SEWING,
    FITTING,
    ADJUSTMENT,
    COMPLETED,
    DELIVERED,
    CANCELLED
}
