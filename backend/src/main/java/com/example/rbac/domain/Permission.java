package com.example.rbac.domain;

/**
 * Fine-grained permissions. Controllers and services check permissions,
 * never roles directly: roles are just named bundles of permissions, so
 * reorganizing roles does not require touching every check.
 */
public enum Permission {
    POLICY_VIEW,
    POLICY_CREATE,
    POLICY_SUBMIT,
    POLICY_APPROVE,
    POLICY_APPROVE_HIGH_VALUE,
    POLICY_REJECT,
    CLAIM_VIEW,
    CLAIM_SETTLE,
    AUDIT_VIEW,
    ADMIN_MANAGE
}
