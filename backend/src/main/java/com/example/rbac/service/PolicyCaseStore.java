package com.example.rbac.service;

import com.example.rbac.domain.CaseStatus;
import com.example.rbac.domain.PolicyCase;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/** In-memory store with synthetic seed data. Not a database substitute. */
@Component
public class PolicyCaseStore {

    private final Map<String, PolicyCase> cases = new ConcurrentHashMap<>();
    private final AtomicInteger sequence = new AtomicInteger(2000);

    public PolicyCaseStore() {
        save(new PolicyCase("CASE-1001", "agent1", "TPE",
                new BigDecimal("500000"), CaseStatus.DRAFT, null));
        save(new PolicyCase("CASE-1002", "agent2", "KH",
                new BigDecimal("2000000"), CaseStatus.SUBMITTED, "agent2"));
        save(new PolicyCase("CASE-1003", "agent1", "TPE",
                new BigDecimal("300000"), CaseStatus.SUBMITTED, "agent1"));
    }

    public Optional<PolicyCase> find(String id) {
        return Optional.ofNullable(cases.get(id));
    }

    public java.util.List<PolicyCase> all() {
        return cases.values().stream()
                .sorted(java.util.Comparator.comparing(PolicyCase::id))
                .toList();
    }

    public PolicyCase create(String ownerAgentId, String branch, BigDecimal amount) {
        PolicyCase created = new PolicyCase("CASE-" + sequence.incrementAndGet(),
                ownerAgentId, branch, amount, CaseStatus.DRAFT, null);
        save(created);
        return created;
    }

    private void save(PolicyCase policyCase) {
        cases.put(policyCase.id(), policyCase);
    }
}
