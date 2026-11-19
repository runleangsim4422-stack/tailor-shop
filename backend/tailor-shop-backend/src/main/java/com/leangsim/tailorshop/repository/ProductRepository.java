package com.leangsim.tailorshop.repository;

import com.leangsim.tailorshop.entity.Brand;
import com.leangsim.tailorshop.entity.Category;
import com.leangsim.tailorshop.entity.Product;
import com.leangsim.tailorshop.enums.ProductStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {

    Optional<Product> findByProductCode(String productCode);

    boolean existsByProductCode(String productCode);

    Optional<Product> findByName(String name);

    List<Product> findByCategory(Category category);

    List<Product> findByBrand(Brand brand);

    List<Product> findBySize(String size);

    List<Product> findByColor(String color);

    List<Product> findByStatus(ProductStatus status);

    List<Product> findByCostPriceLessThan(BigDecimal price);

    List<Product> findBySellingPriceLessThan(BigDecimal price);

    List<Product> findByQuantityLessThanEqual(int quantity);

    @Query("SELECT p FROM Product p WHERE p.quantity <= p.minimumStock")
    List<Product> findLowStockProducts();
}