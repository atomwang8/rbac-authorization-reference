package com.example.rbac.domain;

import java.math.BigDecimal;

/**
 * A synthetic insurance policy-change case. The fields are chosen because
 * authorization rules need them: owner (ownership scoping), branch
 * (organizational scoping), amount (approval threshold), submittedBy
 * (separation of duties), status (state-dependent permissions).
 */
public class PolicyCase {

    private final String id;
    private final String ownerAgentId;
    private final String branch;
    private final BigDecimal amount;
    private CaseStatus status;
    private String submittedBy;

    public PolicyCase(String id, String ownerAgentId, String branch,
                      BigDecimal amount, CaseStatus status, String submittedBy) {
        this.id = id;
        this.ownerAgentId = ownerAgentId;
        this.branch = branch;
        this.amount = amount;
        this.status = status;
        this.submittedBy = submittedBy;
    }

    public String id() { return id; }
    public String ownerAgentId() { return ownerAgentId; }
    public String branch() { return branch; }
    public BigDecimal amount() { return amount; }
    public CaseStatus status() { return status; }
    public String submittedBy() { return submittedBy; }

    public void submit(String userId) {
        this.status = CaseStatus.SUBMITTED;
        this.submittedBy = userId;
    }

    public void approve() { this.status = CaseStatus.APPROVED; }
    public void reject() { this.status = CaseStatus.REJECTED; }
}
