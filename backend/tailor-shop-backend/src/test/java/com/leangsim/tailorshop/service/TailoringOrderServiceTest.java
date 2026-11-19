package com.leangsim.tailorshop.service;

import com.leangsim.tailorshop.dto.tailoring.OrderStatusChangeDto;
import com.leangsim.tailorshop.dto.tailoring.TailoringOrderCreateDto;
import com.leangsim.tailorshop.entity.TailoringOrder;
import com.leangsim.tailorshop.enums.OrderPriority;
import com.leangsim.tailorshop.enums.OrderStatus;
import com.leangsim.tailorshop.mapper.TailoringOrderMapper;
import com.leangsim.tailorshop.repository.*;
import com.leangsim.tailorshop.service.impl.TailoringOrderServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TailoringOrderServiceTest {

    @Mock
    private TailoringOrderRepository tailoringOrderRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private MeasurementRepository measurementRepository;

    @Mock
    private FabricRepository fabricRepository;

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private TailoringOrderStatusHistoryRepository statusHistoryRepository;

    @Mock
    private TailoringOrderMapper tailoringOrderMapper;

    @InjectMocks
    private TailoringOrderServiceImpl tailoringOrderService;

    @Test
    void givenPastDeadline_shouldThrowException() {
        TailoringOrderCreateDto dto = TailoringOrderCreateDto.builder()
                .customerId(1L)
                .garmentType("Shirt")
                .quantity(1)
                .unitPrice(BigDecimal.TEN)
                .totalPrice(BigDecimal.TEN)
                .deposit(BigDecimal.ZERO)
                .remainingAmount(BigDecimal.TEN)
                .deadline(Instant.now().minusSeconds(3600))
                .priority(OrderPriority.NORMAL)
                .status(OrderStatus.PENDING)
                .build();

        assertThrows(RuntimeException.class, () -> tailoringOrderService.createOrder(dto));
    }

    @Test
    void givenDepositExceedsTotal_shouldThrowException() {
        TailoringOrderCreateDto dto = TailoringOrderCreateDto.builder()
                .customerId(1L)
                .garmentType("Shirt")
                .quantity(1)
                .unitPrice(BigDecimal.TEN)
                .totalPrice(BigDecimal.TEN)
                .deposit(BigDecimal.valueOf(15))
                .remainingAmount(BigDecimal.TEN)
                .deadline(Instant.now().plusSeconds(3600))
                .priority(OrderPriority.NORMAL)
                .status(OrderStatus.PENDING)
                .build();

        assertThrows(RuntimeException.class, () -> tailoringOrderService.createOrder(dto));
    }

    @Test
    void givenInvalidStatusTransition_shouldFail() {
        OrderStatusChangeDto dto = OrderStatusChangeDto.builder()
                .newStatus(OrderStatus.CUTTING)
                .build();

        TailoringOrder order = new TailoringOrder();
        order.setStatus(OrderStatus.COMPLETED);

        assertThrows(RuntimeException.class, () -> {
            tailoringOrderService.changeStatus(1L, dto);
        });
    }
}