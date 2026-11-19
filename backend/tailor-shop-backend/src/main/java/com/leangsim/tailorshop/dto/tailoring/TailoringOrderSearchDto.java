package com.leangsim.tailorshop.dto.tailoring;

import com.leangsim.tailorshop.enums.OrderPriority;
import com.leangsim.tailorshop.enums.OrderStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TailoringOrderSearchDto {

    private String orderNumber;
    private Long customerId;
    private Long tailorId;
    private OrderStatus status;
    private OrderPriority priority;
    private Instant dateFrom;
    private Instant dateTo;
    private List<OrderStatus> statuses;
}
