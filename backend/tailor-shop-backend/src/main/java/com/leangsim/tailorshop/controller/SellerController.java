package com.leangsim.tailorshop.controller;

import com.leangsim.tailorshop.dto.auth.CreateSellerRequest;
import com.leangsim.tailorshop.entity.Role;
import com.leangsim.tailorshop.entity.User;
import com.leangsim.tailorshop.enums.Gender;
import com.leangsim.tailorshop.repository.RoleRepository;
import com.leangsim.tailorshop.repository.UserRepository;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.transaction.annotation.Transactional;

import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/sellers")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class SellerController {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @PostMapping
    @Transactional
    public ResponseEntity<?> createSeller(
            @Valid @RequestBody CreateSellerRequest request
    ) {

        String email = request.getEmail().trim().toLowerCase();

        String phone = request.getPhone().trim();

        if (userRepository.existsByEmail(email)) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Email already exists"));
        }

        if (userRepository.existsByPhone(phone)) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Phone already exists"));
        }

        Role sellerRole = roleRepository.findByRoleCode("SELLER")
                .orElseThrow(() ->
                        new RuntimeException("SELLER role not found")
                );

        User seller = new User();

        seller.setUserCode(
                "SEL-" + UUID.randomUUID()
                        .toString().substring(0, 8).toUpperCase()
        );

        seller.setUsername(
                "seller_" + UUID.randomUUID()
                        .toString().replace("-", "").substring(0, 12)
        );

        seller.setFullName(request.getFullName());

        seller.setEmail(email);

        seller.setPhone(phone);

        seller.setPassword(
                passwordEncoder.encode(request.getPassword())
        );

        seller.setGender(Gender.OTHER);

        seller.setActive(true);

        seller.addRole(sellerRole);

        User savedSeller = userRepository.save(seller);

        return ResponseEntity.ok(
                Map.of(
                        "message", "Seller created successfully",
                        "id", savedSeller.getId(),
                        "username", savedSeller.getUsername(),
                        "fullName", savedSeller.getFullName(),
                        "email", savedSeller.getEmail(),
                        "phone", savedSeller.getPhone(),
                        "role", "SELLER"
                )
        );
    }
}