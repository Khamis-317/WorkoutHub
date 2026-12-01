# WorkoutHub

A workout tracker in the spirit of Hevy and Strong, with a social layer, a coaching platform and AI-assisted training insights.

## Repository layout

```
apps/
  backend/     Spring Boot API (Java 25, PostgreSQL)        ← available now
  mobile/      Expo / React Native athlete app (offline-first)  ← Phase 5
  web/         React web app: profiles, feed, stats           ← Phase 7
  coach/       React coach dashboard                          ← Phase 8
packages/      Shared TypeScript: generated API client, domain helpers (with the first JS app)
infra/         Docker Compose for local infrastructure
```

One repository on purpose: the backend's OpenAPI spec generates the TypeScript client every app uses,
so an API change and its client updates land in the same branch.

## Quick start

Requirements: **JDK 25**, **Docker**, `make`.

```bash
make infra-up   # PostgreSQL :5433, Redis :6379, Mailpit :8025
make backend    # API on http://localhost:8080
```

On first start the database is migrated and filled with demo data (23 athletes, ~1,900 workouts).

| What | Where |
|------|-------|
| API explorer (Swagger UI) | http://localhost:8080/swagger-ui.html |
| Health check | http://localhost:8080/actuator/health |
| Emails sent by the backend | http://localhost:8025 |

**Trying the API:** open Swagger UI → *Authorize* → under **demoLogin** enter `demo` / `Password123!` → *Authorize*.
Every *Try it out* call is now authenticated. Other demo accounts: `newbie` (4 weeks, beginner) and `veteran` (1 year, advanced).

Run `make` to see every command (tests, database reset, psql shell...).
