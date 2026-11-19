package com.leangsim.tailorshop.specification;

import com.leangsim.tailorshop.entity.Permission;
import org.springframework.data.jpa.domain.Specification;

/**
 * Specifications for filtering permissions.
 */
public class PermissionSpecification {

    public static Specification<Permission> hasKeyword(String keyword) {
        return (root, query, builder) -> {
            if (keyword == null || keyword.isBlank()) {
                return builder.conjunction();
            }
            String pattern = "%" + keyword.toLowerCase() + "%";
            return builder.or(
                    builder.like(builder.lower(root.get("code")), pattern),
                    builder.like(builder.lower(root.get("description")), pattern)
            );
        };
    }
}