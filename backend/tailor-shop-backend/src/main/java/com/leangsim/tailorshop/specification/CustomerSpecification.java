package com.leangsim.tailorshop.specification;

import com.leangsim.tailorshop.entity.Customer;
import org.springframework.data.jpa.domain.Specification;

/**
 * Specifications for filtering customers.
 */
public class CustomerSpecification {

    public static Specification<Customer> hasKeyword(String keyword) {
        return (root, query, builder) -> {
            if (keyword == null || keyword.isBlank()) {
                return builder.conjunction();
            }
            String pattern = "%" + keyword.toLowerCase() + "%";
            return builder.or(
                    builder.like(builder.lower(root.get("name")), pattern),
                    builder.like(builder.lower(root.get("phone")), pattern),
                    builder.like(builder.lower(root.get("email")), pattern)
            );
        };
    }
}