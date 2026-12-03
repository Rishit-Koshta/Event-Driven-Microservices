# Event-Driven E-Commerce Platform

[![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk&logoColor=white)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.0-brightgreen?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Spring Cloud](https://img.shields.io/badge/Spring%20Cloud-2025.1.2-brightgreen?logo=spring&logoColor=white)](https://spring.io/projects/spring-cloud)
[![Kafka](https://img.shields.io/badge/Apache%20Kafka-3.x-black?logo=apachekafka&logoColor=white)](https://kafka.apache.org/)
[![React](https://img.shields.io/badge/React-18-61DAFB?logo=react&logoColor=black)](https://react.dev/)
[![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?logo=docker&logoColor=white)](https://docs.docker.com/compose/)

A distributed e-commerce system built with Spring Boot microservices, Apache Kafka event streaming, Spring Cloud infrastructure, React, and Tailwind CSS.

The platform demonstrates an order saga that coordinates payment, inventory, and notifications while keeping services independently deployable and communicating asynchronously.

## Table of Contents

- [Architecture](#architecture)
- [Microservices](#microservices)
- [Order Workflow](#order-workflow)
- [Kafka Reliability](#kafka-reliability)
- [Technology Stack](#technology-stack)
- [Project Structure](#project-structure)
- [Prerequisites](#prerequisites)
- [Quick Start](#quick-start)
- [Running the Services](#running-the-services)
- [REST API](#rest-api)
- [Infrastructure URLs](#infrastructure-urls)
- [Testing](#testing)
- [Configuration](#configuration)
- [Roadmap](#roadmap)
- [Author](#author)
- [License](#license)

## Architecture

```mermaid
flowchart LR
    UI[React + Vite]
    GW[API Gateway]
    EUR[Eureka Discovery]
    CFG[Config Server]
    USR[User Service]
    ORD[Order Service]
    INV[Inventory Service]
    PAY[Payment Service]
    NOT[Notification Service]
    KAFKA[(Apache Kafka)]
    DB[(MySQL)]
    ZIP[Zipkin]

    UI --> GW
    GW --> EUR
    EUR -. discovers .-> USR
    EUR -. discovers .-> ORD
    EUR -. discovers .-> INV
    EUR -. discovers .-> PAY
    EUR -. discovers .-> NOT
    CFG -. configuration .-> GW
    CFG -. configuration .-> USR
    CFG -. configuration .-> ORD
    CFG -. configuration .-> INV
    CFG -. configuration .-> PAY
    CFG -. configuration .-> NOT

    ORD -->|order-created| KAFKA
    KAFKA --> PAY
    PAY -->|order-status / payment events| KAFKA
    KAFKA --> INV
    INV -->|reservation status| KAFKA
    KAFKA --> ORD
    KAFKA --> NOT
    USR --- DB
    ORD --- DB
    INV --- DB
    PAY --- DB
    GW -. tracing .-> ZIP
    ORD -. tracing .-> ZIP
    PAY -. tracing .-> ZIP
```

## Microservices

| Service | Responsibility |
|---|---|
| `API_GATEWAY` | Single HTTP entry point and route forwarding for the frontend |
| `DISCOVERY_SERVER` | Eureka service registry |
| `CONFIG_SERVER` | Externalized configuration from a Git-backed config repository |
| `COMMON_EVENTS` | Shared Kafka event models used across services |
| `USER_SERVICE` | User creation and lookup |
| `ORDER_SERVICE` | Order creation, order queries, outbox publishing, and saga coordination |
| `INVENTORY_SERVICE` | Stock management and reservation lifecycle |
| `PAYMENT_SERVICE` | Payment processing, refunds, retry/DLT handling, and replay operations |
| `NOTIFICATION_SERVICE` | Consumes payment completion events for notification processing |

## Order Workflow

```mermaid
sequenceDiagram
    actor Client
    participant Gateway as API Gateway
    participant Order as Order Service
    participant Kafka
    participant Payment as Payment Service
    participant Inventory as Inventory Service
    participant Notification as Notification Service

    Client->>Gateway: POST /orders
    Gateway->>Order: Create order
    Order->>Kafka: Publish order-created
    Kafka->>Payment: Consume order-created
    Payment->>Kafka: Publish payment-completed or payment-failed
    Kafka->>Inventory: Reserve stock or compensate
    Inventory->>Kafka: Publish order-confirmed or order-status
    Kafka->>Order: Update order status
    Kafka->>Notification: Consume payment-completed
```

The Order Service uses an outbox table and publisher so an order event is not lost merely because Kafka is temporarily unavailable. Shared event contracts live in `COMMON_EVENTS`.

## Kafka Reliability

- Payment consumption has manual offset acknowledgment with record-level commits.
- `order-created` processing supports retries with four total attempts and 1-second, 2-second, and 4-second delays.
- Deserialization or invalid-data failures skip the retry chain and are identified as poison records.
- Exhausted failures are routed to `order-created.DLT`.
- The payment service exposes replay and consumer-lag monitoring endpoints.
- Processed event IDs provide event-level deduplication after redelivery or restart.
- Inventory reservations use conditional stock decrements and optimistic locking to prevent overselling.
- Expired reservations are released by a scheduled process.

## Technology Stack

### Backend

- Java 21
- Spring Boot
- Spring Cloud Gateway
- Spring Cloud Config
- Netflix Eureka
- Spring for Apache Kafka
- Spring Data JPA
- Maven
- MySQL
- Zipkin tracing

### Frontend

- React 18
- Vite 5
- Tailwind CSS 3
- React Router
- Lucide React

### Infrastructure

- Apache Kafka
- Docker Compose
- Zipkin

## Project Structure

```text
Event-Driven-Microservices/
├── Backend/
│   ├── API_GATEWAY/
│   ├── COMMON_EVENTS/
│   ├── CONFIG_SERVER/
│   ├── DISCOVERY_SERVER/
│   ├── INVENTORY_SERVICE/
│   ├── NOTIFICATION_SERVICE/
│   ├── ORDER_SERVICE/
│   ├── PAYMENT_SERVICE/
│   └── USER_SERVICE/
├── Frontend/
│   ├── src/
│   │   ├── components/
│   │   ├── layouts/
│   │   ├── pages/
│   │   └── services/
│   ├── package.json
│   └── vite.config.js
├── docker-compose.yml
└── README.md
```

## Prerequisites

- Java 21
- Maven 3.9+ or the included Maven Wrapper
- Node.js 18+ and npm
- Docker with Docker Compose
- MySQL access for service databases
- Network access to the external Spring Cloud Config repository

The Config Server loads configuration from:

```text
https://github.com/Rishit-Koshta/E-commerce-config
```

## Quick Start

```powershell
# Start Kafka and Zipkin
docker compose up -d

# Start the frontend
cd Frontend
npm install
npm run dev
```

Then start the Spring services in this order:

1. Config Server
2. Discovery Server
3. API Gateway
4. User, Inventory, Order, Payment, and Notification services

## Running the Services

Start each Spring service from its module directory.

```powershell
cd Backend\CONFIG_SERVER
.\mvnw.cmd spring-boot:run
```

Repeat the command with each module:

- `DISCOVERY_SERVER`
- `API_GATEWAY`
- `USER_SERVICE`
- `INVENTORY_SERVICE`
- `ORDER_SERVICE`
- `PAYMENT_SERVICE`
- `NOTIFICATION_SERVICE`

Run the frontend separately:

```powershell
cd Frontend
npm install
npm run dev
```

The frontend uses `http://localhost:8080` as its gateway URL.

### Docker Infrastructure

```powershell
docker compose up -d
docker compose ps
docker compose logs -f
docker compose down
```

## REST API

All gateway routes are assumed to be available through `http://localhost:8080`.

| Method | Path | Description |
|---|---|---|
| `POST` | `/users` | Create a user |
| `GET` | `/users` | List users |
| `GET` | `/users/{id}` | Get a user |
| `POST` | `/inventory` | Add inventory |
| `GET` | `/inventory` | List inventory |
| `GET` | `/inventory/{productId}` | Get inventory |
| `PUT` | `/inventory/{productId}` | Update inventory |
| `POST` | `/orders` | Create an order |
| `GET` | `/orders` | List orders |
| `GET` | `/orders/{id}` | Get an order |
| `GET` | `/internal/kafka/consumer-lag` | Get payment consumer lag |
| `POST` | `/internal/kafka/order-created/replay` | Replay an order-created event |

Example: create an order through the gateway.

```bash
curl -X POST http://localhost:8080/orders \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "productId": 1001,
    "amount": 2999.00
  }'
```

The replay endpoint expects an `OrderCreateEvent` JSON body. Kafka acknowledges the replay publish before the endpoint returns `202 Accepted`.

## Infrastructure URLs

| Component | URL |
|---|---|
| React frontend | `http://localhost:5173` |
| API Gateway | `http://localhost:8080` |
| Eureka dashboard | `http://localhost:8761` |
| Config Server | `http://localhost:8888` |
| Zipkin | `http://localhost:9411` |
| Kafka broker | `localhost:9092` |

## Testing

Run tests for an individual Maven module:

```powershell
cd Backend\ORDER_SERVICE
.\mvnw.cmd test
```

The repository includes tests for:

- Order saga coordination
- Inventory concurrency and reservations
- Kafka consumer retry behavior
- Kafka replay and consumer operations
- Payment refund handling
- Spring application context startup

Run the frontend production build:

```powershell
cd Frontend
npm run build
```

## Configuration

Most service ports and database settings are supplied by the Git-backed Spring Config Server. At minimum, ensure the Config Server can reach:

- Eureka at `http://localhost:8761`
- MySQL instances configured in the external config repository
- Kafka at `localhost:9092`

Kafka can be overridden for the Payment Service with:

```powershell
$env:KAFKA_BOOTSTRAP_SERVERS="localhost:9092"
```

## Roadmap

- [ ] JWT and Spring Security
- [ ] Transactional outbox for every event producer
- [ ] Redis caching
- [ ] Resilience4j circuit breakers
- [ ] API Gateway rate limiting
- [ ] Prometheus and Grafana metrics
- [ ] Centralized logging
- [ ] GitHub Actions CI/CD
- [ ] Kubernetes deployment
- [ ] Integration and contract test suites

## Author

**Rishit Koshta**

- GitHub: [@Rishit-Koshta](https://github.com/Rishit-Koshta)
- LinkedIn: [Rishit Koshta](https://www.linkedin.com/in/rishit-koshta/)

## License

This project is available for educational and personal use.
