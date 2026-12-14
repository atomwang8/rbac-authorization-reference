package com.example.rbac.security;

import com.example.rbac.domain.CaseStatus;
import com.example.rbac.domain.Permission;
import com.example.rbac.domain.PolicyCase;
import com.example.rbac.domain.Role;
import com.example.rbac.service.AuditLog;
import com.example.rbac.service.PolicyCaseStore;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PolicyAuthorizationServiceTest {

    private final PolicyAuthorizationService authz =
            new PolicyAuthorizationService(new PolicyCaseStore(), new AuditLog());

    private static AppPrincipal user(String id, String branch, Role... roles) {
        return new AppPrincipal(id, branch, Set.of(roles));
    }

    private static PolicyCase submitted(String owner, String branch, String amount,
                                        String submittedBy) {
        return new PolicyCase("CASE-X", owner, branch, new BigDecimal(amount),
                CaseStatus.SUBMITTED, submittedBy);
    }

    @Test
    void agentSeesOnlyOwnCases() {
        PolicyCase own = submitted("agent1", "TPE", "100000", "agent1");
        PolicyCase others = submitted("agent2", "TPE", "100000", "agent2");
        AppPrincipal agent = user("agent1", "TPE", Role.AGENT);
        assertTrue(authz.decide(agent, Permission.POLICY_VIEW, own).allowed());
        assertFalse(authz.decide(agent, Permission.POLICY_VIEW, others).allowed());
    }

    @Test
    void underwriterIsBranchScopedSeniorIsNot() {
        PolicyCase khCase = submitted("agent2", "KH", "100000", "agent2");
        assertFalse(authz.decide(user("uw1", "TPE", Role.UNDERWRITER),
                Permission.POLICY_APPROVE, khCase).allowed());
        assertTrue(authz.decide(user("senior1", "HQ", Role.SENIOR_UNDERWRITER),
                Permission.POLICY_APPROVE, khCase).allowed());
    }

    @Test
    void highValueApprovalNeedsSeniorPermission() {
        PolicyCase big = submitted("agent1", "TPE", "2000000", "agent1");
        Decision denied = authz.decide(user("uw1", "TPE", Role.UNDERWRITER),
                Permission.POLICY_APPROVE, big);
        assertFalse(denied.allowed());
        assertTrue(denied.reasons().toString().contains("POLICY_APPROVE_HIGH_VALUE"));
        assertTrue(authz.decide(user("senior1", "HQ", Role.SENIOR_UNDERWRITER),
                Permission.POLICY_APPROVE, big).allowed());
    }

    @Test
    void separationOfDutiesBlocksSelfApproval() {
        PolicyCase own = submitted("dual1", "TPE", "100000", "dual1");
        AppPrincipal dual = user("dual1", "TPE", Role.AGENT, Role.UNDERWRITER);
        Decision decision = authz.decide(dual, Permission.POLICY_APPROVE, own);
        assertFalse(decision.allowed());
        assertTrue(decision.reasons().toString().contains("separation of duties"));
    }

    @Test
    void auditorReadsEverythingChangesNothing() {
        PolicyCase any = submitted("agent2", "KH", "5000000", "agent2");
        AppPrincipal auditor = user("auditor1", "HQ", Role.COMPLIANCE_AUDITOR);
        assertTrue(authz.decide(auditor, Permission.POLICY_VIEW, any).allowed());
        assertFalse(authz.decide(auditor, Permission.POLICY_APPROVE, any).allowed());
    }

    @Test
    void adminHasNoBusinessPermissions() {
        PolicyCase any = submitted("agent1", "TPE", "100000", "agent1");
        AppPrincipal admin = user("admin1", "HQ", Role.ADMIN);
        assertFalse(authz.decide(admin, Permission.POLICY_VIEW, any).allowed());
        assertFalse(authz.decide(admin, Permission.POLICY_APPROVE, any).allowed());
        assertTrue(authz.decide(admin, Permission.ADMIN_MANAGE, null).allowed());
    }

    @Test
    void draftCannotBeApproved() {
        PolicyCase draft = new PolicyCase("CASE-D", "agent1", "TPE",
                new BigDecimal("100000"), CaseStatus.DRAFT, null);
        assertFalse(authz.decide(user("uw1", "TPE", Role.UNDERWRITER),
                Permission.POLICY_APPROVE, draft).allowed());
    }
}
