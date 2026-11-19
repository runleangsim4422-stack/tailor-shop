package com.leangsim.tailorshop.config;

import com.leangsim.tailorshop.entity.Role;
import com.leangsim.tailorshop.entity.User;
import com.leangsim.tailorshop.enums.Gender;
import com.leangsim.tailorshop.repository.RoleRepository;
import com.leangsim.tailorshop.repository.UserRepository;
import com.leangsim.tailorshop.service.RoleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
@Slf4j
public class BootstrapService {

    private final RoleService roleService;
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email:admin@tailor.local}")
    private String adminEmail;

    @Value("${app.admin.password:Admin@12345}")
    private String adminPassword;

    @Value("${app.admin.phone:0123456789}")
    private String adminPhone;

    @Value("${app.admin.full-name:System Admin}")
    private String adminFullName;

    @Transactional
    public void seed() {
        roleService.initDefaultRoles();

        Role adminRole = roleRepository.findByRoleCode("ADMIN")
                .orElseThrow(() -> new IllegalStateException("ADMIN role was not created"));

        String email = adminEmail.trim().toLowerCase(Locale.ROOT);
        String phone = adminPhone.trim();

        User existing = userRepository.findByEmailIgnoreCase(email)
                .or(() -> userRepository.findByPhone(phone))
                .orElse(null);

        if (existing != null) {
            boolean alreadyAdmin = existing.getRoles().stream()
                    .anyMatch(role -> "ADMIN".equals(role.getRoleCode()));
            if (!alreadyAdmin) {
                existing.addRole(adminRole);
                userRepository.save(existing);
                log.info("Attached ADMIN role to existing user {}", existing.getEmail());
            }
            return;
        }

        if (adminPassword == null || adminPassword.length() < 8) {
            throw new IllegalStateException("APP_ADMIN_PASSWORD must be at least 8 characters");
        }

        User admin = new User();
        admin.setUserCode("ADM-0001");
        admin.setUsername(email);
        admin.setPassword(passwordEncoder.encode(adminPassword));
        admin.setFullName(adminFullName.trim());
        admin.setGender(Gender.OTHER);
        admin.setPhone(phone);
        admin.setEmail(email);
        admin.setActive(true);
        admin.addRole(adminRole);
        userRepository.save(admin);

        log.info("Created default admin. Login with email {} or phone {}", email, phone);
    }
}