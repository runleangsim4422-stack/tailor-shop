package com.leangsim.tailorshop.specification;

import com.leangsim.tailorshop.entity.Brand;
import org.springframework.data.jpa.domain.Specification;

/**
 * Specifications for filtering brands.
 */
public class BrandSpecification {

    public static Specification<Brand> hasKeyword(String keyword) {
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