package com.example.rbac.security;

import com.example.rbac.domain.Role;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Map;

@ConfigurationProperties(prefix = "rbac")
public record RbacProperties(Map<String, Role> groupRoleMapping) {

    public RbacProperties {
        groupRoleMapping = groupRoleMapping == null ? Map.of() : Map.copyOf(groupRoleMapping);
    }
}
