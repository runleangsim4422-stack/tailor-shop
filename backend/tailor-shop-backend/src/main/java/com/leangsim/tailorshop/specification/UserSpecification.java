package com.leangsim.tailorshop.specification;

import com.leangsim.tailorshop.entity.User;
import org.springframework.data.jpa.domain.Specification;

/**
 * Specifications for filtering users.
 */
public class UserSpecification {

    public static Specification<User> hasKeyword(String keyword) {
        return (root, query, builder) -> {
            if (keyword == null || keyword.isBlank()) {
                return builder.conjunction();
            }
            String pattern = "%" + keyword.toLowerCase() + "%";
            return builder.or(
                    builder.like(builder.lower(root.get("username")), pattern),
                    builder.like(builder.lower(root.get("fullName")), pattern),
                    builder.like(builder.lower(root.get("phone")), pattern)
            );
        };
    }
}