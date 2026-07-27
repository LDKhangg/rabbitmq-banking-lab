# Day 1 RabbitMQ Lab

## Goal

Finish a working distributed flow on RabbitMQ before touching PostgreSQL.

## Checklist

1. Read `docs/architecture.md` and identify each routing key.
2. Run `./gradlew test` and make sure the base repo is green.
3. Start RabbitMQ with `docker compose up -d`.
4. Inspect queues and exchange with `scripts/inspect-topology.sh`.
5. Create a transfer with `scripts/create-transfer.sh`.
6. Trace which service should receive each event.
7. Run `./gradlew labTest` and note which learning checks are still missing.

## Questions To Answer Yourself

- Why does the queue belong to the consumer service instead of the publisher?
- What is the difference between `eventId` and `correlationId`?
- Why does `notification-service` subscribe only to terminal outcomes?
- Why should a newly emitted event get a new `eventId`?

## Exit Criteria

- You can explain the full approved path and rejected path.
- You can point to the exact exchange, queues, and routing keys.
- You can run the services with RabbitMQ only.
