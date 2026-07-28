# Day 2 Idempotency

At-least-once delivery means the broker may hand the same message to a consumer more than once. Day 2 makes that safe.

## Rule

Each consumer claims `eventId` in `processed_events` before doing its local side effect.

If claim succeeds:

- run the local business write

If claim fails:

- treat the message as a duplicate
- do no additional local work
- still allow the listener to ack it

## Why `eventId` Matters

`eventId` identifies one concrete emitted message.

- one event publication => one `eventId`
- replay of the same message => same `eventId`
- a downstream service emitting a new event => fresh new `eventId`

`correlationId` is different. It tracks the broader transfer workflow and stays constant across the chain.

## Transaction Boundary

Duplicate claim and local write belong in one local transaction. Otherwise the service can remember the message without doing the work, or do the work without remembering the message.
