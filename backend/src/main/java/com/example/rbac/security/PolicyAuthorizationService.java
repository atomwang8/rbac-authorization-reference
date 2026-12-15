package com.example.rbac.security;

import com.example.rbac.domain.CaseStatus;
import com.example.rbac.domain.Permission;
import com.example.rbac.domain.PolicyCase;
import com.example.rbac.domain.Role;
import com.example.rbac.service.AuditLog;
import com.example.rbac.service.PolicyCaseStore;
import org.apache.commons.lang3.StringUtils;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * The policy decision point. RBAC answers "does this role hold this
 * permission"; the contextual rules answer "on this case, in this state,
 * by this person". Real systems need both, and keeping them in one
 * explainable place beats scattering if-statements across controllers
 *
 * Referenced from @PreAuthorize as {@code @authz}
 *
 * @author AtomWang
 * @date 2026/12/15
 */
@Service("authz")
public class PolicyAuthorizationService {

    /** Approvals above this amount need POLICY_APPROVE_HIGH_VALUE */
    static final BigDecimal HIGH_VALUE_THRESHOLD = new BigDecimal("1000000");

    private final PolicyCaseStore store;
    private final AuditLog auditLog;

    public PolicyAuthorizationService(PolicyCaseStore store, AuditLog auditLog) {
        this.store = store;
        this.auditLog = auditLog;
    }


    /** Entry point for @PreAuthorize. Records every decision */
    public boolean can(Authentication authentication, String permissionName, String caseId) {
        AppPrincipal principal = this.principalOf(authentication);
        Permission permission = Permission.valueOf(permissionName);
        PolicyCase policyCase = StringUtils.isBlank(caseId) ? null : store.find(caseId).orElse(null);
        Decision decision = this.evaluate(principal, permission, policyCase, caseId);
        String actor = (principal == null || StringUtils.isBlank(principal.userId()))
                ? "anonymous"
                : principal.userId();
        auditLog.record(actor, permission.name(), caseId, decision.allowed(), decision.reasons());
        return decision.allowed();
    }


    /** Explainable decision for the demo endpoint and unit tests */
    public Decision decide(AppPrincipal principal, Permission permission, PolicyCase policyCase) {
        return this.decide(principal, permission, policyCase,
                policyCase == null ? null : policyCase.id());
    }


    /** Explainable decision preserving an explicit caseId when policyCase is absent */
    public Decision decide(AppPrincipal principal, Permission permission,
                           PolicyCase policyCase, String caseId) {
        return this.evaluate(principal, permission, policyCase, caseId);
    }


    private Decision evaluate(AppPrincipal principal, Permission permission,
                              PolicyCase policyCase, String caseId) {
        List<String> reasons = new ArrayList<>();

        if (principal == null || StringUtils.isBlank(principal.userId())) {
            return Decision.deny(List.of("not authenticated"));
        }
        if (!principal.hasPermission(permission)) {
            reasons.add("missing permission " + permission
                    + " (roles: " + principal.roles() + ")");
            return Decision.deny(reasons);
        }
        if (StringUtils.isNotBlank(caseId) && policyCase == null) {
            return Decision.deny(List.of("case not found: " + caseId));
        }
        if (policyCase == null) {
            return Decision.allow();
        }

        switch (permission) {
            case POLICY_VIEW -> this.checkViewScope(principal, policyCase, reasons);
            case POLICY_SUBMIT -> {
                if (!StringUtils.equals(principal.userId(), policyCase.ownerAgentId())) {
                    reasons.add("only the owning agent may submit this case");
                }
                if (policyCase.status() != CaseStatus.DRAFT) {
                    reasons.add("only DRAFT cases can be submitted (status: "
                            + policyCase.status() + ")");
                }
            }
            case POLICY_APPROVE, POLICY_REJECT -> {
                if (policyCase.status() != CaseStatus.SUBMITTED) {
                    reasons.add("only SUBMITTED cases can be decided (status: "
                            + policyCase.status() + ")");
                }
                // Separation of duties (maker-checker): whoever submitted
                // a case never decides it, even if they also hold an
                // approver role
                if (StringUtils.equals(principal.userId(), policyCase.submittedBy())) {
                    reasons.add("separation of duties: submitter cannot decide own case");
                }
                if (permission == Permission.POLICY_APPROVE
                        && policyCase.amount().compareTo(HIGH_VALUE_THRESHOLD) > 0
                        && !principal.hasPermission(Permission.POLICY_APPROVE_HIGH_VALUE)) {
                    reasons.add("amount above " + HIGH_VALUE_THRESHOLD
                            + " requires POLICY_APPROVE_HIGH_VALUE");
                }
                this.checkBranchScope(principal, policyCase, reasons);
            }
            default -> {
                // Permission check above is sufficient for the rest
            }
        }
        return reasons.isEmpty() ? Decision.allow() : Decision.deny(reasons);
    }


    private void checkViewScope(AppPrincipal principal, PolicyCase policyCase,
                                List<String> reasons) {
        if (principal.hasRole(Role.COMPLIANCE_AUDITOR)
                || principal.hasRole(Role.SENIOR_UNDERWRITER)) {
            return; // global read scope
        }
        if (principal.hasRole(Role.AGENT)
                && StringUtils.equals(principal.userId(), policyCase.ownerAgentId())) {
            return; // own cases
        }
        if (principal.hasRole(Role.UNDERWRITER)) {
            this.checkBranchScope(principal, policyCase, reasons);
            return;
        }
        reasons.add("case is outside your scope");
    }


    private void checkBranchScope(AppPrincipal principal, PolicyCase policyCase,
                                  List<String> reasons) {
        if (principal.hasRole(Role.SENIOR_UNDERWRITER)
                || principal.hasRole(Role.COMPLIANCE_AUDITOR)) {
            return;
        }
        if (StringUtils.isBlank(principal.branch())
                || !StringUtils.equals(principal.branch(), policyCase.branch())) {
            reasons.add("case branch " + policyCase.branch()
                    + " is outside your branch " + principal.branch());
        }
    }


    private AppPrincipal principalOf(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }
        return authentication.getPrincipal() instanceof AppPrincipal principal
                ? principal : null;
    }

}
