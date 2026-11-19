package com.leangsim.tailorshop.dto.supplier;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SupplierCreateDto {

    @NotBlank
    private String supplierCode;

    @NotBlank
    private String name;

    private String companyName;

    @NotBlank
    @Pattern(regexp = "^\\+?[0-9\\-\\s()]{7,20}$", message = "Invalid phone number")
    private String phone;

    @Email
    private String email;

    private String address;

    private String note;
}
