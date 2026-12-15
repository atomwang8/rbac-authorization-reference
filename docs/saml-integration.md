# SAML integration (Keycloak)

The demo profile simulates the IdP. This walkthrough replaces it with
real SAML 2.0 using Keycloak, without changing any authorization code:
both profiles produce the same `AppPrincipal` through
`SamlAttributeRoleMapper`.

## 1. Start Keycloak

```bash
docker compose up -d
```

Admin console: http://localhost:8080 (admin / admin). Change these
credentials for anything beyond a laptop demo.

## 2. Create the realm and groups

1. Create realm `rbac-demo`.
2. Groups: `idp-agent`, `idp-underwriter`, `idp-senior-underwriter`,
   `idp-claims`, `idp-auditor`, `idp-admin`.
   These names must match `rbac.group-role-mapping` in
   `backend/src/main/resources/application.yml`.
3. Users mirroring the demo directory (agent1, agent2, uw1, senior1,
   claims1, auditor1, admin1, dual1), each joined to the matching group(s). Set a
   `branch` user attribute on each (TPE / KH / HQ).

## 3. Create the SAML client

1. Clients → Create client → type **SAML**, client ID
   `rbac-authorization-reference` (must match `rbac.saml.entity-id`).
2. Root URL / Home URL: `http://localhost:8080` — wait, the backend
   also wants 8080. Run the backend on another port for this profile:
   `--server.port=8081`, and use `http://localhost:8081` as the base
   URL below.
3. Valid redirect URIs: `http://localhost:8081/login/saml2/sso/idp`
4. Master SAML Processing URL: `http://localhost:8081/login/saml2/sso/idp`
5. Client signature required: off for the demo (the SP has no signing
   key configured); turn it on with a real keystore in production.

## 4. Attribute mappers (the part that feeds authorization)

On the client, add protocol mappers so the assertion carries:

- **Group list** mapper → attribute name `groups`. This is the input
  to `SamlAttributeRoleMapper`.
- **User attribute** mapper → user attribute `branch`, SAML attribute
  name `branch`.

Without these, login succeeds and the user can do nothing — which is
the deny-by-default design working, and the first thing to check when
"login works but everything is 403".

## 5. Build the frontend into the backend and run

```bash
cd frontend && npm install && npm run build
cd ../backend
mvn spring-boot:run -Dspring-boot.run.profiles=saml \
  -Dspring-boot.run.arguments=--server.port=8081
```

Open http://localhost:8081, click through to the IdP login, and sign in
as a Keycloak user. The Vue app calls `/api/me` with the session cookie;
menus and case scope follow the groups in the assertion.

Metadata URL used by the backend (override with `SAML_METADATA_URI`):
`http://localhost:8080/realms/rbac-demo/protocol/saml/descriptor`

## Production notes

- Serve over HTTPS; assertion consumer endpoints over HTTP are a demo
  convenience only.
- Configure SP signing/encryption keys and require signed assertions.
- Decide session lifetime vs. role-revocation latency: a group removed
  in the IdP does not shrink an existing session's permissions until
  re-authentication. Short sessions or back-channel checks are the
  usual answers; pick consciously.
- The frontend demo-login code path (`X-Demo-User`) must not ship in a
  build that also enables the saml profile for real users.
