package com.leangsim.tailorshop.dto.payment;

import com.leangsim.tailorshop.enums.PaymentMethod;
import com.leangsim.tailorshop.enums.PaymentType;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentCreateDto {

    @NotNull
    private PaymentType referenceType;

    @NotNull
    private Long referenceId;

    @NotNull
    private PaymentMethod paymentMethod;

    @NotNull
    @Positive
    private BigDecimal amount;

    private String note;
}
