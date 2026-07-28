# Day 2 Persistence

Day 1 used in-memory adapters so the message flow was easy to learn. Day 2 replaces the runtime adapters with PostgreSQL-backed repositories.

## Services That Now Persist Local State

- `transfer-service`
  - transfers
  - processed event IDs
  - outbox rows
- `fraud-service`
  - processed event IDs
- `ledger-service`
  - ledger entries
  - processed event IDs
- `notification-service`
  - notification rows
  - processed event IDs

## Why Each Service Owns Its Own Database Schema

This repo models the microservice rule that each service owns its local state. That keeps the messaging workflow realistic:

- transfer-service owns request intake and workflow status
- fraud-service owns duplicate suppression for request assessment
- ledger-service owns accounting side effects
- notification-service owns user-facing final message records

## Why Flyway Is Added Now

Day 2 introduces schema-managed state. Flyway keeps each service bootable from a clean database without manual SQL setup.

## Why In-Memory Adapters Still Exist

The in-memory repositories and inbox stay in the codebase as lightweight helpers for small direct construction and lab examples. They are no longer the production Spring beans.
