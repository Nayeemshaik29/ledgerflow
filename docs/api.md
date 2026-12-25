# API reference

Everything here is also in the Postman collection in [`../postman`](../postman).
**Status** says whether the endpoint exists in the code today.

## transfer-service (`:7081`) — Built

### `POST /api/transfers`

Request a money transfer. The call returns immediately; the transfer is processed asynchronously through Kafka.

Request body:

```json
{
  "fromAccount": "ACC1001",
  "toAccount": "ACC2002",
  "amount": 500.00
}
```

| Field | Rules |
|---|---|
| `fromAccount` | required, not blank |
| `toAccount` | required, not blank |
| `amount` | required, at least 0.01 |

Responses:

| Status | When | Body |
|---|---|---|
| `202 Accepted` | Request is valid and the event was published | `{ "transferId": "<uuid>", "status": "PENDING" }` |
| `400 Bad Request` | Validation failed | Spring's default error body |

## account-service (`:7082`) — Planned, Day 2

| Method | Path | Purpose |
|---|---|---|
| GET | `/api/accounts/{accountNumber}` | Current balance of an account (`404` if unknown) |

## audit-service (`:7084`) — Planned, Day 5

| Method | Path | Purpose |
|---|---|---|
| GET | `/api/audit/events?transferId=` | Search stored events, optionally by transfer |

## fraud-service (`:7083`) — Planned, Day 6

| Method | Path | Purpose |
|---|---|---|
| GET | `/api/fraud/alerts` | List fraud alerts with their explanations |
| POST | `/api/assistant/ask` | Ask the policy assistant a question (RAG) |

## API gateway (`:7080`) — Planned, Day 4

The gateway will expose the same paths as above on one port and route them to the right service.

> Paths for planned endpoints may still change while I build them.
