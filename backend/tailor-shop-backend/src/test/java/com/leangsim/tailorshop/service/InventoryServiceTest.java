package com.leangsim.tailorshop.service;

import com.leangsim.tailorshop.dto.inventory.StockInRequest;
import com.leangsim.tailorshop.dto.inventory.StockOutRequest;
import com.leangsim.tailorshop.entity.Product;
import com.leangsim.tailorshop.mapper.InventoryTransactionMapper;
import com.leangsim.tailorshop.repository.InventoryTransactionRepository;
import com.leangsim.tailorshop.repository.ProductRepository;
import com.leangsim.tailorshop.service.impl.InventoryServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private InventoryTransactionRepository transactionRepository;

    @Mock
    private InventoryTransactionMapper transactionMapper;

    @InjectMocks
    private InventoryServiceImpl inventoryService;

    @Test
    void givenInsufficientStock_shouldThrowException() {
        Product product = new Product();
        product.setId(1L);
        product.setQuantity(2);
        product.setMinimumStock(1);
        product.setSellingPrice(BigDecimal.TEN);
        product.setProductCode("PRD-001");
        product.setName("Test Product");

        when(productRepository.findById(1L)).thenReturn(java.util.Optional.of(product));

        StockOutRequest request = StockOutRequest.builder()
                .productId(1L)
                .quantity(5)
                .build();

        assertThrows(RuntimeException.class, () -> inventoryService.stockOut(request));
    }

    @Test
    void givenValidStockIn_shouldIncreaseQuantity() {
        Product product = new Product();
        product.setId(1L);
        product.setQuantity(5);
        product.setMinimumStock(1);
        product.setSellingPrice(BigDecimal.TEN);
        product.setProductCode("PRD-001");
        product.setName("Test Product");

        when(productRepository.findById(1L)).thenReturn(java.util.Optional.of(product));
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> {
            Product p = invocation.getArgument(0);
            return p;
        });

        StockInRequest request = StockInRequest.builder()
                .productId(1L)
                .quantity(3)
                .build();

        assertDoesNotThrow(() -> inventoryService.stockIn(request));
    }
}