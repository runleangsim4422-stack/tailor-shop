package com.leangsim.tailorshop.specification;

import com.leangsim.tailorshop.entity.Role;
import org.springframework.data.jpa.domain.Specification;

/**
 * Specifications for filtering roles.
 */
public class RoleSpecification {

    public static Specification<Role> hasKeyword(String keyword) {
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