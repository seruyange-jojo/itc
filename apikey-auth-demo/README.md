# Secure API Key Authentication System (Spring Boot)

A minimal, production-shaped Spring Boot service that authenticates requests using
an API key sent as `Authorization: Bearer <API_KEY>`. Requests without a valid key
get `403 Forbidden`.

## How it works

- **`ApiKeyAuthFilter`** — a servlet filter that runs before Spring Security's normal
  authentication filter. It reads the `Authorization` header, and:
  - No header, or wrong format (`Bearer` prefix missing) → `403`
  - Header present but the key doesn't match anything active in the DB → `403`
  - Valid key → request proceeds, marked authenticated
- **Keys are never stored in plaintext.** Each key is SHA-256 hashed before being
  saved to the `api_keys` table (same principle as password hashing). The raw key
  is only ever shown once, at creation time.
- **`DataSeeder`** seeds one key on startup so the app is testable immediately:
  - If you set the `API_KEY_SEED` env var (see `.env.example`), that value becomes
    your key.
  - Otherwise a random key is generated and printed once to the console log.
- **Storage**: uses an embedded H2 database by default (file-based, so data
  survives restarts) — zero setup required to try it out. `application.properties`
  has a commented-out PostgreSQL block; switch to it for a real deployment by
  supplying `DB_HOST` / `DB_NAME` / `DB_USER` / `DB_PASSWORD`.

## Run it

```bash
# optional: seed a known key instead of a random generated one
export API_KEY_SEED=my-test-key-12345

mvn spring-boot:run
```

Watch the console output — if you didn't set `API_KEY_SEED`, it prints the
generated key once, e.g.:

```
No API_KEY_SEED env var set. Generated a demo API key for local testing:
  sk_live_9f3a1c...
Use it as: Authorization: Bearer sk_live_9f3a1c...
```

## Test with curl

**No key → 403:**
```bash
curl -i http://localhost:8080/api/secure/ping
```

**Wrong key → 403:**
```bash
curl -i http://localhost:8080/api/secure/ping \
  -H "Authorization: Bearer totally-made-up"
```

**Valid key → 200:**
```bash
curl -i http://localhost:8080/api/secure/ping \
  -H "Authorization: Bearer <PASTE_YOUR_KEY_HERE>"
```

**Mint a new key** (also requires a valid key, since anyone minting keys should
already be authenticated — add stricter role checks here for a real admin panel):
```bash
curl -i -X POST http://localhost:8080/api/keys \
  -H "Authorization: Bearer <PASTE_YOUR_KEY_HERE>" \
  -H "Content-Type: application/json" \
  -d '{"label": "mobile-app-prod"}'
```

**Public health check (no key needed):**
```bash
curl -i http://localhost:8080/actuator/health
```

## Automated tests

`src/test/java/.../ApiKeyAuthIntegrationTest.java` covers:
- missing key → 403
- garbage key → 403
- valid key → 200
- public health endpoint bypasses auth

Run with:
```bash
mvn test
```

## Project layout

```
src/main/java/com/servspace/apikeyauth/
├── ApiKeyAuthApplication.java     # entry point
├── config/
│   ├── SecurityConfig.java        # wires the filter into Spring Security
│   └── DataSeeder.java            # seeds a startup key from env or randomly
├── filter/
│   └── ApiKeyAuthFilter.java      # the actual 403-or-proceed logic
├── model/
│   └── ApiKey.java                # JPA entity (stores only a hash)
├── repository/
│   └── ApiKeyRepository.java
├── service/
│   └── ApiKeyService.java         # hashing, validation, key generation
└── controller/
    └── SecureController.java      # example protected + public endpoints
```

## Notes on the security choices

- Keys are hashed (SHA-256) at rest — a DB leak doesn't leak usable keys.
- The filter runs *before* `UsernamePasswordAuthenticationFilter` and short-circuits
  the chain on failure, so protected code never executes for unauthenticated
  requests.
- CSRF is disabled and sessions are stateless — appropriate for a token-based API,
  not for a browser session app.
- For real production use: add key expiry, per-key rate limiting, and move key
  *creation* behind a separate admin-only credential rather than "any valid key
  can mint another."
