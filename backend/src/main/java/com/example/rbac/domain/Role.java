package com.example.rbac.domain;

import java.util.EnumSet;
import java.util.Set;

/**
 * Application roles and the permissions each one grants.
 *
 * Deliberate choices worth noticing:
 * - ADMIN has no business permissions. Administering the system and
 *   approving insurance cases are different powers; combining them in
 *   one "superuser" is how separation of duties dies.
 * - COMPLIANCE_AUDITOR can see everything and change nothing.
 * - SENIOR_UNDERWRITER repeats UNDERWRITER's permissions explicitly
 *   instead of relying on role-hierarchy magic, so the full grant is
 *   readable in one place.
 */
public enum Role {
    AGENT(EnumSet.of(
            Permission.POLICY_VIEW,
            Permission.POLICY_CREATE,
            Permission.POLICY_SUBMIT)),
    UNDERWRITER(EnumSet.of(
            Permission.POLICY_VIEW,
            Permission.POLICY_APPROVE,
            Permission.POLICY_REJECT)),
    SENIOR_UNDERWRITER(EnumSet.of(
            Permission.POLICY_VIEW,
            Permission.POLICY_APPROVE,
            Permission.POLICY_APPROVE_HIGH_VALUE,
            Permission.POLICY_REJECT)),
    CLAIMS_ADJUSTER(EnumSet.of(
            Permission.CLAIM_VIEW,
            Permission.CLAIM_SETTLE)),
    COMPLIANCE_AUDITOR(EnumSet.of(
            Permission.POLICY_VIEW,
            Permission.AUDIT_VIEW)),
    ADMIN(EnumSet.of(
            Permission.ADMIN_MANAGE,
            Permission.AUDIT_VIEW));

    private final Set<Permission> permissions;

    Role(Set<Permission> permissions) {
        this.permissions = Set.copyOf(permissions);
    }

    public Set<Permission> permissions() {
        return permissions;
    }
}
