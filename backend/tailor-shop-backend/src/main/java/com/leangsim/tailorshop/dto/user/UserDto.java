package com.leangsim.tailorshop.dto.user;

import com.leangsim.tailorshop.enums.Gender;
import lombok.*;

import java.time.Instant;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDto {

    private Long id;

    private String userCode;

    private String username;

    private String fullName;

    private Gender gender;

    private String phone;

    private String email;

    private String address;

    private boolean active;

    private List<String> roles;

    private Instant createdAt;

    private Instant updatedAt;
}