package com.leangsim.tailorshop.specification;

import com.leangsim.tailorshop.entity.Product;
import org.springframework.data.jpa.domain.Specification;

/**
 * Specifications for filtering products.
 */
public class ProductSpecification {

    public static Specification<Product> hasKeyword(String keyword) {
        return (root, query, builder) -> {
            if (keyword == null || keyword.isBlank()) {
                return builder.conjunction();
            }
            String pattern = "%" + keyword.toLowerCase() + "%";
            return builder.or(
                    builder.like(builder.lower(root.get("name")), pattern),
                    builder.like(builder.lower(root.get("productCode")), pattern),
                    builder.like(builder.lower(root.get("description")), pattern)
            );
        };
    }

    public static Specification<Product> hasCategory(Long categoryId) {
        return (root, query, builder) -> categoryId != null
                ? builder.equal(root.get("category").get("id"), categoryId)
                : builder.conjunction();
    }

    public static Specification<Product> hasBrand(Long brandId) {
        return (root, query, builder) -> brandId != null
                ? builder.equal(root.get("brand").get("id"), brandId)
                : builder.conjunction();
    }

    public static Specification<Product> hasSize(String size) {
        return (root, query, builder) -> size != null
                ? builder.equal(root.get("size"), size)
                : builder.conjunction();
    }

    public static Specification<Product> hasColor(String color) {
        return (root, query, builder) -> color != null
                ? builder.equal(root.get("color"), color)
                : builder.conjunction();
    }

    public static Specification<Product> isLowStock() {
        return (root, query, builder) ->
                builder.lessThanOrEqualTo(root.get("quantity"), root.get("minimumStock"));
    }
}