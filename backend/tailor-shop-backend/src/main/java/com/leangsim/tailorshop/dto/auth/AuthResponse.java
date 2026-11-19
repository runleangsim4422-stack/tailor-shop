package com.leangsim.tailorshop.dto.auth;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthResponse {

    private String accessToken;

    private String refreshToken;

    private String username;

    private String fullName;

    private String role;

    private Long userId;

    private String email;

    private String phone;
}