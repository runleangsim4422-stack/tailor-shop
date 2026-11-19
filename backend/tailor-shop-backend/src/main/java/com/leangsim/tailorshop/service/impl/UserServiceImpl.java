package com.leangsim.tailorshop.service.impl;

import com.leangsim.tailorshop.dto.common.ApiResponse;
import com.leangsim.tailorshop.dto.common.PageResponse;
import com.leangsim.tailorshop.dto.common.SearchCriteria;
import com.leangsim.tailorshop.dto.user.UserCreateDto;
import com.leangsim.tailorshop.dto.user.UserDto;
import com.leangsim.tailorshop.dto.user.UserUpdateDto;
import com.leangsim.tailorshop.entity.Role;
import com.leangsim.tailorshop.entity.User;
import com.leangsim.tailorshop.enums.Gender;
import com.leangsim.tailorshop.mapper.UserMapper;
import com.leangsim.tailorshop.repository.RoleRepository;
import com.leangsim.tailorshop.repository.UserRepository;
import com.leangsim.tailorshop.service.UserService;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    // ==========================================
    // CREATE USER
    // ==========================================

    @Override
    @Transactional
    public ApiResponse<UserDto> createUser(UserCreateDto dto) {

        String email = dto.getEmail().trim().toLowerCase(Locale.ROOT);
        String phone = dto.getPhone().trim();

        // Check duplicate email
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email already exists");
        }

        // Check duplicate phone
        if (userRepository.existsByPhone(phone)) {
            throw new RuntimeException("Phone number already exists");
        }

        // Find role
        String roleCode = dto.getRoleCode()
                .trim()
                .toUpperCase(Locale.ROOT);

        Role role = roleRepository.findByRoleCode(roleCode)
                .orElseThrow(() ->
                        new RuntimeException("Role not found: " + roleCode)
                );

        // Convert DTO to Entity
        User user = userMapper.toEntity(dto);

        // Generate user code
        user.setUserCode(generateUserCode());

        // Generate unique username
        user.setUsername(generateUsername(email));

        // Normalize data
        user.setEmail(email);
        user.setPhone(phone);

        // Encode password
        user.setPassword(passwordEncoder.encode(dto.getPassword()));

        // Convert gender String to Enum
        try {
            user.setGender(
                    Gender.valueOf(
                            dto.getGender().trim().toUpperCase(Locale.ROOT)
                    )
            );
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid gender");
        }

        // Assign role
        user.addRole(role);

        // New user is active by default
        user.setActive(true);

        // Save user
        User savedUser = userRepository.save(user);

        return ApiResponse.success(
                "User created successfully",
                userMapper.toDto(savedUser)
        );
    }

    // ==========================================
    // GENERATE USER CODE
    // ==========================================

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

    // ==========================================
    // GENERATE USERNAME
    // ==========================================

    private String generateUsername(String email) {

        String baseUsername = email
                .substring(0, email.indexOf("@"))
                .replaceAll("[^a-zA-Z0-9]", "");

        if (baseUsername.isBlank()) {
            baseUsername = "user";
        }

        String username;

        do {
            String suffix = UUID.randomUUID()
                    .toString()
                    .substring(0, 6);

            username = baseUsername + "_" + suffix;

            // User entity username length = 50
            if (username.length() > 50) {
                username = username.substring(0, 50);
            }

        } while (userRepository.existsByUsername(username));

        return username;
    }

    // ==========================================
    // UPDATE USER
    // ==========================================

    @Override
    @Transactional
    public ApiResponse<UserDto> updateUser(Long id, UserUpdateDto dto) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("User not found")
                );

        // Check email duplicate
        if (dto.getEmail() != null &&
                !dto.getEmail().equalsIgnoreCase(user.getEmail()) &&
                userRepository.existsByEmail(dto.getEmail())) {

            throw new RuntimeException("Email already exists");
        }

        // Check phone duplicate
        if (dto.getPhone() != null &&
                !dto.getPhone().equals(user.getPhone()) &&
                userRepository.existsByPhone(dto.getPhone())) {

            throw new RuntimeException("Phone number already exists");
        }

        userMapper.updateEntityFromDto(dto, user);

        User savedUser = userRepository.save(user);

        return ApiResponse.success(
                "User updated successfully",
                userMapper.toDto(savedUser)
        );
    }

    // ==========================================
    // DELETE USER
    // ==========================================

    @Override
    @Transactional
    public ApiResponse<Void> deleteUser(Long id) {

        if (!userRepository.existsById(id)) {
            throw new RuntimeException("User not found");
        }

        userRepository.deleteById(id);

        return ApiResponse.success(
                "User deleted successfully",
                null
        );
    }

    // ==========================================
    // GET USER BY ID
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<UserDto> getUserById(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("User not found")
                );

        return ApiResponse.success(
                "User retrieved successfully",
                userMapper.toDto(user)
        );
    }

    // ==========================================
    // GET ALL USERS
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<PageResponse<UserDto>> getAllUsers(
            SearchCriteria criteria
    ) {

        Pageable pageable = buildPageable(criteria);

        Page<User> page = userRepository.findAll(pageable);

        PageResponse<UserDto> response = new PageResponse<>(
                page.getContent()
                        .stream()
                        .map(userMapper::toDto)
                        .toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );

        return ApiResponse.success(
                "Users retrieved successfully",
                response
        );
    }

    // ==========================================
    // SEARCH USERS
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<PageResponse<UserDto>> searchUsers(
            String keyword,
            SearchCriteria criteria
    ) {

        Pageable pageable = buildPageable(criteria);

        Page<User> page = userRepository.findAll((root, query, cb) -> {

            if (keyword == null || keyword.isBlank()) {
                return cb.conjunction();
            }

            String searchKeyword = keyword.toLowerCase(Locale.ROOT);

            return cb.or(
                    cb.like(
                            cb.lower(root.get("username")),
                            "%" + searchKeyword + "%"
                    ),
                    cb.like(
                            cb.lower(root.get("fullName")),
                            "%" + searchKeyword + "%"
                    ),
                    cb.like(
                            cb.lower(root.get("email")),
                            "%" + searchKeyword + "%"
                    ),
                    cb.like(
                            cb.lower(root.get("phone")),
                            "%" + searchKeyword + "%"
                    )
            );
        }, pageable);

        PageResponse<UserDto> response = new PageResponse<>(
                page.getContent()
                        .stream()
                        .map(userMapper::toDto)
                        .toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );

        return ApiResponse.success(
                "Users retrieved successfully",
                response
        );
    }

    // ==========================================
    // BUILD PAGINATION
    // ==========================================

    private Pageable buildPageable(SearchCriteria criteria) {

        if (criteria == null) {
            return PageRequest.of(0, 20);
        }

        int page = criteria.getPage() != null
                ? criteria.getPage()
                : 0;

        int size = criteria.getSize() != null
                ? criteria.getSize()
                : 20;

        Sort sort = Sort.unsorted();

        if (criteria.getSort() != null &&
                !criteria.getSort().isBlank()) {

            sort = Sort.by(criteria.getSort());
        }

        return PageRequest.of(page, size, sort);
    }
}