package com.leangsim.tailorshop.service.impl;

import com.leangsim.tailorshop.dto.common.ApiResponse;
import com.leangsim.tailorshop.dto.common.PageResponse;
import com.leangsim.tailorshop.dto.common.SearchCriteria;
import com.leangsim.tailorshop.dto.product.ProductDto;
import com.leangsim.tailorshop.dto.product.ProductCreateDto;
import com.leangsim.tailorshop.dto.product.ProductUpdateDto;
import com.leangsim.tailorshop.dto.product.ProductLowStockDto;
import com.leangsim.tailorshop.entity.Brand;
import com.leangsim.tailorshop.entity.Category;
import com.leangsim.tailorshop.entity.Product;
import com.leangsim.tailorshop.mapper.ProductMapper;
import com.leangsim.tailorshop.repository.BrandRepository;
import com.leangsim.tailorshop.repository.CategoryRepository;
import com.leangsim.tailorshop.repository.ProductRepository;
import com.leangsim.tailorshop.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;
    private final ProductMapper productMapper;

    @Override
    @Transactional
    public ApiResponse<ProductDto> createProduct(ProductCreateDto dto) {
        if (productRepository.existsByProductCode(dto.getProductCode())) {
            throw new RuntimeException("Product code already exists");
        }
        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));
        Brand brand = brandRepository.findById(dto.getBrandId())
                .orElseThrow(() -> new RuntimeException("Brand not found"));

        Product product = productMapper.toEntity(dto);
        product.setCategory(category);
        product.setBrand(brand);
        Product savedProduct = productRepository.save(product);
        return ApiResponse.success("Product created successfully", productMapper.toDto(savedProduct));
    }

    @Override
    @Transactional
    public ApiResponse<ProductDto> updateProduct(Long id, ProductUpdateDto dto) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));
        Brand brand = brandRepository.findById(dto.getBrandId())
                .orElseThrow(() -> new RuntimeException("Brand not found"));
        productMapper.updateEntityFromDto(dto, product);
        product.setCategory(category);
        product.setBrand(brand);
        Product savedProduct = productRepository.save(product);
        return ApiResponse.success("Product updated successfully", productMapper.toDto(savedProduct));
    }

    @Override
    @Transactional
    public ApiResponse<Void> deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new RuntimeException("Product not found");
        }
        productRepository.deleteById(id);
        return ApiResponse.success("Product deleted successfully", null);
    }

    @Override
    public ApiResponse<ProductDto> getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        return ApiResponse.success("Product retrieved successfully", productMapper.toDto(product));
    }

    @Override
    public ApiResponse<PageResponse<ProductDto>> getAllProducts(SearchCriteria criteria) {
        Pageable pageable = buildPageable(criteria);
        Page<Product> page = productRepository.findAll(pageable);
        PageResponse<ProductDto> response = new PageResponse<>(
                page.getContent().stream().map(productMapper::toDto).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
        return ApiResponse.success("Products retrieved successfully", response);
    }

    @Override
    public ApiResponse<PageResponse<ProductDto>> searchProducts(String keyword, SearchCriteria criteria) {
        Pageable pageable = buildPageable(criteria);
        Page<Product> page = productRepository.findAll((root, query, cb) -> {
            if (keyword == null || keyword.isBlank()) {
                return cb.conjunction();
            }
            return cb.or(
                    cb.like(cb.lower(root.get("name")), "%" + keyword.toLowerCase() + "%"),
                    cb.like(cb.lower(root.get("productCode")), "%" + keyword.toLowerCase() + "%"),
                    cb.like(cb.lower(root.get("description")), "%" + keyword.toLowerCase() + "%")
            );
        }, pageable);
        PageResponse<ProductDto> response = new PageResponse<>(
                page.getContent().stream().map(productMapper::toDto).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
        return ApiResponse.success("Products retrieved successfully", response);
    }

    @Override
    public ApiResponse<PageResponse<ProductDto>> findByCategory(Long categoryId, SearchCriteria criteria) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("Category not found"));
        List<Product> products = productRepository.findByCategory(category);
        PageResponse<ProductDto> response = new PageResponse<>(
                products.stream().map(productMapper::toDto).toList(),
                0,
                products.size(),
                products.size(),
                products.isEmpty() ? 0 : 1
        );
        return ApiResponse.success("Products retrieved successfully", response);
    }

    @Override
    public ApiResponse<PageResponse<ProductDto>> findByBrand(Long brandId, SearchCriteria criteria) {
        Brand brand = brandRepository.findById(brandId)
                .orElseThrow(() -> new RuntimeException("Brand not found"));
        List<Product> products = productRepository.findByBrand(brand);
        PageResponse<ProductDto> response = new PageResponse<>(
                products.stream().map(productMapper::toDto).toList(),
                0,
                products.size(),
                products.size(),
                products.isEmpty() ? 0 : 1
        );
        return ApiResponse.success("Products retrieved successfully", response);
    }

    @Override
    public ApiResponse<PageResponse<ProductDto>> findBySize(String size, SearchCriteria criteria) {
        List<Product> products = productRepository.findBySize(size);
        PageResponse<ProductDto> response = new PageResponse<>(
                products.stream().map(productMapper::toDto).toList(),
                0,
                products.size(),
                products.size(),
                products.isEmpty() ? 0 : 1
        );
        return ApiResponse.success("Products retrieved successfully", response);
    }

    @Override
    public ApiResponse<PageResponse<ProductDto>> findByColor(String color, SearchCriteria criteria) {
        List<Product> products = productRepository.findByColor(color);
        PageResponse<ProductDto> response = new PageResponse<>(
                products.stream().map(productMapper::toDto).toList(),
                0,
                products.size(),
                products.size(),
                products.isEmpty() ? 0 : 1
        );
        return ApiResponse.success("Products retrieved successfully", response);
    }

    @Override
    public ApiResponse<PageResponse<ProductLowStockDto>> findLowStock(SearchCriteria criteria) {
        List<Product> uniqueProducts = productRepository.findLowStockProducts();
        PageResponse<ProductLowStockDto> response = new PageResponse<>(
                uniqueProducts.stream().map(productMapper::toLowStockDto).toList(),
                0,
                uniqueProducts.size(),
                uniqueProducts.size(),
                uniqueProducts.isEmpty() ? 0 : 1
        );
        return ApiResponse.success("Low stock products retrieved successfully", response);
    }

    private Pageable buildPageable(SearchCriteria criteria) {
        if (criteria == null) {
            return PageRequest.of(0, 20);
        }
        Sort sort = Sort.unsorted();
        if (criteria.getSort() != null && !criteria.getSort().isBlank()) {
            sort = Sort.by(criteria.getSort());
        }
        return PageRequest.of(
                criteria.getPage() != null ? criteria.getPage() : 0,
                criteria.getSize() != null ? criteria.getSize() : 20,
                sort
        );
    }
}