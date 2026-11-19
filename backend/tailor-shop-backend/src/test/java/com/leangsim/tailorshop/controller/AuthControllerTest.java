package com.leangsim.tailorshop.controller;

import com.leangsim.tailorshop.dto.auth.LoginRequest;
import com.leangsim.tailorshop.service.AuthService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthService authService;

    @InjectMocks
    private AuthController authController;

    @Test
    void shouldThrowWhenLoginFails() {

        when(authService.login(any(LoginRequest.class)))
                .thenThrow(new RuntimeException("Invalid credentials"));

        LoginRequest request = new LoginRequest();
        request.setIdentifier("test");
        request.setPassword("wrong");

        assertThrows(
                RuntimeException.class,
                () -> authController.login(request)
        );
    }
}
