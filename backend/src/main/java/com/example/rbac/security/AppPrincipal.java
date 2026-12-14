package com.example.rbac.security;

import com.example.rbac.domain.Permission;
import com.example.rbac.domain.Role;

import org.springframework.security.core.AuthenticatedPrincipal;

import java.util.EnumSet;
import java.util.Set;

/**
 * The authenticated user as the application sees them, built once from
 * the SAML assertion (or, in the demo profile, from headers simulating
 * one). Carries identity attributes authorization rules need — notably
 * branch — alongside roles.
 */
public record AppPrincipal(String userId, String branch, Set<Role> roles)
        implements AuthenticatedPrincipal {

    public AppPrincipal {
        roles = roles == null ? Set.of() : Set.copyOf(roles);
    }

    @Override
    public String getName() {
        return userId;
    }

    public Set<Permission> permissions() {
        Set<Permission> all = EnumSet.noneOf(Permission.class);
        roles.forEach(role -> all.addAll(role.permissions()));
        return all;
    }

    public boolean hasPermission(Permission permission) {
        return permissions().contains(permission);
    }

    public boolean hasRole(Role role) {
        return roles.contains(role);
    }
}
