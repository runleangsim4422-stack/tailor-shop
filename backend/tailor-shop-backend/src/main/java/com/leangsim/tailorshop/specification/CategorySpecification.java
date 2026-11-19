package com.leangsim.tailorshop.specification;

import com.leangsim.tailorshop.entity.Category;
import org.springframework.data.jpa.domain.Specification;

/**
 * Specifications for filtering categories.
 */
public class CategorySpecification {

    public static Specification<Category> hasKeyword(String keyword) {
        return (root, query, builder) -> {
            if (keyword == null || keyword.isBlank()) {
                return builder.conjunction();
            }
            String pattern = "%" + keyword.toLowerCase() + "%";
            return builder.or(
                    builder.like(builder.lower(root.get("name")), pattern),
                    builder.like(builder.lower(root.get("description")), pattern)
            );
        };
    }
}