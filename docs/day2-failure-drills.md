# Day 2 Failure Drills

Use these drills after the implementation is in place.

## Drill 1: Poison Fraud Message

- publish a `transfer.requested` message that always fails fraud handling
- verify retries are bounded
- verify the message ends in `fraud.transfer-requested.dlq.v1`

## Drill 2: Temporary Broker Outage During Transfer Creation

- stop RabbitMQ
- create a transfer
- verify transfer row exists
- verify outbox row exists and is still unpublished
- restore RabbitMQ
- let the dispatcher publish later

## Drill 3: Duplicate Approved Event

- send the same approved event twice
- verify transfer status does not double-apply
- verify ledger still has only the expected two rows

## Drill 4: Duplicate Final Outcome

- send the same final outcome twice
- verify notification storage keeps only one side effect

## What You Should Learn From These Drills

- business success and broker success are different events
- duplicate-safe consumers are mandatory in at-least-once systems
- the outbox pattern protects write-side business data from broker downtime
