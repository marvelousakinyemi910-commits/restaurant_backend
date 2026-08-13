# Restaurant Backend — Core Entities Module

Java 17 / Spring Boot 3.2.5. Covers **Branch**, **Menu**, and **Order** (with `OrderItem` and
`OrderStatusUpdate` history) from the PRD. Auth/RBAC, Kafka events, Kitchen Queue, and
Analytics are intentionally left out of this stage — this is the foundation they'll sit on top of.

## What's implemented

- `Branch` — CRUD + activate/deactivate
- `MenuItem` — CRUD + activate/deactivate
- `Order` — create (with items, computed totals, transactional), list (filter by branch/status),
  get by id, status transitions (`RECEIVED → PREPARING → READY → PICKED_UP|SERVED`, enforced
  per order type, invalid transitions rejected with 400)
- `OrderStatusUpdate` — every status change is recorded automatically
- Global exception handling → consistent JSON error shape (404 / 400 / validation errors)
- Bean Validation on every request DTO
- **Kafka events** — `order-created` and `order-status-updated` topics (3 partitions each,
  keyed by `branchId` so a branch's events stay in order). Published from `OrderService`
  right after each successful save. Three consumers stand in for the services the PRD
  describes: `KitchenQueueConsumer` (kitchen-queue-service), `NotificationConsumer`
  (notification-service), `AnalyticsConsumer` (analytics-service) — all currently just
  log what they'd act on; swap the log lines for real logic as those modules get built.

**Known simplification:** events are published inside the same transaction as the DB
write. If the transaction rolled back after the `kafkaTemplate.send()` call, the event
would already be out. Fine for this stage — worth revisiting with a transactional outbox
if this ever needs to be airtight.

Business rules enforced: order must belong to an **active** branch, only **available** menu
items can be ordered, an order must contain at least one item, totals are computed
server-side (never trust client-sent totals), status transitions follow the defined lifecycle.

## Running it

You have three options, from fastest to closest-to-production.

### Option A — H2 only (fastest, zero setup, no Kafka)

This is the **default** profile:

```bash
mvn spring-boot:run
```

Starts on `http://localhost:8080` with an in-memory DB that resets on restart. Kafka
bootstrap points at `localhost:9092` by default — if nothing's listening there, the app
still starts fine (Spring Kafka retries quietly in the background), you just won't see
the consumer log lines. Good enough for testing Branch/Menu/Order in Postman without
installing anything. H2 console: `http://localhost:8080/h2-console` → JDBC URL
`jdbc:h2:mem:restaurantdb`, user `sa`, no password.

### Option B — MySQL + Kafka locally, app run from your IDE/terminal

```bash
docker-compose up -d mysql kafka
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
```

This gets you real MySQL and a real Kafka broker (KRaft mode, single node) while you
still run/debug the app itself normally. Watch the console for `[Kitchen Queue]`,
`[Notification]`, `[Analytics]` log lines after creating an order / updating its status.

### Option C — Everything in Docker (closest to how Render will run it)

```bash
docker-compose up --build
```

Builds the app image and brings up MySQL, Kafka, and the app together, wired to each
other via Docker's internal network. This is the best way to sanity-check the whole
stack before pushing to Render.

Default credentials/hosts (override via env vars if you change `docker-compose.yml`):
MySQL — database `restaurant_db`, user `root`, password `password`; Kafka — internal
listener `kafka:9094`, host-exposed on `localhost:9092`.

## Testing with Postman

1. Import `postman/restaurant-backend.postman_collection.json`.
2. Run **Branches → Create Branch**, then **Menu → Create Menu Item 1 / 2** — each has a
   test script that captures the returned `id` into a collection variable (`branchId`,
   `menuItemId`, `menuItemId2`), so the rest of the requests are already wired up.
3. Run **Orders → Create Order** — it uses those variables to build the order automatically.
4. Walk through the status update requests in order: `PREPARING → READY → SERVED`. The last
   request in the folder (`Invalid Transition`) deliberately tries to go back to `RECEIVED`
   to prove the lifecycle guard returns a `400`.

Base URL defaults to `http://localhost:8080` (collection variable `baseUrl` — change it if
you run on a different port).

## Deploying to Render

Render has no native Java buildpack, so it deploys via the included `Dockerfile`
(multi-stage: Maven build → slim JRE runtime).

1. **Database first.** Render's own managed DB is Postgres, not MySQL, so pick one:
   - **Render MySQL template** — Render → New → "MySQL" (one-click template, runs as a
     private Docker service, not publicly exposed). Or
   - **External MySQL** (PlanetScale, Railway, Aiven, etc.) — same pattern as EduEnroll.

   Either way you'll end up with a host, port, database name, user, and password.

2. **Push this project to GitHub** (Render deploys from a Git repo).

3. **Render → New → Web Service** → connect the repo → Render will detect the `Dockerfile`
   automatically (Environment: **Docker**).

4. **Environment variables** (Settings → Environment), so the `mysql` profile picks them up:
   | Key | Value |
   |---|---|
   | `SPRING_PROFILES_ACTIVE` | `mysql` |
   | `DB_HOST` | your MySQL host (internal hostname if using Render's MySQL, e.g. `mysql`) |
   | `DB_PORT` | `3306` |
   | `DB_NAME` | your database name |
   | `DB_USER` | your DB user |
   | `DB_PASSWORD` | your DB password |

   Render also injects `PORT` automatically — `application.yml` already reads it
   (`server.port: ${PORT:8080}`), so no change needed there.

5. **Deploy.** Render builds the Docker image and gives you a public URL
   (`https://your-service.onrender.com`). Point your Postman collection's `baseUrl`
   variable at it instead of `localhost:8080`.

**Now that Kafka's in the mix:** Render has no managed Kafka offering (same situation as
MySQL). Your realistic options for deploying everything together:
- **Self-hosted Kafka as a Render private service** — same pattern as the MySQL template,
  but Kafka is heavier to babysit (disk, broker config, no built-in backups). Doable, more
  ops work.
- **A managed Kafka provider** (Upstash Kafka, Confluent Cloud, Redpanda Cloud all have
  free/cheap tiers) — you'd point `KAFKA_BOOTSTRAP_SERVERS` (and possibly SASL credentials
  via a couple more env vars) at them instead of a Render service. Least ops work, and the
  one I'd lean toward for a portfolio/demo deployment.

Either way, the app itself doesn't change — it's all env var configuration
(`KAFKA_BOOTSTRAP_SERVERS`, `DB_HOST`, etc.), so whichever you pick, the Render Web
Service setup from below stays the same.

A couple of things worth knowing before you go live:
- Free-tier Render web services spin down after inactivity — the first request after
  idling takes 30–60s while it wakes back up. Fine for a demo/portfolio project, worth
  upgrading for anything real.
- `ddl-auto: update` (used in both the `local` and `mysql` profiles) is convenient for
  now but not something you'd want in a real production app long-term — worth switching
  to migrations (Flyway/Liquibase) once the schema stabilizes.

## Project layout

```
src/main/java/com/semicolon/restaurant/
  entity/       Branch, MenuItem, Order, OrderItem, OrderStatusUpdate, enums
  repository/   Spring Data JPA repositories
  dto/          Request/response DTOs (validation annotations included)
  service/      Business logic, transactions
  controller/   REST endpoints
  exception/    Global handler + custom exceptions -> consistent JSON errors
```

## Next stages (not yet built, on purpose)

- **Auth module** — register/login/refresh, JWT, BCrypt, `User` entity + RBAC
  (`CUSTOMER`, `KITCHEN_STAFF`, `BRANCH_MANAGER`, `HEAD_OFFICE_ADMIN`)
- **Kafka** — `order-created` / `order-status-updated` events, kitchen queue consumer,
  notification service
- **Analytics** — branch dashboard, head office dashboard, popular items, revenue trends
- Pagination/filtering/sorting on list endpoints, rate limiting, Swagger/OpenAPI docs,
  tests (unit/integration), Dockerfile + CI

Say the word and I'll build the next one on top of this.
