# LedgerFlow architecture

The full target picture is in [LedgerFlow_Architecture.png](LedgerFlow_Architecture.png). This page explains it in text and shows what is built today.

## Components

| Component | Role | Status |
|---|---|---|
| transfer-service | Accepts transfer requests over REST, publishes `transfer.requested` | Built |
| account-service | Consumes transfers, debits and credits balances, publishes the result | Planned (Day 2) |
| audit-service | Stores every event and offers a search API | Planned (Day 5) |
| fraud-service | Rules, LLM explanations and a RAG policy assistant | Planned (Day 6) |
| API gateway | Single public entry point, circuit breaker with Resilience4j | Planned (Day 4) |
| Eureka / Config Server / Zipkin | Discovery, central config, tracing | Planned (Days 4-5) |
| Kafka, Postgres + pgvector, Kafka UI | Messaging and storage | Built (Docker Compose) |

## Target flow

```mermaid
flowchart LR
    Client["Client<br/>web page / Postman"] --> GW["API Gateway"]
    GW --> TS["transfer-service"]
    GW --> FS["fraud-service"]
    GW --> AS["audit-service"]

    TS -- "transfer.requested" --> K[("Apache Kafka")]
    K -- "transfer.requested" --> ACC["account-service"]
    ACC -- "transfer.completed / failed" --> K
    K --> FS
    FS -- "fraud.alerts" --> K
    K --> AS

    ACC --> PG[("PostgreSQL<br/>one DB per service")]
    AS --> PG
    FS --> VEC[("pgvector")]
    FS --> LLM["Ollama LLM"]
```

## What happens when you create a transfer (today)

```mermaid
sequenceDiagram
    participant C as Client
    participant T as transfer-service
    participant K as Kafka
    C->>T: POST /api/transfers
    T->>T: validate request
    T->>K: publish transfer.requested (key = fromAccount)
    T-->>C: 202 Accepted + transferId (PENDING)
```

## Topics

| Topic | Producer | Consumers | Status |
|---|---|---|---|
| `transfer.requested` | transfer-service | account-service | Built (producer side) |
| `transfer.completed` | account-service | fraud-service, audit-service | Planned |
| `transfer.failed` | account-service | audit-service | Planned |
| `fraud.alerts` | fraud-service | audit-service | Planned |
| `transfer.requested.dlq` | consumers on repeated failure | audit-service | Planned |

`transfer.requested` has 3 partitions and events are keyed by `fromAccount`.

## Reliability plan

1. **Idempotent consumers**: remember processed event IDs so a redelivered message is skipped.
2. **Retry with backoff**, then a **dead-letter topic** for messages that keep failing.
3. **Outbox pattern**: save the event in the same database transaction as the state change, and publish it from a background job.
4. **Circuit breaker** (Resilience4j) around calls to the LLM and between services.
