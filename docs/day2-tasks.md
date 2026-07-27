# Day 2 Tasks

Branch: `day2-lab`

This file is your execution map for Day 2. Do not treat it like theory notes.

For each task:

1. Open the listed test file first.
2. Run only the listed command.
3. Make production changes only in the listed files.
4. Stop when that task is green.
5. Then move to the next task.

Rules:

- Delivery target is `at-least-once`, never `exactly-once`.
- Every newly published downstream event must get a fresh `eventId`.
- `correlationId` must stay the same across the whole transfer flow.
- Do not jump ahead and add persistence/outbox code before the earlier red tests ask for it.

## Task Map

| Task | You implement | You start from these tests | You may edit production files under |
| --- | --- | --- | --- |
| 1 | Manual ack in `fraud-service` | `fraud-service/src/test/java/dev/kang/rabbitlab/fraud/messaging/TransferRequestedListenerTest.java` | `fraud-service/src/main/java/dev/kang/rabbitlab/fraud/messaging/`, `fraud-service/src/main/resources/application.yml` |
| 2 | Manual ack in `ledger`, `notification`, `transfer` | `ledger-service/src/test/java/dev/kang/rabbitlab/ledger/messaging/TransferApprovedListenerTest.java`, `notification-service/src/test/java/dev/kang/rabbitlab/notification/messaging/TransferOutcomeListenerTest.java`, `transfer-service/src/test/java/dev/kang/rabbitlab/transfer/messaging/TransferStatusListenerManualAckTest.java` | each service `src/main/java/.../messaging/`, each `application.yml` |
| 3 | DLX/DLQ in `fraud-service` | `fraud-service/src/test/java/dev/kang/rabbitlab/fraud/messaging/FraudMessagingConfigurationTest.java` | `fraud-service/src/main/java/dev/kang/rabbitlab/fraud/messaging/`, `fraud-service/src/main/resources/application.yml` |
| 4 | DLX/DLQ in `ledger`, `notification`, `transfer` | `ledger-service/src/test/java/dev/kang/rabbitlab/ledger/messaging/LedgerMessagingConfigurationTest.java`, `notification-service/src/test/java/dev/kang/rabbitlab/notification/messaging/NotificationMessagingConfigurationTest.java`, `transfer-service/src/test/java/dev/kang/rabbitlab/transfer/messaging/TransferMessagingConfigurationTest.java` | matching `messaging/` packages and `application.yml` files |
| 5 | Real poison-message retry + DLQ flow | `fraud-service/src/test/java/dev/kang/rabbitlab/fraud/messaging/FraudPoisonMessageIntegrationTest.java` | `fraud-service` messaging config + test support files |
| 6 | PostgreSQL in `transfer-service` | `transfer-service/src/test/java/dev/kang/rabbitlab/transfer/infra/TransferPersistenceIntegrationTest.java` | `transfer-service/build.gradle.kts`, `transfer-service/src/main/resources/application.yml`, `transfer-service/src/main/resources/db/migration/`, `transfer-service/src/main/java/dev/kang/rabbitlab/transfer/infra/` |
| 7 | PostgreSQL in `ledger` and `notification` | `ledger-service/src/test/java/dev/kang/rabbitlab/ledger/infra/LedgerPersistenceIntegrationTest.java`, `notification-service/src/test/java/dev/kang/rabbitlab/notification/infra/NotificationPersistenceIntegrationTest.java` | matching service build files, migrations, `infra/`, `application.yml` |
| 8 | Idempotent consumers via `processed_events` | `fraud-service/src/test/java/dev/kang/rabbitlab/fraud/application/FraudAssessmentServiceTest.java`, `ledger-service/src/test/java/dev/kang/rabbitlab/ledger/application/LedgerServiceTest.java`, `notification-service/src/test/java/dev/kang/rabbitlab/notification/application/NotificationServiceTest.java`, `transfer-service/src/test/java/dev/kang/rabbitlab/transfer/messaging/TransferStatusListenerIdempotencyTest.java` | consumer services `application/`, `messaging/`, `infra/`, migrations |
| 9 | Transactional outbox in `transfer-service` | `transfer-service/src/test/java/dev/kang/rabbitlab/transfer/application/TransferOutboxIntegrationTest.java` | `transfer-service/src/main/java/dev/kang/rabbitlab/transfer/application/`, `.../messaging/`, `.../infra/`, migrations, `application.yml`, app class |
| 10 | Publisher confirm and return handling | `transfer-service/src/test/java/dev/kang/rabbitlab/transfer/messaging/TransferOutboxPublisherReliabilityTest.java` | `transfer-service` outbox publisher/dispatcher + config |
| 11 | Broker outage recovery | `transfer-service/src/test/java/dev/kang/rabbitlab/transfer/application/TransferBrokerOutageRecoveryIntegrationTest.java` | `transfer-service` outbox + config |
| 12 | Full Day 2 workflow verification | `transfer-service/src/test/java/dev/kang/rabbitlab/transfer/e2e/Day2WorkflowIntegrationTest.java` | whole repo as needed |

## Task 1: Manual Ack In Fraud

Open first:

- `fraud-service/src/test/java/dev/kang/rabbitlab/fraud/messaging/TransferRequestedListenerTest.java`

Run:

```bash
./gradlew :fraud-service:test --tests 'dev.kang.rabbitlab.fraud.messaging.TransferRequestedListenerTest'
```

You should see red because the listener still has the old method signature.

Production files you may touch:

- `fraud-service/src/main/java/dev/kang/rabbitlab/fraud/messaging/TransferRequestedListener.java`
- `fraud-service/src/main/resources/application.yml`

What you need to implement:

- Listener method must accept `EventEnvelope<TransferRequestedPayload>`, `Message`, and `Channel`.
- Call `service.assess(event)` first.
- Then call `channel.basicAck(deliveryTag, false)`.
- If `service.assess(...)` throws, let the exception escape and do not ack.
- Configure manual ack mode in `application.yml`.

Done when:

- Both listener tests pass.

## Task 2: Manual Ack In The Other Three Listeners

Open first:

- `ledger-service/src/test/java/dev/kang/rabbitlab/ledger/messaging/TransferApprovedListenerTest.java`
- `notification-service/src/test/java/dev/kang/rabbitlab/notification/messaging/TransferOutcomeListenerTest.java`
- `transfer-service/src/test/java/dev/kang/rabbitlab/transfer/messaging/TransferStatusListenerManualAckTest.java`

Run:

```bash
./gradlew :ledger-service:test --tests '*TransferApprovedListenerTest' :notification-service:test --tests '*TransferOutcomeListenerTest' :transfer-service:test --tests '*TransferStatusListenerManualAckTest'
```

Production files you may touch:

- `ledger-service/src/main/java/dev/kang/rabbitlab/ledger/messaging/TransferApprovedListener.java`
- `notification-service/src/main/java/dev/kang/rabbitlab/notification/messaging/TransferOutcomeListener.java`
- `transfer-service/src/main/java/dev/kang/rabbitlab/transfer/messaging/TransferStatusListener.java`
- `ledger-service/src/main/resources/application.yml`
- `notification-service/src/main/resources/application.yml`
- `transfer-service/src/main/resources/application.yml`

What you need to implement:

- Apply the same manual-ack rule as Task 1.
- For `transfer-service`, ack only after the repository update succeeds.
- Do not catch and swallow failures.

Done when:

- All four listener ack tests are green.

## Task 3: DLX And DLQ In Fraud

Open first:

- `fraud-service/src/test/java/dev/kang/rabbitlab/fraud/messaging/FraudMessagingConfigurationTest.java`

Run:

```bash
./gradlew :fraud-service:test --tests 'dev.kang.rabbitlab.fraud.messaging.FraudMessagingConfigurationTest'
```

Production files you may touch:

- `fraud-service/src/main/java/dev/kang/rabbitlab/fraud/messaging/FraudTopology.java`
- `fraud-service/src/main/java/dev/kang/rabbitlab/fraud/messaging/FraudMessagingConfiguration.java`
- `fraud-service/src/main/resources/application.yml`

What you need to implement:

- Declare durable exchange `banking.events`.
- Declare durable DLX `banking.dlx`.
- Main queue must include `x-dead-letter-exchange` and `x-dead-letter-routing-key`.
- Declare fraud DLQ and bind it to the DLX.
- Enable bounded retry in `application.yml`.
- Keep manual ack mode on.

Done when:

- Topology test passes and the queue arguments are correct.

## Task 4: DLX And DLQ In Transfer, Ledger, Notification

Open first:

- `transfer-service/src/test/java/dev/kang/rabbitlab/transfer/messaging/TransferMessagingConfigurationTest.java`
- `ledger-service/src/test/java/dev/kang/rabbitlab/ledger/messaging/LedgerMessagingConfigurationTest.java`
- `notification-service/src/test/java/dev/kang/rabbitlab/notification/messaging/NotificationMessagingConfigurationTest.java`

Run:

```bash
./gradlew :transfer-service:test --tests '*TransferMessagingConfigurationTest' :ledger-service:test --tests '*LedgerMessagingConfigurationTest' :notification-service:test --tests '*NotificationMessagingConfigurationTest'
```

Production files you may touch:

- `transfer-service/src/main/java/dev/kang/rabbitlab/transfer/messaging/TransferTopology.java`
- `transfer-service/src/main/java/dev/kang/rabbitlab/transfer/messaging/TransferMessagingConfiguration.java`
- `transfer-service/src/main/resources/application.yml`
- `ledger-service/src/main/java/dev/kang/rabbitlab/ledger/messaging/LedgerTopology.java`
- `ledger-service/src/main/java/dev/kang/rabbitlab/ledger/messaging/LedgerMessagingConfiguration.java`
- `ledger-service/src/main/resources/application.yml`
- `notification-service/src/main/java/dev/kang/rabbitlab/notification/messaging/NotificationTopology.java`
- `notification-service/src/main/java/dev/kang/rabbitlab/notification/messaging/NotificationMessagingConfiguration.java`
- `notification-service/src/main/resources/application.yml`

What you need to implement:

- Repeat the same dead-letter pattern for each consumer-owned queue.
- `notification-service` must still bind only rejected/completed outcomes, not approved events.

Done when:

- All three topology tests pass.

## Task 5: Poison Message Integration

Open first:

- `fraud-service/src/test/java/dev/kang/rabbitlab/fraud/messaging/FraudPoisonMessageIntegrationTest.java`

Run:

```bash
./gradlew :fraud-service:test --tests 'dev.kang.rabbitlab.fraud.messaging.FraudPoisonMessageIntegrationTest'
```

Production files you may touch:

- `fraud-service/src/main/java/dev/kang/rabbitlab/fraud/messaging/`
- `fraud-service/src/main/resources/application.yml`

What you need to implement:

- With a real RabbitMQ container, a poison message must be retried a bounded number of times.
- After retries are exhausted, the message must appear in the fraud DLQ.
- The main queue must no longer hold that poison message.

Done when:

- The integration test proves retry + DLQ with a real broker.

## Task 6: PostgreSQL In Transfer Service

Open first:

- `transfer-service/src/test/java/dev/kang/rabbitlab/transfer/infra/TransferPersistenceIntegrationTest.java`

Run:

```bash
./gradlew :transfer-service:test --tests 'dev.kang.rabbitlab.transfer.infra.TransferPersistenceIntegrationTest'
```

Production files you may touch:

- `transfer-service/build.gradle.kts`
- `transfer-service/src/main/resources/application.yml`
- `transfer-service/src/main/resources/db/migration/V1__create_transfer_tables.sql`
- `transfer-service/src/main/java/dev/kang/rabbitlab/transfer/infra/`

What you need to implement:

- Add JDBC/Flyway/PostgreSQL runtime support.
- Create a JDBC `TransferRepository` implementation.
- Keep the in-memory repository only as a test helper, not the production bean.
- Persist transfer rows and support status updates.

Done when:

- Saving, loading, and updating transfer status works against PostgreSQL.

## Task 7: PostgreSQL In Ledger And Notification

Open first:

- `ledger-service/src/test/java/dev/kang/rabbitlab/ledger/infra/LedgerPersistenceIntegrationTest.java`
- `notification-service/src/test/java/dev/kang/rabbitlab/notification/infra/NotificationPersistenceIntegrationTest.java`

Run:

```bash
./gradlew :ledger-service:test --tests 'dev.kang.rabbitlab.ledger.infra.LedgerPersistenceIntegrationTest' :notification-service:test --tests 'dev.kang.rabbitlab.notification.infra.NotificationPersistenceIntegrationTest'
```

Production files you may touch:

- `ledger-service/build.gradle.kts`
- `ledger-service/src/main/resources/application.yml`
- `ledger-service/src/main/resources/db/migration/V1__create_ledger_tables.sql`
- `ledger-service/src/main/java/dev/kang/rabbitlab/ledger/infra/`
- `notification-service/build.gradle.kts`
- `notification-service/src/main/resources/application.yml`
- `notification-service/src/main/resources/db/migration/V1__create_notification_tables.sql`
- `notification-service/src/main/java/dev/kang/rabbitlab/notification/infra/`

What you need to implement:

- Persist ledger entries to PostgreSQL.
- Persist notification messages to PostgreSQL.
- Keep in-memory adapters only as test helpers.

Done when:

- Ledger stores two rows for one approved transfer.
- Notification stores one final message row.

## Task 8: Idempotent Consumers With `processed_events`

Open first:

- `fraud-service/src/test/java/dev/kang/rabbitlab/fraud/application/FraudAssessmentServiceTest.java`
- `ledger-service/src/test/java/dev/kang/rabbitlab/ledger/application/LedgerServiceTest.java`
- `notification-service/src/test/java/dev/kang/rabbitlab/notification/application/NotificationServiceTest.java`
- `transfer-service/src/test/java/dev/kang/rabbitlab/transfer/messaging/TransferStatusListenerIdempotencyTest.java`

Run:

```bash
./gradlew :fraud-service:test --tests 'dev.kang.rabbitlab.fraud.application.FraudAssessmentServiceTest' :ledger-service:test --tests 'dev.kang.rabbitlab.ledger.application.LedgerServiceTest' :notification-service:test --tests 'dev.kang.rabbitlab.notification.application.NotificationServiceTest' :transfer-service:test --tests 'dev.kang.rabbitlab.transfer.messaging.TransferStatusListenerIdempotencyTest'
```

Production files you may touch:

- consuming services `application/`, `messaging/`, `infra/`
- migrations adding `processed_events`

What you need to implement:

- Consumers must claim `eventId` before doing the business side effect.
- Duplicate delivery must become a no-op.
- Duplicate delivery must still be acked successfully.
- Claim and local write must be in one local transaction.

Done when:

- Running the same event twice creates only one business side effect.

## Task 9: Transactional Outbox In Transfer Service

Open first:

- `transfer-service/src/test/java/dev/kang/rabbitlab/transfer/application/TransferOutboxIntegrationTest.java`

Run:

```bash
./gradlew :transfer-service:test --tests 'dev.kang.rabbitlab.transfer.application.TransferOutboxIntegrationTest'
```

Production files you may touch:

- `transfer-service/src/main/java/dev/kang/rabbitlab/transfer/application/`
- `transfer-service/src/main/java/dev/kang/rabbitlab/transfer/messaging/`
- `transfer-service/src/main/java/dev/kang/rabbitlab/transfer/infra/`
- `transfer-service/src/main/resources/db/migration/`
- `transfer-service/src/main/resources/application.yml`
- `transfer-service/build.gradle.kts`
- `transfer-service/src/main/java/dev/kang/rabbitlab/transfer/TransferServiceApplication.java`

What you need to implement:

- `TransferApplicationService.create(...)` must write the transfer row and one outbox row atomically.
- Remove direct business-path publish.
- Add a dispatcher that publishes unpublished outbox rows later.

Done when:

- One successful create call leaves one transfer row and one outbox row.
- A failed outbox write does not leave a transfer row behind.

## Task 10: Publisher Confirms And Returns

Open first:

- `transfer-service/src/test/java/dev/kang/rabbitlab/transfer/messaging/TransferOutboxPublisherReliabilityTest.java`

Run:

```bash
./gradlew :transfer-service:test --tests 'dev.kang.rabbitlab.transfer.messaging.TransferOutboxPublisherReliabilityTest'
```

Production files you may touch:

- `transfer-service/src/main/java/dev/kang/rabbitlab/transfer/messaging/TransferOutboxDispatcher.java`
- `transfer-service/src/main/java/dev/kang/rabbitlab/transfer/messaging/TransferMessagingConfiguration.java`
- `transfer-service/src/main/java/dev/kang/rabbitlab/transfer/infra/OutboxEventRepository.java`
- `transfer-service/src/main/java/dev/kang/rabbitlab/transfer/infra/JdbcOutboxEventRepository.java`
- `transfer-service/src/main/resources/application.yml`

What you need to implement:

- Mark outbox rows published only after real publish success.
- Negative confirm or unroutable return must leave the row unpublished.
- The test expects a Spring bean named by class `TransferOutboxDispatcher` with method `publishPendingEvents()`.

Done when:

- Reliability test proves success and failure paths separately.

## Task 11: Broker Outage Recovery

Open first:

- `transfer-service/src/test/java/dev/kang/rabbitlab/transfer/application/TransferBrokerOutageRecoveryIntegrationTest.java`

Run:

```bash
./gradlew :transfer-service:test --tests 'dev.kang.rabbitlab.transfer.application.TransferBrokerOutageRecoveryIntegrationTest'
```

Production files you may touch:

- `transfer-service/src/main/java/dev/kang/rabbitlab/transfer/messaging/TransferOutboxDispatcher.java`
- `transfer-service/src/main/java/dev/kang/rabbitlab/transfer/messaging/TransferMessagingConfiguration.java`
- `transfer-service/src/main/java/dev/kang/rabbitlab/transfer/infra/OutboxEventRepository.java`
- `transfer-service/src/main/java/dev/kang/rabbitlab/transfer/infra/JdbcOutboxEventRepository.java`
- `transfer-service/src/main/resources/application.yml`

What you need to implement:

- Transfer creation must survive temporary broker outage.
- Data must stay in PostgreSQL.
- Dispatcher must publish later after broker recovery.
- The same pending outbox row must remain unpublished after a failed dispatch and become published after a later successful dispatch.

Done when:

- The outage recovery test passes end to end.

## Task 12: Full Workflow Verification

Open first:

- `transfer-service/src/test/java/dev/kang/rabbitlab/transfer/e2e/Day2WorkflowIntegrationTest.java`

Run:

```bash
./gradlew :transfer-service:test --tests 'dev.kang.rabbitlab.transfer.e2e.Day2WorkflowIntegrationTest'
```

Production files you may touch:

- `transfer-service`, `fraud-service`, `ledger-service`, and `notification-service` production files as needed
- especially listeners, messaging configs, JDBC repositories, migrations, processed-event repositories, and outbox dispatcher/config

What you need to implement:

- Approved flow ends with `COMPLETED`, 2 ledger rows, and 1 notification.
- Rejected flow ends with `REJECTED`, 0 ledger rows, and 1 notification.
- Duplicate events do not duplicate side effects.
- Poison messages land in DLQ after bounded retries.
- The E2E test starts all 4 Spring Boot apps in-process, so each service must boot from real RabbitMQ + PostgreSQL properties.

Done when:

- Full Day 2 workflow test is green.

## Command Summary

If you only want the next red task, run one task command at a time from top to bottom.

If you want to see all current Day 2 red tests together later, use:

```bash
./gradlew test
```

Stop at the first failure you cannot explain. That is the exact thing to fix next.
