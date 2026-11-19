package com.leangsim.tailorshop.service.impl;

import com.leangsim.tailorshop.dto.common.ApiResponse;
import com.leangsim.tailorshop.entity.Permission;
import com.leangsim.tailorshop.entity.Role;
import com.leangsim.tailorshop.repository.PermissionRepository;
import com.leangsim.tailorshop.repository.RoleRepository;
import com.leangsim.tailorshop.service.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;

    @Override
    @Transactional
    public ApiResponse<Void> initDefaultRoles() {
        Map<String, Set<String>> rolePermissions = new LinkedHashMap<>();
        rolePermissions.put("ADMIN", Set.of(
                "USER_READ", "USER_CREATE", "USER_UPDATE", "USER_DELETE",
                "CUSTOMER_READ", "CUSTOMER_CREATE", "CUSTOMER_UPDATE", "CUSTOMER_DELETE",
                "PRODUCT_READ", "PRODUCT_CREATE", "PRODUCT_UPDATE", "PRODUCT_DELETE",
                "INVENTORY_READ", "INVENTORY_CREATE", "INVENTORY_UPDATE",
                "TAILORING_READ", "TAILORING_CREATE", "TAILORING_UPDATE", "TAILORING_ASSIGN", "TAILORING_STATUS_UPDATE",
                "SALE_READ", "SALE_CREATE", "SALE_UPDATE", "SALE_CANCEL",
                "PAYMENT_READ", "PAYMENT_CREATE", "PAYMENT_REFUND",
                "PURCHASE_READ", "PURCHASE_CREATE", "PURCHASE_UPDATE",
                "EXPENSE_READ", "EXPENSE_CREATE", "EXPENSE_UPDATE",
                "REPORT_READ", "AUDIT_READ"
        ));
        rolePermissions.put("MANAGER", Set.of(
                "CUSTOMER_READ", "CUSTOMER_CREATE", "CUSTOMER_UPDATE",
                "PRODUCT_READ", "PRODUCT_CREATE", "PRODUCT_UPDATE",
                "INVENTORY_READ", "INVENTORY_CREATE", "INVENTORY_UPDATE",
                "TAILORING_READ", "TAILORING_CREATE", "TAILORING_UPDATE", "TAILORING_ASSIGN", "TAILORING_STATUS_UPDATE",
                "SALE_READ", "SALE_CREATE", "SALE_UPDATE", "SALE_CANCEL",
                "PURCHASE_READ", "PURCHASE_CREATE", "PURCHASE_UPDATE",
                "EXPENSE_READ", "EXPENSE_CREATE", "EXPENSE_UPDATE",
                "REPORT_READ"
        ));
        rolePermissions.put("SELLER", Set.of(
                "CUSTOMER_READ", "CUSTOMER_CREATE", "CUSTOMER_UPDATE",
                "PRODUCT_READ",
                "SALE_READ", "SALE_CREATE",
                "PAYMENT_READ", "PAYMENT_CREATE"
        ));
        rolePermissions.put("TAILOR", Set.of(
                "CUSTOMER_READ",
                "MEASUREMENT_READ", "MEASUREMENT_CREATE",
                "TAILORING_READ", "TAILORING_STATUS_UPDATE"
        ));
        rolePermissions.put("CASHIER", Set.of(
                "CUSTOMER_READ",
                "SALE_READ", "SALE_CREATE",
                "PAYMENT_READ", "PAYMENT_CREATE"
        ));
        rolePermissions.put("USER", Set.of(
                "CUSTOMER_READ"
        ));

        rolePermissions.forEach((roleCode, permissions) -> {
            Role role = roleRepository.findByRoleCode(roleCode).orElseGet(() -> {
                Role newRole = new Role();
                newRole.setRoleCode(roleCode);
                newRole.setName(roleCode);
                newRole.setDescription("Default system role: " + roleCode);
                return roleRepository.save(newRole);
            });

            permissions.forEach(code -> {
                Permission permission = permissionRepository.findByCode(code).orElseGet(() -> {
                    Permission newPermission = new Permission();
                    newPermission.setCode(code);
                    newPermission.setDescription("Permission: " + code);
                    newPermission.setModule(code.split("_")[0]);
                    return permissionRepository.save(newPermission);
                });
                role.addPermission(permission);
            });
            roleRepository.save(role);
        });

        return ApiResponse.success("Default roles initialized successfully", null);
    }
}