package com.leangsim.tailorshop.dto.payment;

import com.leangsim.tailorshop.enums.PaymentMethod;
import com.leangsim.tailorshop.enums.PaymentType;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentDto {

    private Long id;
    private String paymentNumber;
    private PaymentType referenceType;
    private Long referenceId;
    private PaymentMethod paymentMethod;
    private BigDecimal amount;
    private String note;
    private String createdBy;
    private Instant createdAt;
}
