# Day 2 Reliability Lab

## Goal

Upgrade the Day 1 flow into a duplicate-safe, failure-aware system.

## Sequence

1. Add manual acknowledgements to listeners.
2. Add retry and dead-letter queues.
3. Add PostgreSQL-backed repositories.
4. Add `processed_events` for idempotent consumers.
5. Replace direct publication in `transfer-service` with a transactional outbox.
6. Verify behavior when RabbitMQ is down.

## Exit Criteria

- Poison messages end up in the right DLQ.
- Duplicate deliveries do not duplicate side effects.
- A transfer can survive a broker outage through the outbox.
- You can explain why this is still at-least-once delivery.
