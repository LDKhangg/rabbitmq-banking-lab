# Day 2 Implementation Walkthrough

Branch: `day2-lab`

This walkthrough matches the current agreement for Day 2:

- implement production code directly
- do not rely on writing or running tests while building
- use the existing tests only as requirement references
- read the supporting docs in `docs/day2-*.md` when a step feels too abstract

## Global Rules

- Delivery guarantee is `at-least-once`, never `exactly-once`.
- Every newly emitted downstream event must get a fresh `eventId`.
- `correlationId` must stay the same for the whole transfer flow.
- Consumer-owned queues, DLQs, and dead-letter routing keys stay local to each service.
- Database work and duplicate-claim work must happen in one local transaction.
- The transfer request publish path must not depend on RabbitMQ being up at request time.

## Day 2 File Map

### Transfer service

- `transfer-service/src/main/java/dev/kang/rabbitlab/transfer/application/TransferApplicationService.java`
- `transfer-service/src/main/java/dev/kang/rabbitlab/transfer/messaging/TransferMessagingConfiguration.java`
- `transfer-service/src/main/java/dev/kang/rabbitlab/transfer/messaging/TransferOutboxDispatcher.java`
- `transfer-service/src/main/java/dev/kang/rabbitlab/transfer/messaging/TransferStatusListener.java`
- `transfer-service/src/main/java/dev/kang/rabbitlab/transfer/infra/`
- `transfer-service/src/main/resources/application.yml`
- `transfer-service/src/main/resources/db/migration/V1__create_transfer_tables.sql`

### Fraud service

- `fraud-service/src/main/java/dev/kang/rabbitlab/fraud/application/FraudAssessmentService.java`
- `fraud-service/src/main/java/dev/kang/rabbitlab/fraud/messaging/FraudMessagingConfiguration.java`
- `fraud-service/src/main/java/dev/kang/rabbitlab/fraud/messaging/TransferRequestedListener.java`
- `fraud-service/src/main/java/dev/kang/rabbitlab/fraud/infra/`
- `fraud-service/src/main/resources/application.yml`
- `fraud-service/src/main/resources/db/migration/V1__create_fraud_tables.sql`

### Ledger service

- `ledger-service/src/main/java/dev/kang/rabbitlab/ledger/application/LedgerService.java`
- `ledger-service/src/main/java/dev/kang/rabbitlab/ledger/messaging/LedgerMessagingConfiguration.java`
- `ledger-service/src/main/java/dev/kang/rabbitlab/ledger/messaging/TransferApprovedListener.java`
- `ledger-service/src/main/java/dev/kang/rabbitlab/ledger/infra/`
- `ledger-service/src/main/resources/application.yml`
- `ledger-service/src/main/resources/db/migration/V1__create_ledger_tables.sql`

### Notification service

- `notification-service/src/main/java/dev/kang/rabbitlab/notification/application/NotificationService.java`
- `notification-service/src/main/java/dev/kang/rabbitlab/notification/messaging/NotificationMessagingConfiguration.java`
- `notification-service/src/main/java/dev/kang/rabbitlab/notification/messaging/TransferOutcomeListener.java`
- `notification-service/src/main/java/dev/kang/rabbitlab/notification/infra/`
- `notification-service/src/main/resources/application.yml`
- `notification-service/src/main/resources/db/migration/V1__create_notification_tables.sql`

## Task 5: Poison Message Retry And DLQ

Goal:

- keep manual ack on the listener
- retry a poison message a bounded number of times
- move the failed message into the fraud DLQ
- leave the main queue empty afterwards

What you implement:

- keep the business listener simple: call `service.assess(event)`, then ack on success
- keep retry and `default-requeue-rejected: false` in `fraud-service/src/main/resources/application.yml`
- define a recoverer in `FraudMessagingConfiguration` that sends the exhausted message to the fraud DLX using the fraud dead-letter routing key

Why it is implemented this way:

- broker-side DLQ routing is still modeled by the queue arguments and DLX bindings
- the explicit recoverer makes the poison-message path deterministic even with manual ack and Spring listener retry in the same flow

Done means:

- business failures do not get swallowed
- the exhausted message is no longer left on the main queue
- the dead-letter copy lands in `fraud.transfer-requested.dlq.v1`

## Task 6: PostgreSQL In Transfer Service

Goal:

- replace the runtime in-memory transfer store with PostgreSQL
- prepare the service for transactional outbox and processed-event tracking

What you implement:

- add JDBC, Flyway, and PostgreSQL runtime dependencies in `transfer-service/build.gradle.kts`
- add datasource properties in `transfer-service/src/main/resources/application.yml`
- create `processed_events`, `transfers`, and `outbox_events` in `V1__create_transfer_tables.sql`
- add `JdbcTransferRepository`, `JdbcProcessedEventRepository`, `OutboxEvent`, `OutboxEventRepository`, and `JdbcOutboxEventRepository`
- keep `InMemoryTransferRepository` only as a manual/unit helper, not the Spring production bean

Why it is implemented this way:

- transfer-service owns the write-side entry point for the workflow
- it needs a local durable store for transfer state and outbox state before RabbitMQ delivery is guaranteed

Done means:

- transfer rows can be inserted and updated in PostgreSQL
- processed event IDs can be claimed once
- outbox rows can be stored and later marked published

## Task 7: PostgreSQL In Ledger And Notification

Goal:

- replace runtime in-memory side-effect stores with PostgreSQL

What you implement:

- add JDBC, Flyway, and PostgreSQL runtime dependencies to both module build files
- add datasource properties to both `application.yml` files
- add `processed_events` + `ledger_entries` migration in ledger
- add `processed_events` + `notifications` migration in notification
- add `JdbcLedgerRepository`, `JdbcProcessedEventRepository`, `JdbcNotificationInbox`, and `JdbcProcessedEventRepository`
- keep the in-memory implementations only as manual/unit helpers

Why it is implemented this way:

- Day 2 is about durable local side effects, not just message passing
- ledger and notification need durable side-effect stores before duplicate delivery can be handled correctly

Done means:

- ledger writes debit and credit rows to PostgreSQL
- notification writes final message rows to PostgreSQL

## Task 8: Idempotent Consumers With `processed_events`

Goal:

- duplicate deliveries become no-op side effects

What you implement:

- each consuming service gets a `ProcessedEventRepository`
- the business handler claims `eventId` before local work
- if claim fails, return immediately and let the listener ack the duplicate
- wrap claim + local state change in one local transaction

Where this applies:

- `FraudAssessmentService.assess(...)`
- `LedgerService.handle(...)`
- `NotificationService.handle(...)`
- transfer status update handling before status changes are written

Why it is implemented this way:

- the broker may deliver the same message again
- the system target is duplicate-safe at-least-once delivery, not exactly-once delivery

Done means:

- the same input event cannot create duplicate business side effects
- downstream services still ack duplicates successfully

## Task 9: Transactional Outbox In Transfer Service

Goal:

- decouple transfer creation from broker availability

What you implement:

- `TransferApplicationService.create(...)` becomes transactional
- it saves the transfer row and writes one outbox row in the same local transaction
- `TransferRequestedPublisher` no longer publishes directly to RabbitMQ in the request path
- `TransferMessagingConfiguration` instead maps that publisher port to `OutboxEventRepository.save(...)`
- `TransferServiceApplication` enables scheduling
- add a top-level `TransferOutboxDispatcher` bean in `transfer-service/.../messaging/`

Why it is implemented this way:

- if RabbitMQ is down during the REST call, the transfer should still be accepted and stored
- the broker interaction is retried later by the dispatcher instead of breaking the user-facing write

Done means:

- one create call stores one transfer row and one outbox row atomically
- direct business-path `RabbitTemplate.convertAndSend(...)` is gone from the transfer request flow

## Task 10: Publisher Reliability

Goal:

- do not treat “send was attempted” as “publication is durably done”

What you implement:

- the dispatcher sends one unpublished outbox row at a time
- it marks the row published only after the send path returns successfully
- if send throws, the row stays unpublished and can be retried later
- keep `mandatory`, publisher confirms, and publisher returns enabled in `application.yml`

Important note:

- the current implementation still models success as “the broker call completed without exception”
- this is enough for the current branch shape and keeps the outbox state machine simple
- if you later want stronger publish confirmation semantics, evolve the dispatcher rather than the request path

Done means:

- successful send advances outbox state to published
- failed send leaves the same row pending

## Task 11: Broker Outage Recovery

Goal:

- preserve transfer data through broker downtime and publish later

What you implement:

- keep unpublished outbox rows when dispatch fails
- rerun the dispatcher later and allow it to publish the same row once the broker is available again
- do not create a new transfer row for the retry path

Why it is implemented this way:

- transfer acceptance is a local database concern
- message delivery is an asynchronous reliability concern

Done means:

- temporary broker failure does not lose the transfer or its pending event
- the same outbox row can move from pending to published on a later dispatcher run

## Task 12: Full Workflow Readiness

Goal:

- make the four services boot from real RabbitMQ and PostgreSQL properties and cooperate end to end

What you implement:

- all four services must boot with datasource properties supplied externally
- approved flow must reach `COMPLETED`, create exactly two ledger rows, and emit exactly one final notification
- rejected flow must reach `REJECTED`, create zero ledger rows, and emit exactly one final notification
- duplicate deliveries must not duplicate ledger or notification side effects

Why it is implemented this way:

- Day 2 is where the repo stops being a local pub/sub demo and becomes a duplicate-safe, durable messaging workflow

## Recommended Reading Order

1. `docs/day2-reliability.md`
2. `docs/day2-persistence.md`
3. `docs/day2-idempotency.md`
4. `docs/day2-outbox.md`
5. `docs/day2-failure-drills.md`

That order matches the code changes and keeps the mental model incremental.
