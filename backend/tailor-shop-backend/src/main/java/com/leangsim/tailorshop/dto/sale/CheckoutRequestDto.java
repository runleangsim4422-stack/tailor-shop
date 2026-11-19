package com.leangsim.tailorshop.dto.sale;

import com.leangsim.tailorshop.enums.PaymentMethod;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CheckoutRequestDto {

    @NotEmpty(message = "Cart is empty")
    @Valid
    private List<CheckoutItemDto> items;

    @NotNull(message = "Payment method is required")
    private PaymentMethod paymentMethod;
}