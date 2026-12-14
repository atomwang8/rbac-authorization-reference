package com.example.rbac.web;

import com.example.rbac.domain.Role;
import com.example.rbac.service.AuditLog;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/** Role catalog, decision audit log, and a claims stub for role contrast. */
@RestController
@RequestMapping("/api")
public class AdminAuditClaimsController {

    private final AuditLog auditLog;

    public AdminAuditClaimsController(AuditLog auditLog) {
        this.auditLog = auditLog;
    }

    @GetMapping("/admin/roles")
    @PreAuthorize("hasAuthority('PERM_ADMIN_MANAGE')")
    public Map<String, List<String>> roles() {
        return Arrays.stream(Role.values()).collect(java.util.stream.Collectors.toMap(
                Enum::name,
                role -> role.permissions().stream().map(Enum::name).sorted().toList()));
    }

    @GetMapping("/audit")
    @PreAuthorize("hasAuthority('PERM_AUDIT_VIEW')")
    public List<AuditLog.Entry> audit() {
        return auditLog.entries();
    }

    @GetMapping("/claims")
    @PreAuthorize("hasAuthority('PERM_CLAIM_VIEW')")
    public List<Map<String, String>> claims() {
        return List.of(
                Map.of("id", "CLM-501", "type", "medical", "status", "UNDER_REVIEW"),
                Map.of("id", "CLM-502", "type", "accident", "status", "PENDING_DOCS"));
    }
}
