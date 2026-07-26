# RabbitMQ Banking Lab

Spring Boot 4 RabbitMQ learning repo.

## Services

- `transfer-service`: REST entrypoint and transfer state.
- `fraud-service`: approves or rejects transfers.
- `ledger-service`: writes debit/credit entries.
- `notification-service`: records terminal outcomes.

## Run

```bash
./gradlew test
```

## Docs

- `docs/architecture.md`
- `docs/labs/day-1-rabbitmq.md`
- `docs/labs/day-2-reliability.md`
