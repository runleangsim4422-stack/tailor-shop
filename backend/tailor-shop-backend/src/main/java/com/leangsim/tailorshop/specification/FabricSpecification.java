package com.leangsim.tailorshop.specification;

import com.leangsim.tailorshop.entity.Fabric;
import org.springframework.data.jpa.domain.Specification;

/**
 * Specifications for filtering fabrics.
 */
public class FabricSpecification {

    public static Specification<Fabric> hasKeyword(String keyword) {
        return (root, query, builder) -> {
            if (keyword == null || keyword.isBlank()) {
                return builder.conjunction();
            }
            String pattern = "%" + keyword.toLowerCase() + "%";
            return builder.or(
                    builder.like(builder.lower(root.get("name")), pattern),
                    builder.like(builder.lower(root.get("fabricCode")), pattern),
                    builder.like(builder.lower(root.get("material")), pattern)
            );
        };
    }
}