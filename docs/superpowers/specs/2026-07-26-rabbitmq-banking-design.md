# RabbitMQ Banking Lab Design

## Goal

Build a Spring Boot learning repo focused on RabbitMQ messaging patterns in a banking transfer domain.

## Architecture

- Gradle Kotlin DSL multi-project monorepo.
- Java 21 and Spring Boot 4.0.3.
- Services: `transfer-service`, `fraud-service`, `ledger-service`, `notification-service`.
- Topic exchange `banking.events` with service-owned queues.
- Event envelope contains `eventId`, `correlationId`, `occurredAt`, `eventType`, `schemaVersion`, and payload.
- Day 1 uses end-to-end RabbitMQ flow.
- Day 2 adds PostgreSQL, idempotent consumers, and transactional outbox.

## Event Flow

1. `transfer-service` accepts `POST /transfers` and emits `transfer.requested`.
2. `fraud-service` emits `transfer.approved` or `transfer.rejected`.
3. `ledger-service` consumes approvals and emits `transfer.completed`.
4. `notification-service` consumes terminal outcomes.
5. `transfer-service` consumes status updates for queryable state.

## Reliability Rules

- Delivery target is at-least-once.
- Duplicate-safe handling is mandatory.
- Each business queue has a DLQ.
- Retry is bounded with backoff.
- Invalid payloads go to DLQ.
- Correlation IDs are logged across services.

## Testing Strategy

- Unit tests for business rules and mapping.
- Integration tests with RabbitMQ Testcontainers.
- PostgreSQL Testcontainers for persistence cases.
- End-to-end smoke tests through Docker Compose.
- Failure drills for redelivery, duplicates, retries, and DLQ.
