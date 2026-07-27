# Architecture

## Target Flow

```text
POST /transfers
  -> transfer.requested
  -> fraud-service
  -> transfer.approved or transfer.rejected
  -> if approved: ledger-service -> transfer.completed
  -> notification-service + transfer-service status updates
```

## Service Ownership

- `transfer-service` owns transfer state and the public REST entrypoint.
- `fraud-service` owns approval rules.
- `ledger-service` owns debit and credit entries.
- `notification-service` owns user-facing outcome messages.
- `event-contracts` owns the wire contract only.

## Learning Stages

- Day 1 runtime is intentionally in-memory.
- Day 2 adds reliability and persistence.
- The semantic target is at-least-once delivery with duplicate-safe consumers.
- Do not chase exactly-once claims.

## Checkpoint Boundaries

- Checkpoint 1: understand `EventEnvelope`, payloads, routing keys.
- Checkpoint 2: inspect and verify queue/exchange bindings.
- Checkpoint 3: complete the direct publish/consume workflow.
- Checkpoint 4: add RabbitMQ-backed integration verification.
- Checkpoint 5: add retry, manual ack, and DLQ.
- Checkpoint 6: add PostgreSQL and idempotent consumers.
- Checkpoint 7: add transactional outbox.
- Checkpoint 8: run failure drills and E2E scenarios.
