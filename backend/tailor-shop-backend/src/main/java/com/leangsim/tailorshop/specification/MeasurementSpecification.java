package com.leangsim.tailorshop.specification;

import com.leangsim.tailorshop.entity.Measurement;
import org.springframework.data.jpa.domain.Specification;

/**
 * Specifications for filtering measurements.
 */
public class MeasurementSpecification {

    public static Specification<Measurement> hasKeyword(String keyword) {
        return (root, query, builder) -> {
            if (keyword == null || keyword.isBlank()) {
                return builder.conjunction();
            }
            String pattern = "%" + keyword.toLowerCase() + "%";
            return builder.like(builder.lower(root.get("measurementName")), pattern);
        };
    }
}