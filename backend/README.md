# LUMIÈRE API — Backend (Phase 1: Auth Foundation)

Spring Boot 3.4 backend for the LUMIÈRE optical store. Phase 1 delivers the running
API, PostgreSQL schema, and JWT authentication (register / login / refresh / logout)
with role-based authorization (`ADMIN`, `CUSTOMER`).

## Stack

- Java 21, Spring Boot 3.4.13, Maven
- PostgreSQL 16 (via Docker Compose)
- Flyway migrations (schema is Flyway-only — `ddl-auto: validate`)
- Spring Security 6 + JJWT 0.12.x (stateless JWT, no sessions)

## Getting started

1. Start PostgreSQL:

   ```bash
   docker compose up -d
   ```

2. Run the app (uses the Maven wrapper — no local Maven install needed):

   ```bash
   ./mvnw spring-boot:run
   ```

   (Windows: `mvnw.cmd spring-boot:run`. No local Maven install is required, but a
   JDK 21 must be on `PATH` or pointed to via `JAVA_HOME`.)

The API listens on `http://localhost:8080`. Flyway applies `V1__init_auth.sql`
automatically on first boot, creating the `users` and `refresh_tokens` tables and
seeding one admin account.

### Default admin account

| Email                | Password    | Role  |
|-----------------------|-------------|-------|
| `admin@lumiere.test`  | `Admin123!` | ADMIN |

### Reset the database

```bash
docker compose down -v
docker compose up -d
```

This drops the named volume, so the next boot re-runs migrations from scratch.

## API examples

### Register

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"test@example.com","password":"Password123!","firstName":"Test","lastName":"User"}'
```

### Login

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"test@example.com","password":"Password123!"}'
```

### Refresh (rotates the refresh token — the old one stops working)

```bash
curl -X POST http://localhost:8080/api/auth/refresh \
  -H "Content-Type: application/json" \
  -d '{"refreshToken":"<refreshToken from login/register>"}'
```

### Logout

```bash
curl -X POST http://localhost:8080/api/auth/logout \
  -H "Content-Type: application/json" \
  -d '{"refreshToken":"<refreshToken>"}'
```

### Current user (protected)

```bash
curl http://localhost:8080/api/me \
  -H "Authorization: Bearer <accessToken from login/register>"
```

### Health check (public)

```bash
curl http://localhost:8080/api/health
```

## Notes

- JWT secrets currently live in `application.yml` for local development. Before any
  shared/staging/production deployment, move `lumiere.security.jwt.access-token-secret`
  and `refresh-token-secret` to environment variables.
- CORS allows `http://localhost:5173` and `http://localhost:5174` (the Vite dev server
  ports) — see `lumiere.cors.allowed-origins` in `application.yml`.
- This phase intentionally ships only auth + `/api/me`. Products, orders, and admin UI
  are later phases.
