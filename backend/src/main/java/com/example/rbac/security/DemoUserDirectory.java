package com.example.rbac.security;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Simulated IdP user directory for the demo profile. Each entry is what a
 * SAML assertion would carry: subject, branch attribute, group attribute.
 * The frontend "login" picks one of these; no password exists because
 * this stands in for the IdP, it is not an authentication mechanism.
 */
@Component
@Profile("demo")
public class DemoUserDirectory {

    public record DemoUser(String userId, String displayName, String branch,
                           List<String> groups) {
    }

    private final List<DemoUser> users = List.of(
            new DemoUser("agent1", "Agent One (Taipei)", "TPE", List.of("idp-agent")),
            new DemoUser("agent2", "Agent Two (Kaohsiung)", "KH", List.of("idp-agent")),
            new DemoUser("uw1", "Underwriter (Taipei)", "TPE", List.of("idp-underwriter")),
            new DemoUser("senior1", "Senior Underwriter", "HQ", List.of("idp-senior-underwriter")),
            new DemoUser("claims1", "Claims Adjuster", "TPE", List.of("idp-claims")),
            new DemoUser("auditor1", "Compliance Auditor", "HQ", List.of("idp-auditor")),
            new DemoUser("admin1", "System Admin", "HQ", List.of("idp-admin")),
            // One person holding both hats: exists to demonstrate that
            // separation of duties still blocks self-approval.
            new DemoUser("dual1", "Agent + Underwriter (SoD demo)", "TPE",
                    List.of("idp-agent", "idp-underwriter")));

    private final Map<String, DemoUser> byId = users.stream()
            .collect(java.util.stream.Collectors.toMap(DemoUser::userId, u -> u));

    public List<DemoUser> users() {
        return users;
    }

    public Optional<DemoUser> find(String userId) {
        return Optional.ofNullable(byId.get(userId));
    }
}
