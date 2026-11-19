package com.leangsim.tailorshop.service.impl;

import com.leangsim.tailorshop.dto.sale.CheckoutItemDto;
import com.leangsim.tailorshop.dto.sale.CheckoutRequestDto;
import com.leangsim.tailorshop.dto.sale.SaleDto;
import com.leangsim.tailorshop.entity.*;
import com.leangsim.tailorshop.enums.*;
import com.leangsim.tailorshop.exception.BadRequestException;
import com.leangsim.tailorshop.exception.InsufficientStockException;
import com.leangsim.tailorshop.exception.ResourceNotFoundException;
import com.leangsim.tailorshop.mapper.SaleMapper;
import com.leangsim.tailorshop.repository.*;
import com.leangsim.tailorshop.security.SecurityUtils;
import com.leangsim.tailorshop.service.MyPurchaseService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

@Service
@RequiredArgsConstructor
public class MyPurchaseServiceImpl implements MyPurchaseService {

    private final SaleRepository saleRepository;
    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;
    private final PaymentRepository paymentRepository;
    private final InventoryTransactionRepository inventoryTransactionRepository;
    private final SaleMapper saleMapper;
    private final SecurityUtils securityUtils;

    @Override
    @Transactional
    public SaleDto checkout(CheckoutRequestDto dto) {
        User buyer = currentUser();
        Customer customer = findOrCreateCustomer(buyer);

        PaymentMethod method = dto.getPaymentMethod();
        if (method != PaymentMethod.ABA
                && method != PaymentMethod.BANK_TRANSFER
                && method != PaymentMethod.CASH) {
            throw new BadRequestException("Unsupported payment method");
        }

        // Merge duplicate products so stock is checked once per product
        Map<Long, Integer> wanted = new LinkedHashMap<>();
        for (CheckoutItemDto item : dto.getItems()) {
            wanted.merge(item.getProductId(), item.getQuantity(), Integer::sum);
        }

        Sale sale = new Sale();
        List<InventoryTransaction> transactions = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO;

        for (Map.Entry<Long, Integer> entry : wanted.entrySet()) {
            Product product = productRepository.findById(entry.getKey())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Product not found: " + entry.getKey()));
            int qty = entry.getValue();

            if (product.getStatus() != ProductStatus.ACTIVE) {
                throw new BadRequestException("Product is not available: " + product.getName());
            }
            if (product.getQuantity() < qty) {
                throw new InsufficientStockException(
                        "Insufficient stock for product: " + product.getName());
            }

            // Price always comes from the database, never from the client
            BigDecimal unitPrice = product.getSellingPrice();
            BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(qty));
            subtotal = subtotal.add(lineTotal);

            int previousQty = product.getQuantity();
            product.setQuantity(previousQty - qty);
            productRepository.save(product);

            InventoryTransaction tx = new InventoryTransaction();
            tx.setProduct(product);
            tx.setType(InventoryTransactionType.SALE);
            tx.setQuantity(qty);
            tx.setPreviousQuantity(previousQty);
            tx.setNewQuantity(product.getQuantity());
            tx.setReferenceType("SALE");
            tx.setCreatedAt(Instant.now());
            transactions.add(tx);

            SaleItem item = new SaleItem();
            item.setSale(sale);
            item.setProduct(product);
            item.setQuantity(qty);
            item.setUnitPrice(unitPrice);
            item.setDiscount(BigDecimal.ZERO);
            item.setSubtotal(lineTotal);
            sale.getItems().add(item);
        }

        // ABA / bank transfer = recorded as paid in full.
        // CASH = customer pays at the shop when picking up.
        boolean paidNow = method != PaymentMethod.CASH;
        BigDecimal paid = paidNow ? subtotal : BigDecimal.ZERO;

        sale.setInvoiceNumber(generateInvoiceNumber());
        sale.setCustomer(customer);
        sale.setSeller(buyer);
        sale.setSubtotal(subtotal);
        sale.setDiscount(BigDecimal.ZERO);
        sale.setTax(BigDecimal.ZERO);
        sale.setTotal(subtotal);
        sale.setPaidAmount(paid);
        sale.setRemainingAmount(subtotal.subtract(paid));
        sale.setPaymentStatus(paidNow ? PaymentStatus.PAID : PaymentStatus.UNPAID);
        sale.setSaleStatus(paidNow ? SaleStatus.COMPLETED : SaleStatus.PENDING);
        sale.setCreatedAt(Instant.now());

        Sale savedSale = saleRepository.save(sale);

        for (InventoryTransaction tx : transactions) {
            tx.setReferenceId(savedSale.getId());
            inventoryTransactionRepository.save(tx);
        }

        if (paidNow) {
            Payment payment = new Payment();
            payment.setPaymentNumber(generatePaymentNumber());
            payment.setReferenceType(PaymentType.SALE);
            payment.setReferenceId(savedSale.getId());
            payment.setPaymentMethod(method);
            payment.setAmount(subtotal);
            payment.setNote("Online purchase");
            payment.setCreatedAt(Instant.now());
            payment.setCreatedBy(buyer);
            payment.setSale(savedSale);
            paymentRepository.save(payment);
        }

        return saleMapper.toDto(savedSale);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SaleDto> myPurchases() {
        User buyer = currentUser();
        if (buyer.getEmail() == null) {
            return List.of();
        }
        return customerRepository.findByEmailIgnoreCase(buyer.getEmail())
                .map(c -> saleRepository.findByCustomerIdOrderByCreatedAtDesc(c.getId())
                        .stream().map(saleMapper::toDto).toList())
                .orElse(List.of());
    }

    private User currentUser() {
        String username = securityUtils.getCurrentUsername();
        if (username == null) {
            throw new BadRequestException("Cannot determine current user");
        }
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
    }

    private Customer findOrCreateCustomer(User user) {
        if (user.getEmail() == null || user.getEmail().isBlank()) {
            throw new BadRequestException("Your account has no email");
        }
        return customerRepository.findByEmailIgnoreCase(user.getEmail())
                .orElseGet(() -> {
                    Customer c = new Customer();
                    c.setCustomerCode("CUS-" + UUID.randomUUID().toString()
                            .substring(0, 8).toUpperCase(Locale.ROOT));
                    c.setName(user.getFullName());
                    c.setPhone(user.getPhone());
                    c.setEmail(user.getEmail());
                    c.setAddress(user.getAddress());
                    c.setGender(user.getGender());
                    c.setNote("Online customer");
                    return customerRepository.save(c);
                });
    }

    private String generateInvoiceNumber() {
        return "INV-" + java.time.LocalDateTime.now()
                .format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));
    }

    private String generatePaymentNumber() {
        return "PAY-" + java.time.LocalDateTime.now()
                .format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));
    }
}