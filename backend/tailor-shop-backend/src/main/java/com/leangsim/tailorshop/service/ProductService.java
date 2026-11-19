package com.leangsim.tailorshop.service;

import com.leangsim.tailorshop.dto.common.ApiResponse;
import com.leangsim.tailorshop.dto.common.PageResponse;
import com.leangsim.tailorshop.dto.common.SearchCriteria;
import com.leangsim.tailorshop.dto.product.ProductDto;
import com.leangsim.tailorshop.dto.product.ProductCreateDto;
import com.leangsim.tailorshop.dto.product.ProductUpdateDto;
import com.leangsim.tailorshop.dto.product.ProductLowStockDto;

public interface ProductService {
    ApiResponse<ProductDto> createProduct(ProductCreateDto dto);
    ApiResponse<ProductDto> updateProduct(Long id, ProductUpdateDto dto);
    ApiResponse<Void> deleteProduct(Long id);
    ApiResponse<ProductDto> getProductById(Long id);
    ApiResponse<PageResponse<ProductDto>> getAllProducts(SearchCriteria criteria);
    ApiResponse<PageResponse<ProductDto>> searchProducts(String keyword, SearchCriteria criteria);
    ApiResponse<PageResponse<ProductDto>> findByCategory(Long categoryId, SearchCriteria criteria);
    ApiResponse<PageResponse<ProductDto>> findByBrand(Long brandId, SearchCriteria criteria);
    ApiResponse<PageResponse<ProductDto>> findBySize(String size, SearchCriteria criteria);
    ApiResponse<PageResponse<ProductDto>> findByColor(String color, SearchCriteria criteria);
    ApiResponse<PageResponse<ProductLowStockDto>> findLowStock(SearchCriteria criteria);
}