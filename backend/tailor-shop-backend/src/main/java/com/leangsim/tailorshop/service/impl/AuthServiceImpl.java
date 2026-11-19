package com.leangsim.tailorshop.service.impl;

import com.leangsim.tailorshop.dto.auth.AuthResponse;
import com.leangsim.tailorshop.dto.auth.LoginRequest;
import com.leangsim.tailorshop.dto.auth.RegisterRequest;

import com.leangsim.tailorshop.entity.Role;
import com.leangsim.tailorshop.entity.User;

import com.leangsim.tailorshop.enums.Gender;

import com.leangsim.tailorshop.repository.RoleRepository;
import com.leangsim.tailorshop.repository.UserRepository;

import com.leangsim.tailorshop.security.JwtService;
import com.leangsim.tailorshop.security.TokenBlacklistService;

import com.leangsim.tailorshop.service.AuthService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import org.springframework.security.core.userdetails.UsernameNotFoundException;

import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.Locale;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;

    private final RoleRepository roleRepository;

    private final JwtService jwtService;

    private final PasswordEncoder passwordEncoder;

    private final AuthenticationManager authenticationManager;

    private final TokenBlacklistService tokenBlacklistService;


    // =========================================================
    // REGISTER
    // =========================================================

    /**
     * Register new public user.
     *
     * Public registration always receives USER role.
     * SELLER and ADMIN accounts must be created by ADMIN.
     */
    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {

        String email = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        String phone = request.getPhone().trim();

        log.info("Registering new user: {}", email);

        // Check password confirmation
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new RuntimeException("Password confirmation does not match");
        }

        // Check email
        if (userRepository.findByEmailIgnoreCase(email).isPresent()) {
            throw new RuntimeException("Email already exists");
        }

        // Check phone
        if (userRepository.existsByPhone(phone)) {
            throw new RuntimeException("Phone number already exists");
        }

        // Generate username from email
        String username = email;

        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("Username already exists");
        }

        // Generate unique user code
        String userCode = generateUserCode();

        // Get default USER role
        Role defaultRole = getOrCreateUserRole();

        // Create new user
        User user = new User();

        user.setUserCode(userCode);

        user.setUsername(username);

        user.setPassword(
                passwordEncoder.encode(request.getPassword())
        );

        user.setFullName(request.getFullName().trim());

        user.setGender(Gender.OTHER);

        user.setPhone(phone);

        user.setEmail(email);

        // Address is optional
        user.setAddress(null);

        // New user is active
        user.setActive(true);

        // Assign USER role only
        user.addRole(defaultRole);

        // Save user
        User savedUser = userRepository.save(user);

        log.info("User registered successfully: {}", savedUser.getUsername());

        // Generate JWT tokens
        String accessToken =
                jwtService.generateAccessToken(savedUser);

        String refreshToken =
                jwtService.generateRefreshToken(savedUser);

        return buildAuthResponse(
                savedUser,
                accessToken,
                refreshToken
        );
    }


    // =========================================================
    // GENERATE USER CODE
    // =========================================================

    private String generateUserCode() {

        String userCode;

        do {
            userCode = "USR-" +
                    UUID.randomUUID()
                            .toString()
                            .substring(0, 8)
                            .toUpperCase(Locale.ROOT);

        } while (userRepository.existsByUserCode(userCode));

        return userCode;
    }


    // =========================================================
    // GET OR CREATE USER ROLE
    // =========================================================

    private Role getOrCreateUserRole() {

        return roleRepository.findByRoleCode("USER")
                .orElseGet(() -> {

                    Role role = new Role();

                    role.setRoleCode("USER");

                    role.setName("USER");

                    role.setDescription(
                            "Customer account"
                    );

                    return roleRepository.save(role);
                });
    }


    // =========================================================
    // LOGIN
    // =========================================================

    /**
     * Login using email or phone number.
     */
    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {

        String identifier = request.getIdentifier().trim();

        log.info("Login attempt: {}", identifier);

        // Find user by email or phone
        User user = userRepository
                .findByEmailIgnoreCase(identifier.toLowerCase(Locale.ROOT))
                .or(() -> userRepository.findByPhone(identifier))
                .orElseThrow(() ->
                        new BadCredentialsException(
                                "Invalid email/phone or password"
                        )
                );

        // Check account status
        if (!user.isActive()) {

            throw new BadCredentialsException(
                    "User account is disabled"
            );
        }

        try {

            // Authenticate using username
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            user.getUsername(),
                            request.getPassword()
                    )
            );

            // Generate access token
            String accessToken =
                    jwtService.generateAccessToken(user);

            // Generate refresh token
            String refreshToken =
                    jwtService.generateRefreshToken(user);

            log.info(
                    "User logged in successfully: {}",
                    user.getUsername()
            );

            return buildAuthResponse(
                    user,
                    accessToken,
                    refreshToken
            );

        } catch (BadCredentialsException e) {

            log.warn(
                    "Invalid credentials for user: {}",
                    identifier
            );

            throw new BadCredentialsException(
                    "Invalid email/phone or password"
            );
        }
    }


    // =========================================================
    // REFRESH ACCESS TOKEN
    // =========================================================

    /**
     * Refresh Token Rotation:
     *
     * 1. Validate old refresh token.
     * 2. Check blacklist.
     * 3. Find user.
     * 4. Generate new tokens.
     * 5. Blacklist old refresh token.
     */
    @Override
    @Transactional
    public AuthResponse refreshToken(String refreshToken) {

        if (refreshToken == null || refreshToken.isBlank()) {

            throw new RuntimeException(
                    "Refresh token is required"
            );
        }

        // Check blacklist
        if (tokenBlacklistService.isBlacklisted(refreshToken)) {

            throw new RuntimeException(
                    "Refresh token has been revoked"
            );
        }

        // Validate refresh token
        if (!jwtService.isRefreshTokenValid(refreshToken)) {

            throw new RuntimeException(
                    "Invalid refresh token"
            );
        }

        // Extract username
        String username =
                jwtService.extractUsername(refreshToken);

        // Find user
        User user = userRepository
                .findByUsername(username)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "User not found"
                        )
                );

        // Check account status
        if (!user.isActive()) {

            throw new RuntimeException(
                    "User account is disabled"
            );
        }

        // Generate new access token
        String newAccessToken =
                jwtService.generateAccessToken(user);

        // Generate new refresh token
        String newRefreshToken =
                jwtService.generateRefreshToken(user);

        // Get old refresh token expiration
        Date expiration =
                jwtService.extractExpiration(refreshToken);

        // Blacklist old refresh token
        tokenBlacklistService.blacklist(
                refreshToken,
                expiration.toInstant()
        );

        return buildAuthResponse(
                user,
                newAccessToken,
                newRefreshToken
        );
    }


    // =========================================================
    // LOGOUT
    // =========================================================

    @Override
    public void logout(String token) {

        if (token == null || token.isBlank()) {
            return;
        }

        try {

            Date expiration =
                    jwtService.extractExpiration(token);

            tokenBlacklistService.blacklist(
                    token,
                    expiration.toInstant()
            );

            log.info("User logged out successfully");

        } catch (Exception ex) {

            log.warn(
                    "Unable to blacklist token: {}",
                    ex.getMessage()
            );
        }
    }


    // =========================================================
    // BUILD AUTH RESPONSE
    // =========================================================

    private AuthResponse buildAuthResponse(
            User user,
            String accessToken,
            String refreshToken
    ) {

        String role = user.getRoles()
                .stream()
                .map(Role::getRoleCode)
                .findFirst()
                .orElse("NO_ROLE");

        return AuthResponse.builder()

                .accessToken(accessToken)

                .refreshToken(refreshToken)

                .username(user.getUsername())

                .fullName(user.getFullName())

                .role(role)

                .userId(user.getId())

                .build();
    }
}