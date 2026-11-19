package com.leangsim.tailorshop.specification;

import com.leangsim.tailorshop.entity.AuditLog;
import org.springframework.data.jpa.domain.Specification;

/**
 * Specifications for filtering audit logs.
 */
public class AuditLogSpecification {

    public static Specification<AuditLog> hasKeyword(String keyword) {
        return (root, query, builder) -> {
            if (keyword == null || keyword.isBlank()) {
                return builder.conjunction();
            }
            String pattern = "%" + keyword.toLowerCase() + "%";
            return builder.or(
                    builder.like(builder.lower(root.get("username")), pattern),
                    builder.like(builder.lower(root.get("entityName")), pattern),
                    builder.like(builder.lower(root.get("action")), pattern)
            );
        };
    }
}