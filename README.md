# Pharma Serialization

A learning project that models pharmaceutical serialization —
tracking unique serial numbers of medicine packs and their
lifecycle (commissioning, decommissioning, destruction, export),
inspired by EU FMD requirements.

## Current features
- `SerialNumber` record with validation (GTIN, serial, batch, expiry)
- `SerialRegistry` with controlled status transitions
- Unit tests with JUnit 5

## Tech stack
- Java 25
- Maven
- JUnit 5

## Roadmap
- Spring Boot REST API
- PostgreSQL + JPA + Flyway
- Docker & Kubernetes
- Kafka-based event processing

## Build & test
mvn clean verify