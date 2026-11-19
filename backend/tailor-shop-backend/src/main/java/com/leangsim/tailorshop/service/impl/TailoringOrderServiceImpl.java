package com.leangsim.tailorshop.service.impl;

import com.leangsim.tailorshop.dto.common.ApiResponse;
import com.leangsim.tailorshop.dto.common.PageResponse;
import com.leangsim.tailorshop.dto.common.SearchCriteria;
import com.leangsim.tailorshop.dto.tailoring.*;
import com.leangsim.tailorshop.entity.*;
import com.leangsim.tailorshop.enums.OrderPriority;
import com.leangsim.tailorshop.enums.OrderStatus;
import com.leangsim.tailorshop.exception.ResourceNotFoundException;
import com.leangsim.tailorshop.mapper.TailoringOrderMapper;
import com.leangsim.tailorshop.repository.*;
import com.leangsim.tailorshop.service.TailoringOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

@Service
@RequiredArgsConstructor
public class TailoringOrderServiceImpl implements TailoringOrderService {

    private final TailoringOrderRepository tailoringOrderRepository;
    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;
    private final MeasurementRepository measurementRepository;
    private final FabricRepository fabricRepository;
    private final PaymentRepository paymentRepository;
    private final TailoringOrderStatusHistoryRepository statusHistoryRepository;
    private final TailoringOrderMapper tailoringOrderMapper;

    @Override
    @Transactional
    public ApiResponse<TailoringOrderDto> createOrder(TailoringOrderCreateDto dto) {
        Customer customer = customerRepository.findById(dto.getCustomerId())
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        if (dto.getDeadline().isBefore(Instant.now())) {
            throw new RuntimeException("Deadline cannot be in the past");
        }
        if (dto.getDeposit().compareTo(dto.getTotalPrice()) > 0) {
            throw new RuntimeException("Deposit cannot exceed total price");
        }

        TailoringOrder order = tailoringOrderMapper.toEntity(dto);
        order.setOrderNumber(generateOrderNumber());
        order.setCustomer(customer);
        order.setTotalPrice(dto.getTotalPrice());
        order.setRemainingAmount(dto.getTotalPrice().subtract(dto.getDeposit()));
        order.setCreatedAt(Instant.now());
        order.setUpdatedAt(Instant.now());
        order.setStatus(OrderStatus.PENDING);
        TailoringOrder savedOrder = tailoringOrderRepository.save(order);
        return ApiResponse.success("Tailoring order created successfully", tailoringOrderMapper.toDto(savedOrder));
    }

    @Override
    @Transactional
    public ApiResponse<TailoringOrderDto> updateOrder(Long id, TailoringOrderUpdateDto dto) {
        TailoringOrder order = tailoringOrderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tailoring order not found"));
        tailoringOrderMapper.updateEntityFromDto(dto, order);
        order.setUpdatedAt(Instant.now());
        TailoringOrder savedOrder = tailoringOrderRepository.save(order);
        return ApiResponse.success("Tailoring order updated successfully", tailoringOrderMapper.toDto(savedOrder));
    }

    @Override
    @Transactional
    public ApiResponse<Void> deleteOrder(Long id) {
        TailoringOrder order = tailoringOrderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tailoring order not found"));
        // payments និង statusHistory នឹងត្រូវលុបតាម cascade ដោយស្វ័យប្រវត្តិ
        tailoringOrderRepository.delete(order);
        return ApiResponse.success("Tailoring order deleted successfully", null);
    }

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<TailoringOrderDto> getOrderById(Long id) {
        TailoringOrder order = tailoringOrderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tailoring order not found"));
        return ApiResponse.success("Tailoring order retrieved successfully", tailoringOrderMapper.toDto(order));
    }

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<PageResponse<TailoringOrderDto>> getAllOrders(SearchCriteria criteria) {
        Pageable pageable = buildPageable(criteria);
        Page<TailoringOrder> page = tailoringOrderRepository.findAll(pageable);
        PageResponse<TailoringOrderDto> response = new PageResponse<>(
                page.getContent().stream().map(tailoringOrderMapper::toDto).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
        return ApiResponse.success("Tailoring orders retrieved successfully", response);
    }

    @Override
    @Transactional
    public ApiResponse<TailoringOrderDto> assignTailor(Long id, Long tailorId) {
        TailoringOrder order = tailoringOrderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tailoring order not found"));
        User tailor = userRepository.findById(tailorId)
                .orElseThrow(() -> new RuntimeException("Tailor not found"));
        order.setTailor(tailor);
        order.setUpdatedAt(Instant.now());
        TailoringOrder savedOrder = tailoringOrderRepository.save(order);
        return ApiResponse.success("Tailor assigned successfully", tailoringOrderMapper.toDto(savedOrder));
    }

    @Override
    @Transactional
    public ApiResponse<TailoringOrderDto> changeStatus(Long id, OrderStatusChangeDto dto) {
        TailoringOrder order = tailoringOrderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tailoring order not found"));
        OrderStatus oldStatus = order.getStatus();
        OrderStatus newStatus = dto.getNewStatus();

        if (oldStatus == newStatus) {
            throw new RuntimeException("Order already has this status");
        }
        if (!isValidTransition(oldStatus, newStatus)) {
            throw new RuntimeException("Invalid status transition from " + oldStatus + " to " + newStatus);
        }

        order.setStatus(newStatus);
        order.setUpdatedAt(Instant.now());
        TailoringOrder savedOrder = tailoringOrderRepository.save(order);

        TailoringOrderStatusHistory history = new TailoringOrderStatusHistory();
        history.setTailoringOrder(savedOrder);
        history.setOldStatus(oldStatus);
        history.setNewStatus(newStatus);
        history.setNote(dto.getNote());
        history.setChangedAt(Instant.now());
        statusHistoryRepository.save(history);

        return ApiResponse.success("Status changed successfully", tailoringOrderMapper.toDto(savedOrder));
    }

    @Override
    @Transactional
    public ApiResponse<TailoringOrderDto> addPayment(Long id, BigDecimal amount) {
        TailoringOrder order = tailoringOrderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tailoring order not found"));
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Payment amount must be positive");
        }
        if (amount.compareTo(order.getRemainingAmount()) > 0) {
            throw new RuntimeException("Payment cannot exceed remaining amount");
        }

        order.setRemainingAmount(order.getRemainingAmount().subtract(amount));
        order.setUpdatedAt(Instant.now());
        TailoringOrder savedOrder = tailoringOrderRepository.save(order);

        Payment payment = new Payment();
        payment.setPaymentNumber(generatePaymentNumber());
        payment.setReferenceType(com.leangsim.tailorshop.enums.PaymentType.ORDER);
        payment.setReferenceId(id);
        payment.setAmount(amount);
        payment.setPaymentMethod(com.leangsim.tailorshop.enums.PaymentMethod.CASH);
        payment.setCreatedAt(Instant.now());
        payment.setTailoringOrder(savedOrder);
        paymentRepository.save(payment);

        return ApiResponse.success("Payment added successfully", tailoringOrderMapper.toDto(savedOrder));
    }

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<BigDecimal> calculateBalance(Long id) {
        TailoringOrder order = tailoringOrderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tailoring order not found"));
        return ApiResponse.success("Balance calculated successfully", order.getRemainingAmount());
    }

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<PageResponse<TailoringOrderDto>> searchOrders(TailoringOrderSearchDto dto) {
        List<TailoringOrder> orders = tailoringOrderRepository.findAll();
        if (dto != null) {
            if (dto.getStatus() != null) {
                orders = orders.stream().filter(o -> o.getStatus() == dto.getStatus()).toList();
            }
            if (dto.getPriority() != null) {
                orders = orders.stream().filter(o -> o.getPriority() == dto.getPriority()).toList();
            }
            if (dto.getCustomerId() != null) {
                orders = orders.stream().filter(o -> o.getCustomer() != null && o.getCustomer().getId().equals(dto.getCustomerId())).toList();
            }
            if (dto.getTailorId() != null) {
                orders = orders.stream().filter(o -> o.getTailor() != null && o.getTailor().getId().equals(dto.getTailorId())).toList();
            }
        }
        PageResponse<TailoringOrderDto> response = new PageResponse<>(
                orders.stream().map(tailoringOrderMapper::toDto).toList(),
                0,
                orders.size(),
                orders.size(),
                orders.isEmpty() ? 0 : 1
        );
        return ApiResponse.success("Tailoring orders retrieved successfully", response);
    }

    private boolean isValidTransition(OrderStatus oldStatus, OrderStatus newStatus) {
        if (oldStatus == OrderStatus.CANCELLED || oldStatus == OrderStatus.DELIVERED) {
            return false;
        }
        if (oldStatus == OrderStatus.COMPLETED) {
            return newStatus == OrderStatus.DELIVERED;
        }
        return switch (oldStatus) {
            case PENDING -> newStatus == OrderStatus.MEASUREMENT_TAKEN || newStatus == OrderStatus.CANCELLED;
            case MEASUREMENT_TAKEN -> newStatus == OrderStatus.CUTTING || newStatus == OrderStatus.CANCELLED;
            case CUTTING -> newStatus == OrderStatus.SEWING || newStatus == OrderStatus.CANCELLED;
            case SEWING -> newStatus == OrderStatus.FITTING || newStatus == OrderStatus.CANCELLED;
            case FITTING -> newStatus == OrderStatus.ADJUSTMENT || newStatus == OrderStatus.COMPLETED || newStatus == OrderStatus.CANCELLED;
            case ADJUSTMENT -> newStatus == OrderStatus.COMPLETED || newStatus == OrderStatus.CANCELLED;
            case COMPLETED -> newStatus == OrderStatus.DELIVERED;
            default -> false;
        };
    }

    private String generateOrderNumber() {
        return "ORD-" + java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
    }

    private String generatePaymentNumber() {
        return "PAY-" + java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
    }

    private Pageable buildPageable(SearchCriteria criteria) {
        if (criteria == null) {
            return PageRequest.of(0, 20);
        }
        Sort sort = Sort.unsorted();
        if (criteria.getSort() != null && !criteria.getSort().isBlank()) {
            sort = Sort.by(criteria.getSort());
        }
        return PageRequest.of(criteria.getPage() != null ? criteria.getPage() : 0,
                criteria.getSize() != null ? criteria.getSize() : 20, sort);
    }
}