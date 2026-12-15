package com.example.rbac.security;

import com.example.rbac.domain.Role;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Maps SAML assertion attributes to application roles
 *
 * Trust boundary: the IdP asserts group membership; this application
 * decides what those groups mean here. Group names from the IdP are
 * never used directly as authorities, and unknown groups grant nothing.
 * That keeps an IdP-side rename or an over-broad group from silently
 * becoming application privilege
 *
 * @author AtomWang
 * @date 2026/12/15
 */
@Component
public class SamlAttributeRoleMapper {

    private final RbacProperties properties;

    public SamlAttributeRoleMapper(RbacProperties properties) {
        this.properties = properties;
    }


    public Set<Role> mapGroups(Collection<String> groups) {
        if (CollectionUtils.isEmpty(groups)) {
            return EnumSet.noneOf(Role.class);
        }
        return groups.stream()
                .filter(StringUtils::isNotBlank)
                .map(properties.groupRoleMapping()::get)
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(() -> EnumSet.noneOf(Role.class)));
    }


    public AppPrincipal toPrincipal(String userId, String branch,
                                    Map<String, ? extends Collection<String>> attributes) {
        Set<Role> roles = EnumSet.noneOf(Role.class);
        if (MapUtils.isNotEmpty(attributes)) {
            List<String> groupAttributes = List.of(
                    "groups", "memberOf", "http://schemas.xmlsoap.org/claims/Group");
            groupAttributes.stream()
                    .map(attributes::get)
                    .map(this::mapGroups)
                    .forEach(roles::addAll);
        }
        return new AppPrincipal(userId, branch, roles);
    }

}
