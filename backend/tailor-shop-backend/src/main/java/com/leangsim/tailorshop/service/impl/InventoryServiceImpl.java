package com.leangsim.tailorshop.service.impl;

import com.leangsim.tailorshop.dto.common.ApiResponse;
import com.leangsim.tailorshop.dto.inventory.InventoryTransactionDto;
import com.leangsim.tailorshop.dto.inventory.StockAdjustmentRequest;
import com.leangsim.tailorshop.dto.inventory.StockInRequest;
import com.leangsim.tailorshop.dto.inventory.StockOutRequest;
import com.leangsim.tailorshop.entity.InventoryTransaction;
import com.leangsim.tailorshop.entity.Product;
import com.leangsim.tailorshop.enums.InventoryTransactionType;
import com.leangsim.tailorshop.mapper.InventoryTransactionMapper;
import com.leangsim.tailorshop.repository.InventoryTransactionRepository;
import com.leangsim.tailorshop.repository.ProductRepository;
import com.leangsim.tailorshop.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InventoryServiceImpl implements InventoryService {

    private final ProductRepository productRepository;
    private final InventoryTransactionRepository transactionRepository;
    private final InventoryTransactionMapper transactionMapper;

    @Override
    @Transactional
    public ApiResponse<InventoryTransactionDto> stockIn(StockInRequest request) {
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found"));
        int previousQuantity = product.getQuantity();
        product.setQuantity(previousQuantity + request.getQuantity());
        Product savedProduct = productRepository.save(product);

        InventoryTransaction transaction = createTransaction(savedProduct, InventoryTransactionType.STOCK_IN,
                request.getQuantity(), previousQuantity, savedProduct.getQuantity(),
                request.getReferenceType(), request.getReferenceId(), request.getNote());
        InventoryTransaction savedTransaction = transactionRepository.save(transaction);
        return ApiResponse.success("Stock increased successfully", transactionMapper.toDto(savedTransaction));
    }

    @Override
    @Transactional
    public ApiResponse<InventoryTransactionDto> stockOut(StockOutRequest request) {
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found"));
        int previousQuantity = product.getQuantity();
        if (previousQuantity < request.getQuantity()) {
            throw new RuntimeException("Insufficient stock");
        }
        product.setQuantity(previousQuantity - request.getQuantity());
        Product savedProduct = productRepository.save(product);

        InventoryTransaction transaction = createTransaction(savedProduct, InventoryTransactionType.STOCK_OUT,
                request.getQuantity(), previousQuantity, savedProduct.getQuantity(),
                request.getReferenceType(), request.getReferenceId(), request.getNote());
        InventoryTransaction savedTransaction = transactionRepository.save(transaction);
        return ApiResponse.success("Stock decreased successfully", transactionMapper.toDto(savedTransaction));
    }

    @Override
    @Transactional
    public ApiResponse<InventoryTransactionDto> adjustStock(StockAdjustmentRequest request) {
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found"));
        int previousQuantity = product.getQuantity();
        int newQuantity = request.getNewQuantity();
        if (newQuantity < 0) {
            throw new RuntimeException("Quantity cannot be negative");
        }
        product.setQuantity(newQuantity);
        Product savedProduct = productRepository.save(product);

        int difference = newQuantity - previousQuantity;
        InventoryTransactionType type = difference >= 0 ? InventoryTransactionType.STOCK_IN : InventoryTransactionType.STOCK_OUT;
        InventoryTransaction transaction = createTransaction(savedProduct, type, Math.abs(difference),
                previousQuantity, newQuantity, "ADJUSTMENT", null, request.getReason());
        InventoryTransaction savedTransaction = transactionRepository.save(transaction);
        return ApiResponse.success("Stock adjusted successfully", transactionMapper.toDto(savedTransaction));
    }

    @Override
    @Transactional
    public ApiResponse<InventoryTransactionDto> recordDamage(Long productId, int quantity, String note) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        int previousQuantity = product.getQuantity();
        if (previousQuantity < quantity) {
            throw new RuntimeException("Insufficient stock");
        }
        product.setQuantity(previousQuantity - quantity);
        Product savedProduct = productRepository.save(product);

        InventoryTransaction transaction = createTransaction(savedProduct, InventoryTransactionType.DAMAGE,
                quantity, previousQuantity, savedProduct.getQuantity(), "DAMAGE", null, note);
        InventoryTransaction savedTransaction = transactionRepository.save(transaction);
        return ApiResponse.success("Damage recorded successfully", transactionMapper.toDto(savedTransaction));
    }

    @Override
    @Transactional
    public ApiResponse<InventoryTransactionDto> recordReturn(Long productId, int quantity, String note) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        int previousQuantity = product.getQuantity();
        product.setQuantity(previousQuantity + quantity);
        Product savedProduct = productRepository.save(product);

        InventoryTransaction transaction = createTransaction(savedProduct, InventoryTransactionType.RETURN,
                quantity, previousQuantity, savedProduct.getQuantity(), "RETURN", null, note);
        InventoryTransaction savedTransaction = transactionRepository.save(transaction);
        return ApiResponse.success("Return recorded successfully", transactionMapper.toDto(savedTransaction));
    }

    @Override
    public ApiResponse<java.util.List<InventoryTransactionDto>> getTransactionsByProductId(Long productId) {
        List<InventoryTransaction> transactions = transactionRepository.findByProductIdOrderByCreatedAtDesc(productId);
        return ApiResponse.success("Transactions retrieved successfully",
                transactions.stream().map(transactionMapper::toDto).toList());
    }

    @Override
    public ApiResponse<java.util.List<InventoryTransactionDto>> getTransactionsByReference(String referenceType, Long referenceId) {
        List<InventoryTransaction> transactions = transactionRepository.findByReferenceTypeAndReferenceId(referenceType, referenceId);
        return ApiResponse.success("Transactions retrieved successfully",
                transactions.stream().map(transactionMapper::toDto).toList());
    }

    private InventoryTransaction createTransaction(Product product, InventoryTransactionType type, int quantity,
                                                    int previousQuantity, int newQuantity,
                                                    String referenceType, Long referenceId, String note) {
        InventoryTransaction transaction = new InventoryTransaction();
        transaction.setProduct(product);
        transaction.setType(type);
        transaction.setQuantity(quantity);
        transaction.setPreviousQuantity(previousQuantity);
        transaction.setNewQuantity(newQuantity);
        transaction.setReferenceType(referenceType);
        transaction.setReferenceId(referenceId);
        transaction.setNote(note);
        transaction.setCreatedAt(java.time.Instant.now());
        return transaction;
    }
}