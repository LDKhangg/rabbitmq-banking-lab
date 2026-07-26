# RabbitMQ Banking Lab Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build a Spring Boot multi-service RabbitMQ banking lab with reliability patterns and executable tests.

**Architecture:** A Gradle multi-project monorepo hosts four Spring Boot services plus a small event-contracts module. Services communicate only through RabbitMQ topic events, then add PostgreSQL-owned persistence, idempotent consumers, and transactional outbox for production-style delivery guarantees.

**Tech Stack:** Java 21, Spring Boot 4.0.3, Gradle Kotlin DSL, RabbitMQ, PostgreSQL, Flyway, Testcontainers, Docker Compose, JUnit 5.

## Global Constraints

- Repository path is `/home/kane/Dev/rabbitmq-banking-lab`.
- GitHub repository name is `rabbitmq-banking-lab` and it must be public.
- Use RabbitMQ topic exchange `banking.events`.
- Delivery semantics are at-least-once with duplicate-safe handling.
- Do not use REST between services in the transfer workflow.
- Avoid a shared business-domain library; only event contracts may be shared.
- Keep the focus on RabbitMQ learning rather than unrelated platform concerns.

---

## Task Outline

- Bootstrap repository, Gradle structure, docs, and GitHub remote.
- Implement event contracts and queue topology.
- Deliver the day-1 event flow: transfer -> fraud -> ledger -> notification/status.
- Add manual acknowledgments, retry, DLQ, and publisher confirms.
- Add PostgreSQL persistence, idempotent consumers, and transactional outbox.
- Add E2E tests and learning documentation.
