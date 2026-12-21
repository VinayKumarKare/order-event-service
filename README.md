# Order Event Service

A production-style Java backend portfolio project demonstrating reliable event-driven processing with Spring Boot, Apache Kafka, PostgreSQL and Redis.

## What it demonstrates
- REST API for creating orders with an `Idempotency-Key` header
- PostgreSQL persistence with Spring Data JPA
- Kafka producer for `order-created` events
- Idempotent Kafka consumer using a processed-events table
- Retry with exponential backoff and a dead-letter topic (`order-created.DLT`)
- Redis cache-aside reads for order lookup
- Bean validation and centralized exception handling
- JUnit 5 and Mockito unit tests
- Docker Compose for PostgreSQL, Redis and Kafka

## Architecture
```text
Client -> REST API -> PostgreSQL
                  -> Kafka topic: order-created
                         -> Idempotent consumer -> processed_events table
                         -> Retry / DLT on failure
Client -> GET order -> Redis cache -> PostgreSQL fallback
```

## Run locally
```bash
docker compose up -d
./mvnw spring-boot:run
```

Create an order:
```bash
curl -X POST http://localhost:8080/api/orders \
  -H 'Content-Type: application/json' \
  -H 'Idempotency-Key: demo-1001' \
  -d '{"customerId":"CUST-1","itemCode":"SKU-1","quantity":2,"amount":499.00}'
```
Repeating the same request with the same idempotency key returns the existing order instead of creating a duplicate.

## Key design decisions
- **Idempotency at the API:** unique idempotency key prevents duplicate orders from client retries.
- **Idempotent consumer:** event IDs are stored before side effects are considered complete, so Kafka redelivery does not apply the same event twice.
- **Retry + DLT:** transient failures retry with backoff; poison messages move to a dead-letter topic for inspection and replay.
- **Cache-aside:** Redis accelerates reads while PostgreSQL remains the source of truth.

## Tech stack
Java 17, Spring Boot 3, Spring Web, Spring Data JPA, Spring Kafka, PostgreSQL, Redis, Docker, JUnit 5, Mockito.
