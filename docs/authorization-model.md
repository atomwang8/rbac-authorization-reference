# Authorization model

## The layers

```
SAML assertion          application                 decision
──────────────          ───────────                 ────────
groups attribute   →    roles (mapped,        →     permission check
branch attribute        unknown = nothing)          + contextual rules
subject (NameID)        permissions (bundled        + state machine
                        by role)                    = allow / deny + reasons
```

Each layer has one owner. The IdP owns group membership. The
application owns what groups mean here, what roles may do, and the
contextual rules. When an auditor asks "why could this person approve
that case", every layer has an answer.

## Why permissions, not roles, in checks

`@PreAuthorize("hasRole('UNDERWRITER')")` scattered across controllers
freezes today's org chart into code. Checking `POLICY_APPROVE` instead
means splitting UNDERWRITER into two roles tomorrow is a catalog change,
not a code hunt. The frontend follows the same rule: menus derive from
`/api/me` permissions, never role names.

## Where RBAC stops and context starts

RBAC alone cannot express:

- **Ownership** — an agent sees their own cases, not every agent's.
- **Organization scope** — an underwriter decides their branch's cases.
- **Thresholds** — approval authority grows with seniority and amount.
- **State** — a draft cannot be approved; an approved case is final.
- **Separation of duties** — the maker never checks their own work,
  even holding both roles. This is the rule pure RBAC structurally
  cannot state, because it relates the user to the resource's history.

These are attribute-based (ABAC) rules. Note that data visibility scopes
(`COMPLIANCE_AUDITOR` / `SENIOR_UNDERWRITER` = global, `UNDERWRITER` = branch,
`AGENT` = own) are currently evaluated on principal roles inside
`PolicyAuthorizationService`, while endpoint and action gates remain
permission-driven. This project implements them in
one service with explainable reasons rather than adopting a policy
engine; `docs/learning-path.md` sketches the OPA/Cedar migration when
rule count or multi-service sharing justifies it.

## Deny by default, everywhere

- Unknown IdP group → no role.
- No role → no permissions → authenticated but powerless.
- Missing permission → deny before contextual rules run.
- Case not found on a permission check → deny (and the API returns 403,
  not 404, so existence does not leak through authorization probing —
  note the tradeoff: legitimate users get a less helpful error).

## Decision audit

Allows and denials are recorded with reasons. In production this log
belongs in tamper-evident storage with retention per your regulator;
here it is in-memory and visible to AUDIT_VIEW holders so learners can
watch decisions accumulate.
