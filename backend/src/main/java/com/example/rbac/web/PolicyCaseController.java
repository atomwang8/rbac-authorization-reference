package com.example.rbac.web;

import com.example.rbac.domain.Permission;
import com.example.rbac.domain.PolicyCase;
import com.example.rbac.security.AppPrincipal;
import com.example.rbac.security.Decision;
import com.example.rbac.security.PolicyAuthorizationService;
import com.example.rbac.service.AuditLog;
import com.example.rbac.service.PolicyCaseStore;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Every endpoint is authorized server-side. The Vue frontend hides what
 * a user cannot do, but that is presentation — these checks are the
 * control, and they hold even if someone calls the API directly.
 */
@RestController
@RequestMapping("/api/cases")
public class PolicyCaseController {

    public record CaseView(String id, String ownerAgentId, String branch,
                           BigDecimal amount, String status, String submittedBy,
                           Map<String, Boolean> allowedActions) {
    }

    public record CreateCaseRequest(String branch, BigDecimal amount) {
    }

    private final PolicyCaseStore store;
    private final PolicyAuthorizationService authz;
    private final AuditLog auditLog;

    public PolicyCaseController(PolicyCaseStore store,
                                PolicyAuthorizationService authz,
                                AuditLog auditLog) {
        this.store = store;
        this.authz = authz;
        this.auditLog = auditLog;
    }

    /** Only cases the caller may view. Filtering happens here, not in JS. */
    @GetMapping
    public List<CaseView> list(@AuthenticationPrincipal AppPrincipal principal) {
        return store.all().stream()
                .filter(c -> authz.decide(principal, Permission.POLICY_VIEW, c).allowed())
                .map(c -> view(principal, c))
                .toList();
    }

    @GetMapping("/{id}")
    @PreAuthorize("@authz.can(authentication, 'POLICY_VIEW', #id)")
    public CaseView get(@AuthenticationPrincipal AppPrincipal principal,
                        @PathVariable String id) {
        return view(principal, require(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('PERM_POLICY_CREATE')")
    public CaseView create(@AuthenticationPrincipal AppPrincipal principal,
                           @RequestBody CreateCaseRequest request) {
        if (request.branch() == null || request.branch().isBlank()
                || request.amount() == null
                || request.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "branch and a positive amount are required");
        }
        PolicyCase created = store.create(principal.userId(),
                request.branch(), request.amount());
        return view(principal, created);
    }

    @PostMapping("/{id}/submit")
    @PreAuthorize("@authz.can(authentication, 'POLICY_SUBMIT', #id)")
    public CaseView submit(@AuthenticationPrincipal AppPrincipal principal,
                           @PathVariable String id) {
        PolicyCase policyCase = require(id);
        policyCase.submit(principal.userId());
        return view(principal, policyCase);
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("@authz.can(authentication, 'POLICY_APPROVE', #id)")
    public CaseView approve(@AuthenticationPrincipal AppPrincipal principal,
                            @PathVariable String id) {
        PolicyCase policyCase = require(id);
        policyCase.approve();
        return view(principal, policyCase);
    }

    @PostMapping("/{id}/reject")
    @PreAuthorize("@authz.can(authentication, 'POLICY_REJECT', #id)")
    public CaseView reject(@AuthenticationPrincipal AppPrincipal principal,
                           @PathVariable String id) {
        PolicyCase policyCase = require(id);
        policyCase.reject();
        return view(principal, policyCase);
    }

    /** Explainable decision for one permission on one case. */
    @GetMapping("/{id}/decision")
    public Decision decision(@AuthenticationPrincipal AppPrincipal principal,
                             @PathVariable String id,
                             @RequestParam Permission permission) {
        PolicyCase policyCase = store.find(id).orElse(null);
        Decision decision = authz.decide(principal, permission, policyCase);
        auditLog.record(principal.userId(), permission.name(), id,
                decision.allowed(), decision.reasons());
        return decision;
    }

    private PolicyCase require(String id) {
        return store.find(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "case not found: " + id));
    }

    private CaseView view(AppPrincipal principal, PolicyCase policyCase) {
        Map<String, Boolean> actions = new java.util.LinkedHashMap<>();
        for (Permission permission : List.of(Permission.POLICY_VIEW,
                Permission.POLICY_SUBMIT, Permission.POLICY_APPROVE,
                Permission.POLICY_REJECT)) {
            actions.put(permission.name(),
                    authz.decide(principal, permission, policyCase).allowed());
        }
        return new CaseView(policyCase.id(), policyCase.ownerAgentId(),
                policyCase.branch(), policyCase.amount(),
                policyCase.status().name(), policyCase.submittedBy(), actions);
    }
}
