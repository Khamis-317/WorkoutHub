# WorkoutHub backend

Spring Boot 4 · Java 25 · PostgreSQL 18 · Flyway · Spring Security (JWT) · springdoc + Scalar · Testcontainers

## Run

```bash
make infra-up                 # from the repo root
./mvnw spring-boot:run        # from apps/backend (or `make backend` from the root)
```

The `dev` profile is active by default. It points at the Docker Compose database, uses a dev-only JWT key and
seeds demo data into an empty database. API explorer: http://localhost:8080/scalar (Swagger UI fallback at
`/swagger-ui.html`). Override anything with an `apps/backend/.env` file (see `.env.example`).

## Test

```bash
./mvnw verify
```

Integration tests start a throwaway PostgreSQL with Testcontainers, so Docker must be running. Nothing is mocked
between the HTTP layer and the database.

## Code layout: package by feature

```
com.workouthub
├── common/      shared kernel: BaseEntity, error handling (Problem Details), config
├── identity/    accounts, registration/login, JWT security
├── exercise/    the exercise and muscle catalog (reference data)
├── workout/     workout tracking: upload (aggregate root), exercise history sync
└── dev/         dev-profile only: demo data seeder, Swagger demo login
```

Each feature has `api/` (controllers and request/response records), `domain/` (entities and repositories) and its
services at the feature root. Features talk to each other through services and ids, never through each other's
entities. For example, a `Workout` stores a `userId` and an `exerciseId`, not JPA links to `User` and `Exercise`.

## Conventions

- **Schema** is owned by Flyway (`src/main/resources/db/migration`). Hibernate only validates (`ddl-auto: validate`).
  Never edit an applied migration; add a new one.
- **JSON** is snake_case. Request and response bodies are Java records with `@Schema` examples.
- **Errors** are RFC 9457 Problem Details with a stable `code` (`validation_failed`, `not_found`, `conflict`...),
  plus `errors[]` with JSON field paths for validation failures.
- **Ids** of user-owned data are UUIDs generated on the client (offline-first); uploads are idempotent.
- **Weights** are stored in kilograms (`*_kg`). Unit conversion is a client concern.
- **Time**: always `TIMESTAMPTZ`; services read "now" from the injected `Clock`.
- **Reads vs writes**: writes go through JPA aggregates; read-heavy reporting queries use `JdbcClient` with plain SQL.

## Configuration

| Property | Env var | Notes |
|----------|---------|-------|
| `spring.datasource.*` | `SPRING_DATASOURCE_URL`, `..._USERNAME`, `..._PASSWORD` | dev defaults to `localhost:5433` |
| `workouthub.security.jwt.secret` | `WORKOUTHUB_SECURITY_JWT_SECRET` | Base64, ≥ 32 bytes. Required in prod |
| `workouthub.security.jwt.access-token-ttl` | `WORKOUTHUB_SECURITY_JWT_ACCESS_TOKEN_TTL` | `15m` by default, `12h` in dev |
| `workouthub.cors.allowed-origins` | `WORKOUTHUB_CORS_ALLOWED_ORIGINS` | comma-separated browser origins |
| `workouthub.dev-data.enabled` | `WORKOUTHUB_DEV_DATA_ENABLED` | dev profile only |
