# Day 2 Tasks

Branch: `day2-lab`

## 1. Manual Ack

- [ ] Update all Rabbit listeners to accept `Message` + `Channel`.
- [ ] Ack only after service logic succeeds.
- [ ] Do not ack on thrown errors.

Run:

```bash
./gradlew :fraud-service:test :ledger-service:test :notification-service:test :transfer-service:test
```

## 2. Retry + DLQ

- [ ] Add DLQ exchange + DLQ queue per service.
- [ ] Add queue arguments for `x-dead-letter-exchange` and `x-dead-letter-routing-key`.
- [ ] Enable listener retry with a small max attempt count.
- [ ] Verify poison messages land in DLQ.

Run:

```bash
./gradlew :fraud-service:test :ledger-service:test :notification-service:test :transfer-service:test
```

## 3. PostgreSQL Persistence

- [ ] Add JDBC + Flyway + PostgreSQL runtime deps to each stateful service.
- [ ] Add migrations for business tables.
- [ ] Replace in-memory repositories with JDBC implementations.

Run:

```bash
./gradlew :transfer-service:test :fraud-service:test :ledger-service:test :notification-service:test
```

## 4. Idempotent Consumers

- [ ] Add `processed_events` table in each consuming service.
- [ ] Reject duplicate `eventId` before business side effects.
- [ ] Keep processed-event insert and business write in one transaction.

Run:

```bash
./gradlew test
```

## 5. Transactional Outbox

- [ ] Store transfer-created events in an outbox table.
- [ ] Add a scheduler that publishes pending outbox rows.
- [ ] Mark rows published only after successful broker confirmation.

Run:

```bash
./gradlew :transfer-service:test
```
