package com.leangsim.tailorshop.specification;

import com.leangsim.tailorshop.entity.Supplier;
import org.springframework.data.jpa.domain.Specification;

/**
 * Specifications for filtering suppliers.
 */
public class SupplierSpecification {

    public static Specification<Supplier> hasKeyword(String keyword) {
        return (root, query, builder) -> {
            if (keyword == null || keyword.isBlank()) {
                return builder.conjunction();
            }
            String pattern = "%" + keyword.toLowerCase() + "%";
            return builder.or(
                    builder.like(builder.lower(root.get("name")), pattern),
                    builder.like(builder.lower(root.get("companyName")), pattern),
                    builder.like(builder.lower(root.get("phone")), pattern)
            );
        };
    }
}