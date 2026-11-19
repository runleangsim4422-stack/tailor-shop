package com.leangsim.tailorshop.dto.customer;

import com.leangsim.tailorshop.enums.Gender;
import lombok.*;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerDto {

    private Long id;
    private String customerCode;
    private String name;
    private String phone;
    private String email;
    private String address;
    private Gender gender;
    private String note;
    private Instant createdAt;
    private Instant updatedAt;
}