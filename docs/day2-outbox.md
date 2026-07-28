# Day 2 Outbox

The transactional outbox is the key Day 2 reliability pattern in `transfer-service`.

## Problem It Solves

Without an outbox, the transfer request path has two independent side effects:

1. save transfer state locally
2. publish `transfer.requested`

If the database succeeds but RabbitMQ is down, the workflow can be lost.

## Pattern Used Here

`TransferApplicationService.create(...)` now writes:

- one `transfers` row
- one `outbox_events` row

inside the same local transaction.

Later, `TransferOutboxDispatcher` reads unpublished rows and sends them to RabbitMQ.

## Why The Dispatcher Is Separate

Separating dispatch from the REST write path gives two benefits:

- the user-facing call only depends on PostgreSQL
- retries happen in the background without duplicating the transfer row

## Publication State

An outbox row has two states in this repo:

- unpublished: `published_at is null`
- published: `published_at is not null`

If a send attempt fails, the row stays unpublished and can be retried later.
