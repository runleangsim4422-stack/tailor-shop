package com.leangsim.tailorshop.specification;

import com.leangsim.tailorshop.entity.InventoryTransaction;
import org.springframework.data.jpa.domain.Specification;

/**
 * Specifications for filtering inventory transactions.
 */
public class InventoryTransactionSpecification {

    public static Specification<InventoryTransaction> hasKeyword(String keyword) {
        return (root, query, builder) -> {
            if (keyword == null || keyword.isBlank()) {
                return builder.conjunction();
            }
            String pattern = "%" + keyword.toLowerCase() + "%";
            return builder.or(
                    builder.like(builder.lower(root.get("referenceType")), pattern),
                    builder.like(builder.lower(root.get("note")), pattern)
            );
        };
    }
}