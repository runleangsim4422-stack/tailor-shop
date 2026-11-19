package com.leangsim.tailorshop.dto.supplier;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SupplierUpdateDto {

    @NotBlank
    private String name;

    private String companyName;

    @Pattern(regexp = "^\\+?[0-9\\-\\s()]{7,20}$", message = "Invalid phone number")
    private String phone;

    @Email
    private String email;

    private String address;

    private String note;
}
