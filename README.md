# LedgerFlow

An event-driven banking platform built with **Java 21, Spring Boot and Apache Kafka**. Money transfers move through small microservices as events, with fraud detection and an AI policy assistant planned on top.

> **Status: work in progress (Day 1 of a 7-day build).** The infrastructure and the first service (`transfer-service`) work end to end. The rest is on the roadmap below. I'm building this in public and I'll keep this README honest about what exists.

![LedgerFlow architecture](docs/LedgerFlow_Architecture.png)

*Target architecture. Only `transfer-service` and the local infrastructure are built so far.*

## Why I'm building this

I wanted a project that looks like real backend work, not another CRUD app. Banking is a good fit for events: a transfer is a chain of things that can fail halfway (debit done, credit not done), so I get to deal with ordering, duplicates, retries and auditing for real.

## What I'm using

| Area | Tools |
|---|---|
| Language / framework | Java 21, Spring Boot 4.x, Spring Web, Spring Validation |
| Messaging | Apache Kafka (KRaft mode, no Zookeeper), Spring for Apache Kafka |
| Data | PostgreSQL 16 with pgvector (one database per service) |
| AI (planned) | Spring AI, Ollama (local LLM), RAG over bank policy documents |
| Platform (planned) | Spring Cloud Gateway, Resilience4j, Eureka, Config Server, Zipkin |
| Tooling | Docker Compose, Kafka UI, Maven, Postman |

## What works today

- Local infrastructure with one command: Kafka, Postgres (with pgvector) and Kafka UI.
- `transfer-service`: `POST /api/transfers` validates the request, answers **202 Accepted** and publishes a `transfer.requested` event to Kafka.
- Events are keyed by `fromAccount`, so all events of one account land in the same partition and stay in order.
- Producer is idempotent and uses `acks=all`.

## Roadmap

| Day | Goal | Status |
|---|---|---|
| 1 | Docker Compose infra + `transfer-service` publishing events | Done |
| 2 | `account-service` consumes transfers, updates balances, emits completed/failed | Planned |
| 3 | Idempotent consumers, retry + dead-letter topic, outbox pattern | Planned |
| 4 | Eureka, Config Server and API Gateway | Planned |
| 5 | `audit-service`, Zipkin tracing, Resilience4j | Planned |
| 6 | `fraud-service`: rules, LLM explanations, RAG assistant | Planned |
| 7 | Free deployment, CI, final docs | Planned |

## Run it locally

You need **Java 21** and **Docker Desktop**.

```bash
# 1. Start Kafka, Postgres and Kafka UI
cd infra
docker compose up -d

# 2. Start transfer-service
cd ../transfer-service
./mvnw spring-boot:run
```

Then send a transfer:

```bash
curl -X POST http://localhost:7081/api/transfers \
  -H "Content-Type: application/json" \
  -d '{"fromAccount":"ACC1001","toAccount":"ACC2002","amount":500.00}'
```

Expected response (`202 Accepted`):

```json
{ "transferId": "2ee79e47-24b2-4aaa-ba5a-6cddd779a011", "status": "PENDING" }
```

Open Kafka UI at http://localhost:9080 and look at **Topics → transfer.requested → Messages** to see the event.

Prefer Postman? Import the files in [`postman/`](postman) (collection and local environment).

### Ports

I picked unusual ports on purpose so LedgerFlow doesn't clash with other things running on my machine.

| What | Port |
|---|---|
| Kafka (host) | 9094 |
| Kafka UI | 9080 |
| Postgres | 5442 |
| transfer-service | 7081 |
| account / fraud / audit (planned) | 7082 / 7083 / 7084 |
| API gateway (planned) | 7080 |
| Eureka / Config Server (planned) | 7761 / 7888 |

The database user and password in `docker-compose.yml` (`bank` / `bank`) are for local development only.

## Project layout

```text
LedgerFlow/
├── docs/              architecture diagram, architecture notes, API reference
├── infra/             docker-compose.yml, init.sql (one database per service)
├── postman/           Postman collection + local environment
└── transfer-service/  Spring Boot service that accepts transfers and publishes events
```

More detail: [docs/architecture.md](docs/architecture.md) and [docs/api.md](docs/api.md).

## Design notes

- **Why 202 and not 200?** The transfer is only requested at this point. The money moves later, when other services react to the event.
- **Why key by `fromAccount`?** Kafka only guarantees order inside one partition. Using the source account as the key keeps one account's events in order.
- **Delivery is at-least-once**, so consumers can see the same event twice. Day 3 adds idempotency so a duplicate never debits an account twice.

## Zero-cost deployment plan

The goal is a public demo that costs nothing: one free always-on VM running the whole Docker Compose stack, plus a static page on GitHub Pages. If a free VM isn't available, the fallback is the one-command local setup above plus a recorded demo.

## Author

Built by [Shaik Nayeem Basha](https://github.com/Nayeemshaik29).
