package com.leangsim.tailorshop.dto.tailoring;

import com.leangsim.tailorshop.enums.OrderPriority;
import com.leangsim.tailorshop.enums.OrderStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TailoringOrderDto {

    private Long id;
    private String orderNumber;
    private Long customerId;
    private String customerName;
    private Long tailorId;
    private String tailorName;
    private Long measurementId;
    private String garmentType;
    private Long fabricId;
    private String color;
    private String style;
    private String description;
    private int quantity;
    private BigDecimal unitPrice;
    private BigDecimal totalPrice;
    private BigDecimal deposit;
    private BigDecimal remainingAmount;
    private Instant deadline;
    private OrderPriority priority;
    private OrderStatus status;
    private String note;
    private Instant createdAt;
    private Instant updatedAt;
}
