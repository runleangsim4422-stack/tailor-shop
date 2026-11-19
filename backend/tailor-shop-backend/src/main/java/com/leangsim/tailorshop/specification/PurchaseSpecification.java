package com.leangsim.tailorshop.specification;

import com.leangsim.tailorshop.entity.Purchase;
import org.springframework.data.jpa.domain.Specification;

/**
 * Specifications for filtering purchases.
 */
public class PurchaseSpecification {

    public static Specification<Purchase> hasKeyword(String keyword) {
        return (root, query, builder) -> {
            if (keyword == null || keyword.isBlank()) {
                return builder.conjunction();
            }
            String pattern = "%" + keyword.toLowerCase() + "%";
            return builder.or(
                    builder.like(builder.lower(root.get("purchaseNumber")), pattern),
                    builder.like(builder.lower(root.get("supplier").get("name")), pattern)
            );
        };
    }
}