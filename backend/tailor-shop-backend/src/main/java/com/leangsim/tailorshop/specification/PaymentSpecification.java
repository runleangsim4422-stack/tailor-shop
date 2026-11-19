package com.leangsim.tailorshop.specification;

import com.leangsim.tailorshop.entity.Payment;
import org.springframework.data.jpa.domain.Specification;

/**
 * Specifications for filtering payments.
 */
public class PaymentSpecification {

    public static Specification<Payment> hasKeyword(String keyword) {
        return (root, query, builder) -> {
            if (keyword == null || keyword.isBlank()) {
                return builder.conjunction();
            }
            String pattern = "%" + keyword.toLowerCase() + "%";
            return builder.or(
                    builder.like(builder.lower(root.get("paymentNumber")), pattern),
                    builder.like(builder.lower(root.get("note")), pattern)
            );
        };
    }
}