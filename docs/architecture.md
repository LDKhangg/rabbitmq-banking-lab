# Architecture

This repository is a learning lab for RabbitMQ with Spring Boot 4.0.3.

- `transfer-service` receives REST requests and owns transfer state.
- `fraud-service` decides whether a transfer is approved.
- `ledger-service` writes debit and credit entries after approval.
- `notification-service` reacts to terminal outcomes.
- `event-contracts` contains immutable event payload definitions.

Messages flow through the topic exchange `banking.events`. The system uses PostgreSQL-backed persistence, a transactional outbox in `transfer-service`, and `processed_events` tables for duplicate-safe consumers.
