package com.leangsim.tailorshop.dto.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserUpdateDto {

    @NotBlank
    private String fullName;

    private String gender;

    @Pattern(
            regexp = "^\\+?[0-9\\-\\s()]{7,20}$",
            message = "Invalid phone number"
    )
    private String phone;

    @Email
    private String email;

    private String address;

    private boolean active;
}