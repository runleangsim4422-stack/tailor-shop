package com.leangsim.tailorshop.controller;

import com.leangsim.tailorshop.service.RoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/roles")
@RequiredArgsConstructor
@Tag(name = "Role", description = "Role management API")
public class RoleController {

    private final RoleService roleService;

    @PostMapping("/init")
    @Operation(summary = "Initialize default roles and permissions")
    public ResponseEntity<Void> initRoles() {
        roleService.initDefaultRoles();
        return ResponseEntity.ok().build();
    }
}