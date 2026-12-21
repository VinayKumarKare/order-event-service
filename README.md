# Order Event Service

A Java backend portfolio project demonstrating reliable event-driven processing with Spring Boot, Apache Kafka, PostgreSQL and Redis.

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
mvn spring-boot:run
```

## Example request
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -H "Idempotency-Key: demo-1" \
  -d '{"customerId":"cust-1","amount":1299.00,"currency":"INR"}'
```
