package com.leangsim.tailorshop.service;

import com.leangsim.tailorshop.dto.tailoring.MyOrderCreateDto;
import com.leangsim.tailorshop.dto.tailoring.TailoringOrderDto;
import com.leangsim.tailorshop.entity.Customer;
import com.leangsim.tailorshop.entity.Measurement;
import com.leangsim.tailorshop.entity.TailoringOrder;
import com.leangsim.tailorshop.entity.User;
import com.leangsim.tailorshop.enums.Gender;
import com.leangsim.tailorshop.enums.OrderPriority;
import com.leangsim.tailorshop.enums.OrderStatus;
import com.leangsim.tailorshop.exception.BadRequestException;
import com.leangsim.tailorshop.exception.ResourceNotFoundException;
import com.leangsim.tailorshop.mapper.TailoringOrderMapper;
import com.leangsim.tailorshop.repository.CustomerRepository;
import com.leangsim.tailorshop.repository.MeasurementRepository;
import com.leangsim.tailorshop.repository.TailoringOrderRepository;
import com.leangsim.tailorshop.repository.UserRepository;
import com.leangsim.tailorshop.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

/**
 * Tailoring orders placed by a logged-in USER.
 * Orders are stored in the same table as staff orders, so ADMIN and SELLER
 * see them in the existing Orders page (/api/v1/orders).
 */
@Service
@RequiredArgsConstructor
public class MyOrderService {

    private final SecurityUtils securityUtils;
    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final MeasurementRepository measurementRepository;
    private final TailoringOrderRepository orderRepository;
    private final TailoringOrderMapper orderMapper;

    @Transactional
    public TailoringOrderDto create(MyOrderCreateDto dto) {
        if (dto.getDeadline().isBefore(Instant.now())) {
            throw new BadRequestException("Deadline cannot be in the past");
        }

        User user = currentUser();
        Customer customer = findOrCreateCustomer(user);

        Measurement measurement = null;
        if (dto.getMeasurement() != null) {
            measurement = new Measurement();
            BeanUtils.copyProperties(dto.getMeasurement(), measurement);
            measurement.setCustomer(customer);
            if (measurement.getMeasurementName() == null || measurement.getMeasurementName().isBlank()) {
                measurement.setMeasurementName("Online measurements");
            }
            measurement = measurementRepository.save(measurement);
        }

        String userNote = dto.getNote() == null ? "" : dto.getNote().trim();
        Instant now = Instant.now();

        TailoringOrder order = new TailoringOrder();
        order.setOrderNumber(generateOrderNumber());
        order.setCustomer(customer);
        order.setMeasurement(measurement);
        order.setGarmentType(dto.getGarmentType().trim());
        order.setColor(dto.getColor());
        order.setStyle(dto.getStyle());
        order.setDescription(dto.getDescription());
        order.setQuantity(dto.getQuantity());
        // Price is quoted by staff later.
        order.setUnitPrice(BigDecimal.ZERO);
        order.setTotalPrice(BigDecimal.ZERO);
        order.setDeposit(BigDecimal.ZERO);
        order.setRemainingAmount(BigDecimal.ZERO);
        order.setDeadline(dto.getDeadline());
        order.setPriority(OrderPriority.NORMAL);
        order.setStatus(OrderStatus.PENDING);
        order.setNote(("Online order. " + userNote).trim());
        order.setCreatedAt(now);
        order.setUpdatedAt(now);

        return orderMapper.toDto(orderRepository.save(order));
    }

    @Transactional(readOnly = true)
    public List<TailoringOrderDto> myOrders() {
        User user = currentUser();
        return findCustomer(user)
                .map(c -> orderRepository.findByCustomerIdOrderByCreatedAtDesc(c.getId()))
                .orElse(List.of())
                .stream()
                .map(orderMapper::toDto)
                .toList();
    }

    // ---------------------------------------------------------------

    private User currentUser() {
        String username = securityUtils.getCurrentUsername();
        if (username == null) {
            throw new ResourceNotFoundException("User not found");
        }
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    /**
     * A customer record is reused only when BOTH email and phone match the same record,
     * so a user cannot read someone else's orders by typing only their email or phone.
     */
    private Optional<Customer> findCustomer(User user) {
        String email = user.getEmail() == null ? null : user.getEmail().trim().toLowerCase(Locale.ROOT);
        String phone = user.getPhone() == null ? null : user.getPhone().trim();
        if (email == null || phone == null) {
            return Optional.empty();
        }
        return customerRepository.findByEmail(email)
                .filter(c -> phone.equals(c.getPhone()));
    }

    private Customer findOrCreateCustomer(User user) {
        return findCustomer(user).orElseGet(() -> {
            Customer c = new Customer();
            c.setCustomerCode(generateCustomerCode());
            c.setName(user.getFullName());
            c.setPhone(user.getPhone());
            c.setEmail(user.getEmail() == null ? null : user.getEmail().trim().toLowerCase(Locale.ROOT));
            c.setGender(Gender.OTHER);
            c.setNote("Created from online order");
            return customerRepository.save(c);
        });
    }

    private String generateCustomerCode() {
        String code;
        do {
            code = "CUS-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
        } while (customerRepository.existsByCustomerCode(code));
        return code;
    }

    private String generateOrderNumber() {
        String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String suffix = UUID.randomUUID().toString().substring(0, 4).toUpperCase(Locale.ROOT);
        return "ORD-" + stamp + "-" + suffix;
    }
}