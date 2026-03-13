# Calculator API — WIT Technical Challenge

A Simple RESTful calculator API built with **Spring Boot**, **Apache Kafka**, and **Maven multi-module** architecture.

## Architecture

![architecture image](img.png)

### Modules

| Module       | Responsibility                                              |
|--------------|-------------------------------------------------------------|
| `rest`       | Exposes HTTP endpoints, sends requests to Kafka, awaits reply |
| `calculator` | Consumes Kafka requests, executes arithmetic, sends reply   |

---

## Prerequisites

- Java 17+
- Maven 3.9+
- Docker & Docker Compose

---

## Build

```bash
# From the root of the project
mvn clean package
```

---

## Run with Docker Compose

```bash
# Build and start all services (Kafka + rest + calculator)
docker-compose up --build

# Run in background
docker-compose up --build -d

# Stop everything
docker-compose down
```

---

## Run locally (development)

Start Kafka first:

```bash
docker run -d --name kafka \
  -p 9092:9092 \
  --restart unless-stopped \
  -v kafka_data:/var/lib/kafka/data \
  -e KAFKA_NODE_ID=1 \
  -e KAFKA_PROCESS_ROLES=broker,controller \
  -e KAFKA_LISTENERS=PLAINTEXT://0.0.0.0:9092,CONTROLLER://0.0.0.0:9093 \
  -e KAFKA_ADVERTISED_LISTENERS=PLAINTEXT://localhost:9092 \
  -e KAFKA_CONTROLLER_QUORUM_VOTERS=1@localhost:9093 \
  -e KAFKA_LISTENER_SECURITY_PROTOCOL_MAP=PLAINTEXT:PLAINTEXT,CONTROLLER:PLAINTEXT \
  -e KAFKA_CONTROLLER_LISTENER_NAMES=CONTROLLER \
  -e KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR=1 \
  -e KAFKA_TRANSACTION_STATE_LOG_REPLICATION_FACTOR=1 \
  apache/kafka:4.2.0
```

Override bootstrap server in each module's `application.properties`:

```properties
spring.kafka.bootstrap-servers=localhost:9092
```

Then run each module from IntelliJ or:

```bash
cd calculator && mvn spring-boot:run &
cd rest      && mvn spring-boot:run
```

---

## API Reference

All operations accept query parameters `a` and `b` (arbitrary precision decimals).

| Method | Endpoint          | Description        |
|--------|-------------------|--------------------|
| GET    | `/sum`            | a + b              |
| GET    | `/subtraction`    | a - b              |
| GET    | `/multiplication` | a * b              |
| GET    | `/division`       | a / b              |


## API Testing

To test the endpoints, you can import the following Postman collection:

[Download Postman Collection](./Calculator-api.postman_collection.json)

### Example Requests

```bash
# Sum
curl "http://localhost:8080/sum?a=1&b=2"

# Subtraction
curl "http://localhost:8080/subtraction?a=10&b=3"

# Multiplication
curl "http://localhost:8080/multiplication?a=4&b=5"

# Division
curl "http://localhost:8080/division?a=10&b=2"

```

### Example Response

```json
{
  "result": 3
}
```

### Error Response

```json
{
  "error": "Division by zero is not allowed"
}
```

---

## Bonus Features Implemented

### ✅ SLF4J + Logback (file appender)
- Both modules use SLF4J with Logback configured.
- Log files: `logs/rest.log` and `logs/calculator.log` with daily rolling.

### ✅ Unique Request Identifiers
- Every HTTP request gets a unique UUID via `RequestIdFilter`.
- Returned to the client via `X-Request-ID` response header.
- Clients may also supply their own `X-Request-ID` header.

### ✅ MDC Propagation
- The `requestId` is stored in MDC on every request.
- It is propagated via Kafka message headers to the calculator module.
- Every log line includes `[requestId=...]` for full traceability across modules.

---

## Running Tests

```bash
mvn test
```

---

## Kafka Topics

| Topic                  | Direction            |
|------------------------|----------------------|
| `calculator.request`   | REST → Calculator    |
| `calculator.reply`     | Calculator → REST    |

---

## Tech Stack

- Java 17
- Spring Boot 3.2
- Apache Kafka (KRaft mode, no Zookeeper)
- Maven (multi-module)
- Logback (SLF4J implementation)
- Lombok
- Docker / Docker Compose
- JUnit 5 + Mockito