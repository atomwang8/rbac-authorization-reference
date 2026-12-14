# Demo walkthrough

Five minutes, four logins, every authorization idea in the project.
Demo profile only — identities are simulated, data is synthetic.

## Start

```bash
docker compose --profile demo up --build   # app on http://localhost:8081
```

or without Docker:

```bash
cd backend && mvn spring-boot:run
cd frontend && npm install && npm run dev  # http://localhost:5173
```

## 1. Login screen — the simulated IdP

![Login](images/login.png)

Each card is an identity plus the groups a SAML assertion would carry.
Nothing here is a password check; this stands in for the IdP so the
authorization side can be exercised. The real flow is in
[saml-integration.md](saml-integration.md).

## 2. Agent One — ownership scoping

![Agent dashboard](images/agent.png)

Sees only their own cases (CASE-1001, CASE-1003). CASE-1002 belongs to
another agent and is filtered out **by the backend**, not hidden by the
frontend. Can create and submit; there is no Approve button because the
permission does not exist for this role — and calling the API directly
returns 403, which the tests verify.

## 3. Senior Underwriter — scope and thresholds

![Senior underwriter dashboard](images/senior-underwriter.png)

Sees every branch, including the high-value CASE-1002 (2,000,000).
Log in as the regular Underwriter instead and that case is outside
branch scope; even in-branch, amounts above 1,000,000 require the
`POLICY_APPROVE_HIGH_VALUE` permission. Click **Why?** on any row to
see the backend explain its decision.

## 4. Compliance Auditor — read everything, change nothing

![Auditor dashboard](images/auditor.png)

All cases, no action buttons, plus the decision audit tab:

![Decision audit](images/audit.png)

Every allow and denial from the previous steps is recorded with
reasons. Denials are first-class audit events.

## 5. The two contrasts worth showing an interviewer

- **System Admin** has the role catalog and audit log, and no business
  permissions at all. Administering the system ≠ approving cases.
- **Agent + Underwriter** holds both hats, creates and submits a case,
  and still cannot approve it: separation of duties compares the
  approver to the actual submitter, not to role names. The denial
  reason says so, and the audit log keeps it.
