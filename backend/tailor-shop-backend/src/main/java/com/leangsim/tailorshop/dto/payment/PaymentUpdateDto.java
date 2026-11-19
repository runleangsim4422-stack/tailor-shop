package com.leangsim.tailorshop.dto.payment;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentUpdateDto {

    @NotNull
    @Positive
    private BigDecimal amount;

    private String note;
}
