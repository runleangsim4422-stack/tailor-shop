package com.leangsim.tailorshop.controller;

import com.leangsim.tailorshop.dto.common.ApiResponse;
import com.leangsim.tailorshop.dto.common.PageResponse;
import com.leangsim.tailorshop.dto.common.SearchCriteria;
import com.leangsim.tailorshop.dto.product.*;
import com.leangsim.tailorshop.service.ProductService;
import com.leangsim.tailorshop.service.ProductImageStorageService;
import com.leangsim.tailorshop.repository.ProductRepository;
import com.leangsim.tailorshop.mapper.ProductMapper;
import com.leangsim.tailorshop.entity.Product;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.MediaType;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
@Tag(name = "Product", description = "Product management API")
public class ProductController {

    private final ProductService productService;

    private final ProductImageStorageService imageStorageService;

    private final ProductRepository productRepository;

    private final ProductMapper productMapper;

    // Create Product
    @PostMapping
    @Operation(summary = "Create product")
    public ResponseEntity<ApiResponse<ProductDto>> create(
            @RequestBody ProductCreateDto dto) {

        return ResponseEntity.ok(
                productService.createProduct(dto)
        );
    }

    // Get Product by ID
    @GetMapping("/{id}")
    @Operation(summary = "Get product by ID")
    public ResponseEntity<ApiResponse<ProductDto>> getById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                productService.getProductById(id)
        );
    }

    // Get All Products
    @GetMapping
    @Operation(summary = "Get all products")
    public ResponseEntity<ApiResponse<PageResponse<ProductDto>>> getAll(
            SearchCriteria criteria) {

        return ResponseEntity.ok(
                productService.getAllProducts(criteria)
        );
    }

    // Update Product
    @PutMapping("/{id}")
    @Operation(summary = "Update product")
    public ResponseEntity<ApiResponse<ProductDto>> update(
            @PathVariable Long id,
            @RequestBody ProductUpdateDto dto) {

        return ResponseEntity.ok(
                productService.updateProduct(id, dto)
        );
    }

    // Upload Product Image - ADMIN only
    @PostMapping(
            value = "/{id}/image",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Upload product image (ADMIN only)")
    public ResponseEntity<ApiResponse<ProductDto>> uploadImage(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) {

        // Find Product
        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Product not found")
                );

        // រក្សាទុក URL រូបភាពចាស់
        String oldImageUrl = product.getImageUrl();

        // Upload រូបភាពថ្មីទៅ Folder
        String newImageUrl = imageStorageService.store(file);

        // Save URL រូបភាពថ្មីទៅ Product
        product.setImageUrl(newImageUrl);

        Product saved = productRepository.save(product);

        // លុបរូបភាពចាស់ ប្រសិនបើមាន
        if (oldImageUrl != null &&
                !oldImageUrl.equals(newImageUrl)) {

            imageStorageService.delete(oldImageUrl);
        }

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Product image uploaded successfully",
                        productMapper.toDto(saved)
                )
        );
    }

    // Delete Product Image - ADMIN only
    @DeleteMapping("/{id}/image")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete product image (ADMIN only)")
    public ResponseEntity<ApiResponse<ProductDto>> deleteImage(
            @PathVariable Long id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Product not found")
                );

        // លុប File រូបភាពចេញពី Folder
        imageStorageService.delete(product.getImageUrl());

        // លុប URL ចេញពី Product
        product.setImageUrl(null);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Product image deleted successfully",
                        productMapper.toDto(
                                productRepository.save(product)
                        )
                )
        );
    }

    // Delete Product
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete product")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                productService.deleteProduct(id)
        );
    }
}