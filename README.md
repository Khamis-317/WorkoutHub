# WorkoutHub

**The workout tracker where your coach is in every set.**

WorkoutHub speeds up the coach's work and makes every workout easier and smarter for the athlete.

- **Coaches** set a program's rules once. The app turns them into a live target for each set, flags missed reps
  and stalled lifts as they happen, and AI drafts client summaries and program changes for one-tap approval.
- **Athletes** get a clear target for every set and AI insights into their progress, plateaus and muscle balance,
  all logged offline-first and shareable with friends.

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
| API explorer (Scalar) | http://localhost:8080 (redirects to `/scalar`) |
| API explorer fallback (Swagger UI) | http://localhost:8080/swagger-ui.html |
| Health check | http://localhost:8080/actuator/health |
| Emails sent by the backend | http://localhost:8025 |

**Trying the API:** open http://localhost:8080. The demo login is pre-filled: click *Authorize*, then *Test Request*
on any endpoint. (In Swagger UI: *Authorize* → **demoLogin** → `demo` / `Password123!`.) Other demo accounts: `newbie` (4 weeks, beginner) and `veteran` (1 year, advanced).

Run `make` to see every command (tests, database reset, psql shell...).
