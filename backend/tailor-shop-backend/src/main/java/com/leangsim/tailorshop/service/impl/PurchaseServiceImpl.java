package com.leangsim.tailorshop.service.impl;

import com.leangsim.tailorshop.dto.common.ApiResponse;
import com.leangsim.tailorshop.dto.common.PageResponse;
import com.leangsim.tailorshop.dto.common.SearchCriteria;
import com.leangsim.tailorshop.dto.purchase.PurchaseDto;
import com.leangsim.tailorshop.dto.purchase.PurchaseCreateDto;
import com.leangsim.tailorshop.dto.purchase.PurchaseUpdateDto;
import com.leangsim.tailorshop.entity.Purchase;
import com.leangsim.tailorshop.entity.PurchaseItem;
import com.leangsim.tailorshop.entity.Supplier;
import com.leangsim.tailorshop.enums.PaymentStatus;
import com.leangsim.tailorshop.enums.PurchaseStatus;
import com.leangsim.tailorshop.mapper.PurchaseMapper;
import com.leangsim.tailorshop.repository.PurchaseRepository;
import com.leangsim.tailorshop.repository.SupplierRepository;
import com.leangsim.tailorshop.service.PurchaseService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

@Service
@RequiredArgsConstructor
public class PurchaseServiceImpl implements PurchaseService {

    private final PurchaseRepository purchaseRepository;
    private final SupplierRepository supplierRepository;
    private final PurchaseMapper purchaseMapper;

    @Override
    @Transactional
    public ApiResponse<PurchaseDto> createPurchase(PurchaseCreateDto dto) {
        Supplier supplier = supplierRepository.findById(dto.getSupplierId())
                .orElseThrow(() -> new RuntimeException("Supplier not found"));
        Purchase purchase = new Purchase();
        purchase.setPurchaseNumber(generatePurchaseNumber());
        purchase.setSupplier(supplier);
        purchase.setSubtotal(dto.getSubtotal());
        purchase.setDiscount(dto.getDiscount());
        purchase.setTotal(dto.getTotal());
        purchase.setPaidAmount(dto.getPaidAmount());
        purchase.setRemainingAmount(dto.getRemainingAmount());
        purchase.setPaymentStatus(dto.getPaidAmount().compareTo(BigDecimal.ZERO) == 0 ? PaymentStatus.UNPAID :
                dto.getPaidAmount().compareTo(dto.getTotal()) >= 0 ? PaymentStatus.PAID : PaymentStatus.PARTIALLY_PAID);
        purchase.setPurchaseStatus(dto.getPurchaseStatus());
        purchase.setPurchaseDate(dto.getPurchaseDate());
        purchase.setCreatedAt(Instant.now());
        Purchase savedPurchase = purchaseRepository.save(purchase);
        return ApiResponse.success("Purchase created successfully", purchaseMapper.toDto(savedPurchase));
    }

    @Override
    @Transactional
    public ApiResponse<PurchaseDto> updatePurchase(Long id, PurchaseUpdateDto dto) {
        Purchase purchase = purchaseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Purchase not found"));
        purchase.setSubtotal(dto.getSubtotal());
        purchase.setDiscount(dto.getDiscount());
        purchase.setTotal(dto.getTotal());
        purchase.setPaidAmount(dto.getPaidAmount());
        purchase.setRemainingAmount(dto.getRemainingAmount());
        purchase.setPaymentStatus(dto.getPaidAmount().compareTo(BigDecimal.ZERO) == 0 ? PaymentStatus.UNPAID :
                dto.getPaidAmount().compareTo(dto.getTotal()) >= 0 ? PaymentStatus.PAID : PaymentStatus.PARTIALLY_PAID);
        if (dto.getPurchaseStatus() != null) {
            purchase.setPurchaseStatus(dto.getPurchaseStatus());
        }
        Purchase savedPurchase = purchaseRepository.save(purchase);
        return ApiResponse.success("Purchase updated successfully", purchaseMapper.toDto(savedPurchase));
    }

    @Override
    @Transactional
    public ApiResponse<Void> deletePurchase(Long id) {
        if (!purchaseRepository.existsById(id)) {
            throw new RuntimeException("Purchase not found");
        }
        purchaseRepository.deleteById(id);
        return ApiResponse.success("Purchase deleted successfully", null);
    }

    @Override
    public ApiResponse<PurchaseDto> getPurchaseById(Long id) {
        Purchase purchase = purchaseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Purchase not found"));
        return ApiResponse.success("Purchase retrieved successfully", purchaseMapper.toDto(purchase));
    }

    @Override
    public ApiResponse<PageResponse<PurchaseDto>> getAllPurchases(SearchCriteria criteria) {
        Pageable pageable = criteria == null ? PageRequest.of(0, 20) : PageRequest.of(criteria.getPage() != null ? criteria.getPage() : 0, criteria.getSize() != null ? criteria.getSize() : 20);
        Page<Purchase> page = purchaseRepository.findAll(pageable);
        PageResponse<PurchaseDto> response = new PageResponse<>(
                page.getContent().stream().map(purchaseMapper::toDto).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
        return ApiResponse.success("Purchases retrieved successfully", response);
    }

    @Override
    @Transactional
    public ApiResponse<PurchaseDto> receivePurchase(Long id) {
        Purchase purchase = purchaseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Purchase not found"));
        purchase.setPurchaseStatus(PurchaseStatus.RECEIVED);
        Purchase savedPurchase = purchaseRepository.save(purchase);
        return ApiResponse.success("Purchase received successfully", purchaseMapper.toDto(savedPurchase));
    }

    private String generatePurchaseNumber() {
        return "PUR-" + java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
    }
}