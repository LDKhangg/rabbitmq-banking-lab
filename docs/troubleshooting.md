# Troubleshooting

- `./gradlew test` should stay green.
- `./gradlew labTest` is for checkpoint work.
- If RabbitMQ is unreachable, check `docker compose ps`.
- If a queue is missing, revisit the topology checkpoint.
- If a message duplicates, check event IDs and idempotency.
