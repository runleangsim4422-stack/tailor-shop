package com.leangsim.tailorshop.dto.inventory;

import com.leangsim.tailorshop.enums.InventoryTransactionType;
import lombok.*;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InventoryTransactionDto {

    private Long id;
    private Long productId;
    private String productName;
    private InventoryTransactionType type;
    private int quantity;
    private int previousQuantity;
    private int newQuantity;
    private String referenceType;
    private Long referenceId;
    private String note;
    private String createdBy;
    private Instant createdAt;
}
