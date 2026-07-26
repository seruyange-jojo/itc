# URL Shortener Service (Spring Boot)

A URL shortener like bit.ly: shorten a long URL, expand it back, redirect on
visit, and track how many times each short link has been hit — with optional
Redis-backed caching on the hot read path.

## Endpoints

| Method | Path                     | Purpose                                              |
|--------|--------------------------|-------------------------------------------------------|
| POST   | `/api/shorten`           | Create a short code for a long URL                    |
| GET    | `/api/expand/{code}`     | Resolve a short code to its long URL (JSON, no redirect) |
| GET    | `/{code}`                | Browser-friendly: 302 redirects to the long URL        |
| GET    | `/api/stats/{code}`      | Visit count + metadata for a short code                |

## Run it

```bash
mvn spring-boot:run
```

## Try it with curl

```bash
# 1. Shorten a URL
curl -s -X POST http://localhost:8080/api/shorten \
  -H "Content-Type: application/json" \
  -d '{"longUrl": "https://www.amazon.com/ASUS-ROG-Strix-Gaming-Laptop/dp/B0DZZWMB2L/ref=sr_1_10?_encoding=UTF8&content-id=amzn1.sym.0a756ea7-0115-4102-86ad-9ef42571e0d7&dib=eyJ2IjoiMSJ9.5K_VbOhGGNStSZei55Kpy7R4zZXcCLZxDKCdMHon53Ah6-l-u0_I5vVcWRcudXTe5h9IREmdWAS79PnJAnLLsbFv-uyPmHligN3_h8v9q8FjLXFT3D4YcMeLpRetvAF1YlNwfvQwcCmXeZddL3CAKMjn9DSzUstAadhnQ_EsKxcVlmTZkr4uHrawaxyoHMEyuH53W-V0F9dNKsO5CT137lFtM4AeDEsMAef2Xl7X3Zg.QaPlQxztMcIXJzp1w8hPf_lKeWdlHIxBwOnhJK07YZE&dib_tag=se&keywords=electronics+for+college+students&pd_rd_r=8f82936d-5e4a-470b-a131-9b58003e5da6&pd_rd_w=ZrEHK&pd_rd_wg=JYyT9&qid=1785089824&sr=8-10"}'
# => {"shortCode":"aB3xQ9z","shortUrl":"http://localhost:8080/aB3xQ9z","longUrl":"..."}

# 2. Expand it (pure JSON, no redirect) — also counts as a visit
curl -s http://localhost:8080/api/expand/aB3xQ9z

# 3. Follow the actual redirect, the way a browser would
curl -i http://localhost:8080/aB3xQ9z

# 4. Check visit stats
curl -s http://localhost:8080/api/stats/aB3xQ9z
```

## Design notes (worth knowing for a walkthrough)

- **Short code generation**: random 7-character base62 string (`a-zA-Z0-9`),
  regenerated on collision (checked against the DB before saving). 62^7 ≈ 3.5
  trillion possibilities, so collisions are rare, but the code still handles
  them rather than assuming they can't happen.
- **Visit counting is atomic at the DB level** — `UPDATE ... SET visit_count =
  visit_count + 1`, not "read then write in Java" — so concurrent requests to
  the same short link can't lose an increment in a race condition.
- **Caching only the read, never the count**: `resolve()` (short code → long
  URL) is `@Cacheable` because that mapping never changes once created — a
  perfect caching candidate. Visit counts are deliberately NOT cached and NOT
  bundled into that same call, because they change on every hit; caching them
  would show stale numbers.
- **Redis is optional, not required**: caching defaults to a simple in-memory
  map (`spring.cache.type=simple`) so the project runs with zero extra
  infrastructure. Flip `spring.cache.type=redis` in `application.properties`
  and point it at a running Redis instance to get the bonus feature — no code
  changes needed, since `@Cacheable` is storage-agnostic.

## Tests

```bash
mvn test
```

Covers: shortening, expand + redirect, visit-count accuracy across multiple
hits, 404 on unknown codes, and validation on blank input.

## Switching to PostgreSQL

Same as the auth-system project: comment out the H2 block in
`application.properties`, uncomment the PostgreSQL block, and supply
`DB_HOST` / `DB_NAME` / `DB_USER` / `DB_PASSWORD`.
