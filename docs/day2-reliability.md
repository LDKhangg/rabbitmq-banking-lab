# Day 2 Reliability

Day 2 starts by making the messaging flow survivable under failure, not just functional under happy-path delivery.

## What Changed

- every listener now runs in manual-ack mode
- each consumer queue keeps dead-letter settings
- listener retry is bounded instead of infinite
- poison-message handling is explicit in `fraud-service`

## Why Manual Ack

Manual ack keeps the success signal close to the real business outcome:

- success path: run business logic, then ack
- failure path: let the exception escape so retry/recovery policy decides what happens next

This avoids acknowledging a message before the local service work has completed.

## Why Keep DLX And DLQ

The DLX/DLQ path keeps failed messages available for inspection instead of looping forever on the main business queue. Each consumer owns:

- one main queue
- one DLQ
- one dead-letter routing key

That ownership stays local to the consumer service because only the consumer knows how to investigate or redrive its failures.

## Why The Fraud Recoverer Republishes To DLX

The fraud poison-message path combines three moving parts:

- manual ack
- listener retry
- dead-letter routing

To keep the exhausted-retry behavior deterministic, the recoverer explicitly republishes the failed message to the service DLX. That preserves the DLQ-centered workflow while avoiding ambiguity about whether the final failed delivery was nacked or only left unacknowledged.

## Runtime Result

After these changes, a poison message should no longer sit on the main fraud queue forever. It is retried a bounded number of times and then moved into the fraud DLQ for later investigation or replay.
