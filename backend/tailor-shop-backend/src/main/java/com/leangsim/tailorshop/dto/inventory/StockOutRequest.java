package com.leangsim.tailorshop.dto.inventory;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StockOutRequest {

    @NotNull
    private Long productId;

    @NotNull
    @Positive
    private int quantity;

    private String referenceType;

    private Long referenceId;

    private String note;
}
