package com.leangsim.tailorshop.dto.supplier;

import com.leangsim.tailorshop.enums.SupplierStatus;
import lombok.*;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SupplierDto {

    private Long id;
    private String supplierCode;
    private String name;
    private String companyName;
    private String phone;
    private String email;
    private String address;
    private String note;
    private SupplierStatus status;
    private Instant createdAt;
    private Instant updatedAt;
}
