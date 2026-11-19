package com.leangsim.tailorshop.specification;

import com.leangsim.tailorshop.entity.Sale;
import org.springframework.data.jpa.domain.Specification;

/**
 * Specifications for filtering sales.
 */
public class SaleSpecification {

    public static Specification<Sale> hasKeyword(String keyword) {
        return (root, query, builder) -> {
            if (keyword == null || keyword.isBlank()) {
                return builder.conjunction();
            }
            String pattern = "%" + keyword.toLowerCase() + "%";
            return builder.or(
                    builder.like(builder.lower(root.get("invoiceNumber")), pattern),
                    builder.like(builder.lower(root.get("customer").get("name")), pattern)
            );
        };
    }
}