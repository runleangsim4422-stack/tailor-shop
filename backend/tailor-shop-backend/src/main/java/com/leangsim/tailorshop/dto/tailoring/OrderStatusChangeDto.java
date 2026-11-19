package com.leangsim.tailorshop.dto.tailoring;

import com.leangsim.tailorshop.enums.OrderStatus;
import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderStatusChangeDto {

    @NotNull
    private OrderStatus newStatus;

    private String note;
}
