package com.leangsim.tailorshop.service;

import com.leangsim.tailorshop.dto.product.ProductCreateDto;
import com.leangsim.tailorshop.repository.ProductRepository;
import com.leangsim.tailorshop.service.impl.ProductServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductServiceImpl productService;

    @Test
    void givenExistingProductCode_shouldThrowException() {
        ProductCreateDto dto = ProductCreateDto.builder()
                .productCode("PRD-001")
                .name("Test Product")
                .categoryId(1L)
                .brandId(1L)
                .costPrice(java.math.BigDecimal.TEN)
                .sellingPrice(java.math.BigDecimal.valueOf(20))
                .quantity(5)
                .minimumStock(2)
                .build();

        when(productRepository.existsByProductCode("PRD-001")).thenReturn(true);

        assertThrows(RuntimeException.class, () -> productService.createProduct(dto));
    }
}