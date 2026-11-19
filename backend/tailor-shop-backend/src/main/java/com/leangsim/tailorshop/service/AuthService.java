package com.leangsim.tailorshop.service;

import com.leangsim.tailorshop.dto.auth.AuthResponse;
import com.leangsim.tailorshop.dto.auth.LoginRequest;
import com.leangsim.tailorshop.dto.auth.RegisterRequest;

public interface AuthService {

    AuthResponse login(LoginRequest request);

    AuthResponse register(RegisterRequest request);

    AuthResponse refreshToken(String refreshToken);

    void logout(String token);
}