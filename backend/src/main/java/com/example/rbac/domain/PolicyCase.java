package com.example.rbac.domain;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;

/**
 * A synthetic insurance policy-change case. The fields are chosen because
 * authorization rules need them: owner (ownership scoping), branch
 * (organizational scoping), amount (approval threshold), submittedBy
 * (separation of duties), status (state-dependent permissions)
 *
 * @author AtomWang
 * @date 2026/12/15
 */
public class PolicyCase {

    private final String id;
    private final String ownerAgentId;
    private final String branch;
    private final BigDecimal amount;
    private volatile CaseStatus status;
    private volatile String submittedBy;

    public PolicyCase(String id, String ownerAgentId, String branch,
                      BigDecimal amount, CaseStatus status, String submittedBy) {
        this.id = id;
        this.ownerAgentId = ownerAgentId;
        this.branch = branch;
        this.amount = amount;
        this.status = status;
        this.submittedBy = submittedBy;
    }


    public String id() {
        return id;
    }


    public String ownerAgentId() {
        return ownerAgentId;
    }


    public String branch() {
        return branch;
    }


    public BigDecimal amount() {
        return amount;
    }


    public CaseStatus status() {
        return status;
    }


    public String submittedBy() {
        return submittedBy;
    }


    public synchronized void submit(String userId) {
        if (status != CaseStatus.DRAFT) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "only DRAFT cases can be submitted");
        }
        status = CaseStatus.SUBMITTED;
        submittedBy = userId;
    }


    public synchronized void approve() {
        if (status != CaseStatus.SUBMITTED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "only SUBMITTED cases can be approved");
        }
        status = CaseStatus.APPROVED;
    }


    public synchronized void reject() {
        if (status != CaseStatus.SUBMITTED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "only SUBMITTED cases can be rejected");
        }
        status = CaseStatus.REJECTED;
    }

}
