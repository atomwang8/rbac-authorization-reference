# Pitfalls

Authorization bugs that survive code review because each line looks fine.

## Frontend-only enforcement

Hiding the Approve button stops honest users. The API check stops
everyone else. If a permission exists only in Vue, it does not exist.
Test denials at the HTTP layer, as `PolicyCaseControllerTest` does.

## The god-mode admin

"Admin can do everything" feels convenient and destroys separation of
duties, audit meaning, and blast-radius control in one move. Here ADMIN
cannot even view a case. If support truly needs break-glass access,
make it a separate, alarmed, time-boxed grant — not a role definition.

## Trusting IdP group names as authorities

Using assertion groups directly as Spring authorities couples your
security model to IdP naming and to whoever can create groups there.
Map explicitly; unknown groups grant nothing.

## Role explosion

A role per branch per function (`TPE_UNDERWRITER`, `KH_UNDERWRITER`, …)
multiplies forever. Scope belongs in attributes (branch) checked
contextually, not in role names.

## Existence leaks

Returning 404 for "not yours" and 403 for "yours but forbidden" lets an
attacker enumerate valid case IDs. This project denies uniformly at the
authorization layer. Know which behavior you chose and why.

## Stale permissions in long sessions

Roles are resolved at login. Revoke a group in the IdP and the existing
session keeps its permissions until expiry or re-authentication. Session
lifetime is an authorization decision.

## Denials nobody sees

If denied attempts are not logged and reviewed, probing is invisible and
training problems look like user error. Audit denials with reasons.

## Maker-checker by role only

"Agents submit, underwriters approve" fails the day one person holds
both roles — which is always eventually. Separation of duties must
compare the approver to the actual submitter, as done here.

## Permission checks without state

Approving an already-approved case, submitting twice, settling a closed
claim: state-machine checks are authorization checks. A permission is
never unconditional.
