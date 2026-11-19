package com.leangsim.tailorshop.service.impl;

import com.leangsim.tailorshop.dto.common.ApiResponse;
import com.leangsim.tailorshop.dto.common.PageResponse;
import com.leangsim.tailorshop.dto.common.SearchCriteria;
import com.leangsim.tailorshop.dto.sale.*;
import com.leangsim.tailorshop.entity.*;
import com.leangsim.tailorshop.enums.*;
import com.leangsim.tailorshop.exception.BadRequestException;
import com.leangsim.tailorshop.exception.InsufficientStockException;
import com.leangsim.tailorshop.exception.ResourceNotFoundException;
import com.leangsim.tailorshop.mapper.SaleMapper;
import com.leangsim.tailorshop.repository.*;
import com.leangsim.tailorshop.security.SecurityUtils;
import com.leangsim.tailorshop.service.SaleService;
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
public class SaleServiceImpl implements SaleService {

    private final SaleRepository saleRepository;
    private final SaleItemRepository saleItemRepository;
    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;
    private final PaymentRepository paymentRepository;
    private final InventoryTransactionRepository inventoryTransactionRepository;
    private final SaleMapper saleMapper;
    private final SecurityUtils securityUtils;

    @Override
    @Transactional
    public ApiResponse<SaleDto> createSale(SaleCreateDto dto) {
        Customer customer = dto.getCustomerId() != null
                ? customerRepository.findById(dto.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"))
                : null;

        // FIX: seller = អ្នកដែលកំពុង login (មុនកែ: findById(1L) ជាប់ hardcode)
        String username = securityUtils.getCurrentUsername();
        if (username == null) {
            throw new BadRequestException("Cannot determine current user");
        }
        User seller = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Seller not found: " + username));

        Sale sale = new Sale();
        sale.setInvoiceNumber(generateInvoiceNumber());
        sale.setCustomer(customer);
        sale.setSeller(seller);
        sale.setSubtotal(dto.getSubtotal());
        sale.setDiscount(dto.getDiscount());
        sale.setTax(dto.getTax());
        sale.setTotal(dto.getTotal());
        sale.setPaidAmount(dto.getPaidAmount());
        sale.setRemainingAmount(dto.getRemainingAmount());
        sale.setPaymentStatus(calcPaymentStatus(dto.getPaidAmount(), dto.getTotal()));
        sale.setSaleStatus(dto.getSaleStatus() != null ? dto.getSaleStatus() : SaleStatus.COMPLETED);
        sale.setCreatedAt(Instant.now());

        List<InventoryTransaction> transactions = new ArrayList<>();

        if (dto.getItems() != null && !dto.getItems().isEmpty()) {
            for (SaleItemCreateDto itemDto : dto.getItems()) {
                Product product = productRepository.findById(itemDto.getProductId())
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Product not found: " + itemDto.getProductId()));

                if (product.getQuantity() < itemDto.getQuantity()) {
                    throw new InsufficientStockException(
                            "Insufficient stock for product: " + product.getName());
                }

                int previousQty = product.getQuantity();
                product.setQuantity(previousQty - itemDto.getQuantity());
                productRepository.save(product);

                InventoryTransaction transaction = new InventoryTransaction();
                transaction.setProduct(product);
                transaction.setType(InventoryTransactionType.SALE);
                transaction.setQuantity(itemDto.getQuantity());
                transaction.setPreviousQuantity(previousQty);
                transaction.setNewQuantity(product.getQuantity());
                transaction.setReferenceType("SALE");
                transaction.setCreatedAt(Instant.now());
                transactions.add(transaction);

                SaleItem item = new SaleItem();
                item.setSale(sale);
                item.setProduct(product);
                item.setQuantity(itemDto.getQuantity());
                item.setUnitPrice(itemDto.getUnitPrice());
                item.setDiscount(itemDto.getDiscount());
                item.setSubtotal(itemDto.getSubtotal());
                sale.getItems().add(item);
            }
        }

        Sale savedSale = saleRepository.save(sale);

        // FIX: ដាក់ referenceId = id របស់ sale (មុនកែ: null)
        for (InventoryTransaction t : transactions) {
            t.setReferenceId(savedSale.getId());
            inventoryTransactionRepository.save(t);
        }

        return ApiResponse.success("Sale completed successfully", saleMapper.toDto(savedSale));
    }

    @Override
    @Transactional
    public ApiResponse<SaleDto> updateSale(Long id, SaleUpdateDto dto) {
        Sale sale = saleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sale not found"));
        sale.setSubtotal(dto.getSubtotal());
        sale.setDiscount(dto.getDiscount());
        sale.setTax(dto.getTax());
        sale.setTotal(dto.getTotal());
        sale.setPaidAmount(dto.getPaidAmount());
        sale.setRemainingAmount(dto.getRemainingAmount());
        sale.setPaymentStatus(calcPaymentStatus(dto.getPaidAmount(), dto.getTotal()));
        if (dto.getSaleStatus() != null) {
            sale.setSaleStatus(dto.getSaleStatus());
        }
        Sale savedSale = saleRepository.save(sale);
        return ApiResponse.success("Sale updated successfully", saleMapper.toDto(savedSale));
    }

    @Override
    @Transactional
    public ApiResponse<Void> cancelSale(Long id) {
        Sale sale = saleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sale not found"));
        if (sale.getSaleStatus() == SaleStatus.CANCELLED) {
            throw new BadRequestException("Sale is already cancelled");
        }

        // FIX: សង stock ត្រឡប់ (មុនកែ: cancel មិនសង stock)
        for (SaleItem item : sale.getItems()) {
            Product product = item.getProduct();
            int previousQty = product.getQuantity();
            product.setQuantity(previousQty + item.getQuantity());
            productRepository.save(product);

            InventoryTransaction transaction = new InventoryTransaction();
            transaction.setProduct(product);
            transaction.setType(InventoryTransactionType.RETURN);
            transaction.setQuantity(item.getQuantity());
            transaction.setPreviousQuantity(previousQty);
            transaction.setNewQuantity(product.getQuantity());
            transaction.setReferenceType("SALE_CANCEL");
            transaction.setReferenceId(sale.getId());
            transaction.setCreatedAt(Instant.now());
            inventoryTransactionRepository.save(transaction);
        }

        sale.setSaleStatus(SaleStatus.CANCELLED);
        saleRepository.save(sale);
        return ApiResponse.success("Sale cancelled successfully", null);
    }

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<SaleDto> getSaleById(Long id) {
        Sale sale = saleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sale not found"));
        return ApiResponse.success("Sale retrieved successfully", saleMapper.toDto(sale));
    }

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<PageResponse<SaleDto>> getAllSales(SearchCriteria criteria) {
        Pageable pageable = criteria == null
                ? PageRequest.of(0, 20)
                : PageRequest.of(
                criteria.getPage() != null ? criteria.getPage() : 0,
                criteria.getSize() != null ? criteria.getSize() : 20);
        Page<Sale> page = saleRepository.findAll(pageable);
        PageResponse<SaleDto> response = new PageResponse<>(
                page.getContent().stream().map(saleMapper::toDto).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
        return ApiResponse.success("Sales retrieved successfully", response);
    }

    private PaymentStatus calcPaymentStatus(BigDecimal paid, BigDecimal total) {
        if (paid.compareTo(BigDecimal.ZERO) == 0) {
            return PaymentStatus.UNPAID;
        }
        return paid.compareTo(total) >= 0 ? PaymentStatus.PAID : PaymentStatus.PARTIALLY_PAID;
    }

    private String generateInvoiceNumber() {
        return "INV-" + java.time.LocalDateTime.now()
                .format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));
    }
}