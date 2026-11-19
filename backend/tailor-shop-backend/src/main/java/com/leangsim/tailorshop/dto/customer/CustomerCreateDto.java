package com.leangsim.tailorshop.dto.customer;

import com.leangsim.tailorshop.enums.Gender;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerCreateDto {

    @NotBlank
    private String customerCode;

    @NotBlank
    private String name;

    @NotBlank
    @Pattern(regexp = "^\\+?[0-9\\-\\s()]{7,20}$", message = "Invalid phone number")
    private String phone;

    @Email
    private String email;

    private String address;

    @NotNull
    private Gender gender;

    private String note;
}