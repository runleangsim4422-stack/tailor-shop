package com.leangsim.tailorshop.specification;

import com.leangsim.tailorshop.entity.Expense;
import org.springframework.data.jpa.domain.Specification;

/**
 * Specifications for filtering expenses.
 */
public class ExpenseSpecification {

    public static Specification<Expense> hasKeyword(String keyword) {
        return (root, query, builder) -> {
            if (keyword == null || keyword.isBlank()) {
                return builder.conjunction();
            }
            String pattern = "%" + keyword.toLowerCase() + "%";
            return builder.or(
                    builder.like(builder.lower(root.get("description")), pattern),
                    builder.like(builder.lower(root.get("expenseNumber")), pattern)
            );
        };
    }
}