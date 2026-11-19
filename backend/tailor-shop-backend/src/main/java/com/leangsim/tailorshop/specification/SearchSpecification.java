package com.leangsim.tailorshop.specification;

import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

/**
 * Generic search specification builder for filtering entities.
 */
public class SearchSpecification<T> {

    private final List<Specification<T>> criteria = new ArrayList<>();

    public SearchSpecification<T> add(Specification<T> criterion) {
        if (criterion != null) {
            criteria.add(criterion);
        }
        return this;
    }

    public Specification<T> build() {
        if (criteria.isEmpty()) {
            return (root, query, builder) -> builder.conjunction();
        }

        Specification<T> result = criteria.get(0);
        for (int i = 1; i < criteria.size(); i++) {
            result = result.and(criteria.get(i));
        }
        return result;
    }

    public static <T> Specification<T> like(String field, String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return (root, query, builder) ->
                builder.like(builder.lower(root.get(field)), "%" + value.toLowerCase() + "%");
    }

    public static <T> Specification<T> equal(String field, Object value) {
        if (value == null) {
            return null;
        }
        return (root, query, builder) ->
                builder.equal(root.get(field), value);
    }
}