# realtime-event-platform

Multi-tenant, event-driven real-time event processing platform — a portfolio
project demonstrating production-grade Spring Boot engineering.

```
                ┌─────────────┐   POST /api/v1/events   ┌──────────────┐
                │  API client │ ───────────────────────▶│  Event API   │
                └─────────────┘  (JWT: tenant = subject)│  (Spring MVC)│
                                                        └──────┬───────┘
                                                               │ persist
                                                               ▼
┌──────────────┐   consume   ┌──────────────┐          ┌──────────────┐
│   Kafka      │ ◀────────── │  Event Proc. │ ────────▶│  PostgreSQL  │
│  (KRaft)     │   publish   │  (listener)  │  update  │  (events)    │
└──────────────┘             └──────────────┘          └──────────────┘
        │ DLT on failure
        ▼
┌──────────────┐
│ events.incoming.DLT
└──────────────┘
```

## What this demonstrates

- **Java 21 + Spring Boot 3** — records, modern Spring idioms
- **Event-driven architecture** — Kafka publish/consume, 3 retries with
  fixed back-off, dead-letter topic, manual offset acknowledgement
- **Multi-tenancy** — tenant id comes from the JWT subject, never from
  client input; every repository query is tenant-scoped
- **Security** — JWT (HS256) authentication, stateless sessions, RBAC-ready
- **PostgreSQL** — Flyway migrations, composite indexes, optimistic locking
  on concurrent status transitions
- **Testing** — unit tests (Mockito), repository tests against real
  PostgreSQL via Testcontainers
- **Observability** — Micrometer counters, Actuator + Prometheus endpoints
- **CI** — GitHub Actions runs the full build on every push/PR

## Quick start

```bash
docker compose up -d          # PostgreSQL 16 + Kafka (KRaft)
./mvnw spring-boot:run        # or: mvn spring-boot:run
```

The API listens on `http://localhost:8080`. Health: `/actuator/health`.

## API

| Method | Endpoint | Description |
| ------ | -------- | ----------- |
| POST | `/api/v1/events` | Ingest an event (202 Accepted) |
| GET | `/api/v1/events/{id}` | Get one event (tenant-scoped) |
| GET | `/api/v1/events?status=&type=&page=&size=` | List events, paginated |
| WS | `/ws/events` | Live event notifications |

Every request needs `Authorization: Bearer <JWT>` where the token subject
is the tenant id. Generate one in tests via `JwtService.generateToken`.

## Decisions

Short architecture decision records live in `docs/adr/` (Kafka as the
event backbone, row-level multi-tenancy, retry + DLT policy).

## Roadmap

- [ ] Business rules per event type in the processor
- [ ] WebSocket handshake authentication
- [ ] Load-test report (throughput / p99 latency)
- [ ] Contract tests for the event API
