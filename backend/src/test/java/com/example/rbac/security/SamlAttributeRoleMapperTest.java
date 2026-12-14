package com.example.rbac.security;

import com.example.rbac.domain.Role;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SamlAttributeRoleMapperTest {

    private final SamlAttributeRoleMapper mapper = new SamlAttributeRoleMapper(
            new RbacProperties(Map.of(
                    "idp-agent", Role.AGENT,
                    "idp-underwriter", Role.UNDERWRITER)));

    @Test
    void mapsKnownGroupsToRoles() {
        assertEquals(Set.of(Role.AGENT, Role.UNDERWRITER),
                mapper.mapGroups(List.of("idp-agent", "idp-underwriter")));
    }

    @Test
    void unknownGroupsGrantNothing() {
        assertTrue(mapper.mapGroups(List.of("idp-superuser", "Domain Admins")).isEmpty());
    }

    @Test
    void readsGroupsFromAssertionAttributes() {
        AppPrincipal principal = mapper.toPrincipal("agent1", "TPE",
                Map.of("groups", List.of("idp-agent")));
        assertEquals(Set.of(Role.AGENT), principal.roles());
        assertEquals("TPE", principal.branch());
    }

    @Test
    void missingAttributesMeanNoRoles() {
        AppPrincipal principal = mapper.toPrincipal("nobody", null, Map.of());
        assertTrue(principal.roles().isEmpty());
        assertTrue(principal.permissions().isEmpty());
    }
}
