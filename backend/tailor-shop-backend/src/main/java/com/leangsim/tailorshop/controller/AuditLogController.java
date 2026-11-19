package com.leangsim.tailorshop.controller;

import com.leangsim.tailorshop.service.AuditLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/audit-logs")
@RequiredArgsConstructor
@Tag(name = "Audit Log", description = "Audit log API")
public class AuditLogController {

    private final AuditLogService auditLogService;

    @PostMapping
    public ResponseEntity<Void> log(@RequestParam String username,
                                         @RequestParam String action,
                                         @RequestParam String entityName,
                                         @RequestParam Long entityId) {
        auditLogService.logAction(username, action, entityName, entityId, null, null, "0:0:0:0:0:0:0:1");
        return ResponseEntity.ok().build();
    }
}