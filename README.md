# RabbitMQ Banking Lab

Hands-on Spring Boot RabbitMQ repo for 2 intensive learning days.

This `main` branch is now a learner starter, not the full final solution.

## What You Will Build

- `transfer-service`: accepts `POST /transfers` and emits `transfer.requested`
- `fraud-service`: consumes requests and emits `transfer.approved` or `transfer.rejected`
- `ledger-service`: consumes approvals, records debit/credit entries, emits `transfer.completed`
- `notification-service`: consumes terminal outcomes and stores human-readable messages
- `event-contracts`: shared event envelope and payload types

## Learning Model

- `./gradlew test`: always expected to stay green
- `./gradlew labTest`: checkpoint-oriented tests and exercises
- Day 1: event contracts, topic topology, publish/consume flow, RabbitMQ inspection
- Day 2: retry, manual ack, DLQ, PostgreSQL, idempotent consumers, transactional outbox

## Important Git Note

This repo previously contained a full public solution at commit `bcfab38`.
The starter branch has been rewritten for learning, but old Git history may still reveal that solution.

Local safety refs were created before the rewrite:

- branch `solution/original-complete`
- tag `solution-original-2026-07-26`

## Quick Start

1. Copy env vars:

```bash
cp .env.example .env
```

2. Start infrastructure:

```bash
docker compose up -d
```

3. Run the default green build:

```bash
./gradlew test
```

4. Open the lab guides:

- `docs/setup.md`
- `docs/checkpoints.md`
- `docs/troubleshooting.md`
- `docs/glossary.md`

## Suggested Commands

```bash
./gradlew :event-contracts:test
./gradlew :transfer-service:test
./gradlew :fraud-service:test
./gradlew :ledger-service:test
./gradlew :notification-service:test
./gradlew labTest
```

## Scripts

- `scripts/create-transfer.sh`
- `scripts/inspect-topology.sh`
- `scripts/publish-duplicate.sh`
- `scripts/publish-poison-message.sh`
