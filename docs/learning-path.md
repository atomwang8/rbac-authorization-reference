# Learning path

Exercises in increasing depth. Each is small; each teaches a real
authorization concept.

1. **Add a role.** Create `BRANCH_MANAGER` (view + audit, branch-scoped)
   end to end: enum, group mapping, demo user, tests. Notice the
   frontend needs no change — menus come from permissions.
2. **Add a permission.** Split `POLICY_REJECT` into reject-with-reason
   requiring a comment. Watch how many places a permission touches.
3. **Delegation.** An underwriter on leave delegates approval to a peer
   for two weeks. Model expiry, audit both identities, and decide
   whether delegation can cross branches. (It should not.)
4. **Step-up authentication.** High-value approval requires fresh
   authentication (SAML `ForceAuthn` / authn context). Implement the
   check in the decision service first, then the IdP round-trip.
5. **Persist it.** Replace in-memory stores with JPA; move the audit log
   to append-only storage. Decide what happens to decisions recorded
   for cases that are later deleted.
6. **Policy engine.** Re-implement `PolicyAuthorizationService` rules
   in OPA (Rego) or Cedar behind the same interface. Compare: where do
   reasons come from, how do you unit-test policies, who reviews a
   policy change?
7. **Provisioning (SCIM).** Groups currently arrive at login. Add SCIM
   so joiner/mover/leaver events provision and deprovision before the
   next login — and think through what deprovisioning must do to live
   sessions.
8. **Multi-tenancy.** Two insurance companies, one deployment. Tenant
   becomes a first-class attribute in every rule and query. Find every
   place this codebase would leak across tenants today.
