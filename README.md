# RBAC Authorization Reference

Full-stack reference for what happens **after** SAML login: turning an
assertion's group attribute into roles, permissions, and contextual
authorization decisions — with a Vue frontend that shows each role a
different application.

Companion to [saml-sso-reference](https://github.com/atomwang8/saml-sso-reference),
which covers authentication. This one covers authorization.

**Stack:** Vue 3 + Vite frontend, Java 21 + Spring Boot 4 backend,
Spring Security method authorization. [繁體中文說明](README.zh-TW.md)

![Simulated IdP login](docs/images/login.png)

## Run it (demo profile, simulated IdP)

One command with Docker:

```bash
docker compose --profile demo up --build   # http://localhost:8081
```

Screenshots and a five-minute guided tour: [docs/demo.md](docs/demo.md).

Or run the two halves directly:

```bash
# terminal 1 — backend on :8080
cd backend && mvn spring-boot:run

# terminal 2 — frontend on :5173 (proxies /api to :8080)
cd frontend && npm install && npm run dev
```

Open http://localhost:5173 and pick an identity. Try these contrasts:

| Login as | You see |
|---|---|
| Agent One | Only own cases, create + submit, no approve |
| Underwriter | Taipei-branch review queue, approve/reject, high-value case blocked |
| Senior Underwriter | All branches, high-value approval allowed |
| Claims Adjuster | Claims workspace only; policy cases do not exist for you |
| Compliance Auditor | Everything, read-only, plus the decision audit log |
| System Admin | Role catalog + audit — and **no** business permissions |
| Agent + Underwriter | Both hats, yet self-approval is still blocked (separation of duties) |

Click **Why?** on any case to see the backend's explainable decision.

> The demo profile simulates the IdP with an `X-Demo-User` header.
> Anyone can claim any identity by setting it. Learning only.

## Run it with real SAML (Keycloak)

```bash
docker compose up -d          # Keycloak on :8080 (admin/admin)
# follow docs/saml-integration.md to create the realm, SAML client,
# groups, users, and attribute mappers
cd frontend && npm install && npm run build   # UI into backend static
cd ../backend && mvn spring-boot:run -Dspring-boot.run.profiles=saml
```

The SAML profile validates real assertions; the groups attribute flows
through the exact same mapper and authorization code as the demo.

## How authorization works here

1. **IdP asserts groups.** The application maps known groups to roles
   (`application.yml`); unknown groups grant nothing. Deny by default.
2. **Roles bundle permissions.** Checks name permissions
   (`POLICY_APPROVE`), never roles, so roles can be reorganized freely.
3. **Context decides the rest.** Ownership scoping, branch scoping,
   amount thresholds, case state, and maker-checker separation of
   duties live in one explainable decision point
   (`PolicyAuthorizationService`), enforced with `@PreAuthorize`.
4. **Every decision is audited**, allows and denials, with reasons.
5. **The frontend derives menus from permissions** (`/api/me`) and the
   case list is filtered server-side. Hiding buttons is presentation;
   the backend checks are the control.

## Layout

```
backend/    Spring Boot 4 API (demo + saml profiles)
frontend/   Vue 3 + Vite SPA
docs/       authorization model, SAML integration, pitfalls, exercises
docker-compose.yml   Keycloak for the SAML profile
```

## Tests

```bash
cd backend && mvn test
```

Unit tests cover group mapping and the decision rules (scoping,
threshold, separation of duties, auditor/admin boundaries); MockMvc
tests cover the HTTP surface per role.

## Scope and limits

Reference implementation with synthetic data and in-memory storage.
It demonstrates authorization design, not production hardening: no
database, no session management beyond Spring defaults, CSRF disabled
for demo simplicity (noted in code), and the demo profile must never
be exposed. See `docs/pitfalls.md` before adapting.

## License

MIT. See [LICENSE](LICENSE).
