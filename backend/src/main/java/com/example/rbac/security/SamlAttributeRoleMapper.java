package com.example.rbac.security;

import com.example.rbac.domain.Role;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Maps SAML assertion attributes to application roles.
 *
 * Trust boundary: the IdP asserts group membership; this application
 * decides what those groups mean here. Group names from the IdP are
 * never used directly as authorities, and unknown groups grant nothing.
 * That keeps an IdP-side rename or an over-broad group from silently
 * becoming application privilege.
 */
@Component
public class SamlAttributeRoleMapper {

    /** Attribute names commonly carrying group membership. */
    static final String[] GROUP_ATTRIBUTES = {"groups", "memberOf", "http://schemas.xmlsoap.org/claims/Group"};

    private final RbacProperties properties;

    public SamlAttributeRoleMapper(RbacProperties properties) {
        this.properties = properties;
    }

    public Set<Role> mapGroups(Collection<String> groups) {
        Set<Role> roles = EnumSet.noneOf(Role.class);
        if (groups == null) {
            return roles;
        }
        for (String group : groups) {
            Role role = properties.groupRoleMapping().get(group);
            if (role != null) {
                roles.add(role);
            }
        }
        return roles;
    }

    public AppPrincipal toPrincipal(String userId, String branch,
                                    Map<String, ? extends Collection<String>> attributes) {
        Set<Role> roles = EnumSet.noneOf(Role.class);
        if (attributes != null) {
            for (String attribute : GROUP_ATTRIBUTES) {
                roles.addAll(mapGroups(attributes.get(attribute)));
            }
        }
        return new AppPrincipal(userId, branch, roles);
    }
}
