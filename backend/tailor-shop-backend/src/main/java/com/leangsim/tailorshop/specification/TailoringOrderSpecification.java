package com.leangsim.tailorshop.specification;

import com.leangsim.tailorshop.entity.TailoringOrder;
import com.leangsim.tailorshop.enums.OrderStatus;
import org.springframework.data.jpa.domain.Specification;

/**
 * Specifications for filtering tailoring orders.
 */
public class TailoringOrderSpecification {

    public static Specification<TailoringOrder> hasKeyword(String keyword) {
        return (root, query, builder) -> {
            if (keyword == null || keyword.isBlank()) {
                return builder.conjunction();
            }
            String pattern = "%" + keyword.toLowerCase() + "%";
            return builder.or(
                    builder.like(builder.lower(root.get("orderNumber")), pattern),
                    builder.like(builder.lower(root.get("garmentType")), pattern),
                    builder.like(builder.lower(root.get("description")), pattern)
            );
        };
    }

    public static Specification<TailoringOrder> hasStatus(OrderStatus status) {
        return (root, query, builder) -> status != null
                ? builder.equal(root.get("status"), status)
                : builder.conjunction();
    }
}