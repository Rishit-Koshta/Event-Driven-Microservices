# 🚀 Event-Driven Microservices E-Commerce

A scalable **event-driven e-commerce application** built using **Spring Boot, Spring Cloud, Apache Kafka, MySQL, Docker, React, and Tailwind CSS**.

This project demonstrates how independent microservices communicate through asynchronous events using Apache Kafka while using service discovery, centralized configuration, API Gateway routing, and distributed tracing.

---

## 🏗️ Architecture

    ┌──────────────────────┐
    │      React UI        │
    │   Vite + Tailwind    │
    └──────────┬───────────┘
               │
               ▼
    ┌──────────────────────┐
    │     API Gateway       │
    │   Spring Cloud        │
    └──────────┬───────────┘
               │
       ┌───────┼────────┬──────────────┐
       │       │        │              │
       ▼       ▼        ▼              ▼
    ┌──────┐ ┌──────┐ ┌──────────┐ ┌─────────┐
    │ User │ │Order │ │Inventory │ │ Payment │
    │Service│ │Service│ │ Service │ │ Service │
    └──────┘ └───┬──┘ └──────────┘ └─────────┘
                 │
                 │ Events
                 ▼
          ┌───────────────┐
          │ Apache Kafka  │
          │ Event Stream  │
          └───────┬───────┘
                  │
                  ▼
          ┌─────────────────┐
          │  Notification   │
          │     Service     │
          └─────────────────┘




---

## ✨ Features

- 🧩 Microservices architecture
- ⚡ Event-driven communication using Apache Kafka
- 🌐 API Gateway using Spring Cloud Gateway
- 🔎 Service discovery using Netflix Eureka
- ⚙️ Centralized configuration using Spring Cloud Config
- 📨 Asynchronous event processing
- 🗄️ MySQL database integration
- 🐳 Dockerized infrastructure
- 📊 Distributed tracing using Zipkin
- 🖥️ React-based frontend
- 🎨 Tailwind CSS UI
- 🔄 Event-based order processing
- 📦 Independent business services
- 📈 Designed for independent service scaling

---

# 🧩 Microservices

## 1. API Gateway

The API Gateway acts as the single entry point for the frontend.

### Responsibilities

- Routes requests to appropriate microservices
- Hides internal service addresses
- Provides a centralized entry point
- Simplifies frontend-backend communication

    Frontend
        │
        ▼
    API Gateway
        │
        ├── User Service
        ├── Order Service
        ├── Inventory Service
        ├── Payment Service
        └── Notification Service

---

## 2. Discovery Server

Uses **Netflix Eureka** for service discovery.

Each microservice registers itself with Eureka, allowing services to locate one another without hardcoding service locations.

    User Service ─────────┐
    Order Service ────────┤
    Inventory Service ────┤
    Payment Service ──────┼──► Eureka Server
    Notification Service ─┘

---

## 3. Config Server

Uses **Spring Cloud Config** to provide centralized configuration for the microservices.

This avoids maintaining configuration independently inside every service and makes application configuration easier to manage.

---

## 4. User Service

Responsible for user-related operations.

### Responsibilities

- Create users
- Retrieve users
- Manage user information

---

## 5. Order Service

Responsible for creating and managing customer orders.

The Order Service is an important part of the event-driven workflow because order-related events are published to Kafka for downstream processing.

    Client
       │
       ▼
    Order Service
       │
       ▼
    Order Event
       │
       ▼
    Apache Kafka

---

## 6. Payment Service

Responsible for payment-related operations triggered by events from Kafka.

Payment processing is separated from the main order request so that it can be handled independently.

### Kafka consumer reliability

The `order-created` consumer retries processing failures on generated Kafka retry
topics, with four total attempts and exponential delays of 1, 2, and 4 seconds.
Deserialization and invalid-data failures are treated as poison messages and
skip retries; other exhausted failures are also routed to `order-created.DLT`.
The DLT consumer logs the source topic, DLT location, key, and failure reason so
operators can identify the failed record without logging its full payload.

To manually replay a DLT record, inspect its payload and submit the
`OrderCreateEvent` JSON to
`POST /internal/kafka/order-created/replay`. The endpoint publishes it back to
`order-created`; the event ID is retained, so the existing processed-event
record prevents duplicate payment processing. Correct malformed poison payloads
before replaying them. The endpoint returns `202` only after Kafka acknowledges
the publish.

`GET /internal/kafka/consumer-lag` reports per-partition and total lag for the
payment consumer group across `order-created`, its retry topics, and its DLT.
The listener uses manual offset management with record-level commits, so a
restart resumes from the last committed offset; uncommitted redeliveries are
deduplicated using the persisted event ID.

---

## 7. Inventory Service

Responsible for managing product inventory.

It participates in the order-processing workflow by consuming relevant events.

Stock reservation uses a conditional atomic decrement and JPA optimistic versions
to prevent overselling. Reservations have UUIDs and an expiry time; expired or
payment-failed reservations release stock once, while confirmed reservations are
retained. A 100-request concurrency test verifies that 10 units produce exactly
10 successful reservations and 90 rejections.

---

## 8. Notification Service

Responsible for processing notification-related events asynchronously.

Because notification processing is decoupled from the original request, the order flow does not need to wait for notification processing.

---

## 9. Common Events

The `COMMON_EVENTS` module contains shared event models and contracts used by multiple microservices.

This helps maintain a consistent structure for communication between Kafka producers and consumers.

---

# 📨 Event-Driven Architecture

Instead of tightly coupling services using synchronous REST calls:

    Order Service
         │
         │ REST
         ▼
    Payment Service
         │
         │ REST
         ▼
    Inventory Service

The application uses Apache Kafka for asynchronous event communication:

                 ┌───────────────┐
                 │ Order Service │
                 └───────┬───────┘
                         │
                         │ Publish Event
                         ▼
                 ┌───────────────┐
                 │ Apache Kafka  │
                 └───────┬───────┘
                         │
              ┌──────────┼──────────┐
              │          │          │
              ▼          ▼          ▼
          Payment    Inventory   Notification
          Service     Service      Service

### Benefits

- Loose coupling
- Asynchronous communication
- Independent service processing
- Better scalability
- Fault isolation
- Event-based workflows

---

# 🔄 Order Processing Flow

A typical order-processing flow looks like:

    User
      │
      │ Create Order
      ▼
    React Frontend
      │
      ▼
    API Gateway
      │
      ▼
    Order Service
      │
      ├── Save Order
      │
      └── Publish Order Event
               │
               ▼
          Apache Kafka
               │
        ┌──────┼─────────────┐
        │      │             │
        ▼      ▼             ▼
      Payment Inventory   Notification
      Service  Service       Service

This architecture allows downstream services to process the order asynchronously.

---

# 🖥️ Frontend

The project includes a React-based frontend built using **Vite** and **Tailwind CSS**.

The frontend provides interfaces for interacting with the microservices and visualizing the event-driven workflow.

### Main Sections

- Dashboard
- Users
- Inventory
- Orders
- Order Details
- Event Flow

The **Event Flow** section provides a visual representation of the event-driven order-processing pipeline.

---

# 🛠️ Technology Stack

## Backend

| Technology | Purpose |
|------------|---------|
| Java | Programming Language |
| Spring Boot | Microservices Development |
| Spring Cloud Gateway | API Gateway |
| Spring Cloud Eureka | Service Discovery |
| Spring Cloud Config | Centralized Configuration |
| Spring Kafka | Kafka Integration |
| Maven | Build & Dependency Management |
| MySQL | Relational Database |

## Messaging & Infrastructure

| Technology | Purpose |
|------------|---------|
| Apache Kafka | Event Streaming |
| Docker | Containerization |
| Docker Compose | Infrastructure Management |
| Zipkin | Distributed Tracing |

## Frontend

| Technology | Purpose |
|------------|---------|
| React | UI Development |
| Vite | Frontend Tooling |
| Tailwind CSS | Styling |
| JavaScript | Frontend Development |

---

# 📂 Project Structure

    Event-Driven-Microservices/
    │
    ├── Backend/
    │   │
    │   ├── API_GATEWAY/
    │   ├── COMMON_EVENTS/
    │   ├── CONFIG_SERVER/
    │   ├── DISCOVERY_SERVER/
    │   ├── INVENTORY_SERVICE/
    │   ├── NOTIFICATION_SERVICE/
    │   ├── ORDER_SERVICE/
    │   ├── PAYMENT_SERVICE/
    │   └── USER_SERVICE/
    │
    ├── Frontend/
    │   │
    │   ├── src/
    │   ├── package.json
    │   ├── vite.config.js
    │   └── tailwind.config.js
    │
    ├── docker-compose.yml
    │
    └── README.md

---

# 🐳 Running the Project

## Prerequisites

Make sure the following are installed:

- Java 17+
- Maven
- Node.js
- npm
- Docker
- Docker Compose
- MySQL

---

# ⚙️ Start Infrastructure

From the project root:

    docker compose up -d

Check running containers:

    docker ps

Stop the infrastructure:

    docker compose down

---

# 🚀 Start Backend Services

Start the services in the following order:

    1. Config Server
    2. Discovery Server
    3. API Gateway
    4. User Service
    5. Inventory Service
    6. Order Service
    7. Payment Service
    8. Notification Service

For example:

    cd Backend/USER_SERVICE

Run the service:

    ./mvnw spring-boot:run

### Windows

    mvnw.cmd spring-boot:run

Repeat the process for the required services.

---

# 🌐 Start Frontend

Navigate to the frontend:

    cd Frontend

Install dependencies:

    npm install

Start the development server:

    npm run dev

The frontend will be available at:

    http://localhost:5173

---

# 🔌 Important Ports

| Component | Port |
|-----------|------|
| Frontend | `5173` |
| API Gateway | `8080` |
| Eureka Server | `8761` |
| Config Server | `8888` |
| Kafka | `9092` |
| Zipkin | `9411` |

---

# 📊 Distributed Tracing

The project uses **Zipkin** for distributed tracing.

A request can travel through multiple services:

    Frontend
       │
       ▼
    API Gateway
       │
       ▼
    Order Service
       │
       ▼
    Apache Kafka
       │
       ├──► Payment Service
       │
       ├──► Inventory Service
       │
       └──► Notification Service

Distributed tracing helps identify:

- Request flow
- Service latency
- Slow services
- Inter-service communication
- Distributed failures

Open Zipkin:

    http://localhost:9411

---

# 🧠 Concepts Demonstrated

This project demonstrates practical implementation of:

- Microservices Architecture
- Event-Driven Architecture
- Asynchronous Communication
- Apache Kafka
- Service Discovery
- API Gateway Pattern
- Centralized Configuration
- Distributed Systems
- Distributed Tracing
- Docker Containerization
- REST APIs
- Database-backed Services
- React Frontend Architecture

---

# 📚 Learning Objectives

The project was developed to gain hands-on experience with:

- Designing distributed applications
- Building Spring Boot microservices
- Implementing event-driven communication
- Working with Apache Kafka
- Using Spring Cloud components
- Implementing service discovery
- Building API Gateway infrastructure
- Containerizing applications with Docker
- Debugging distributed systems
- Implementing distributed tracing
- Building a frontend for a microservices backend

---

# 🔮 Future Improvements

- [ ] JWT Authentication & Authorization
- [ ] Spring Security
- [ ] Kafka Retry Topics
- [ ] Dead Letter Topics
- [ ] Idempotent Kafka Consumers
- [ ] Transactional Outbox Pattern
- [ ] Redis Caching
- [ ] Resilience4j Circuit Breaker
- [ ] API Gateway Rate Limiting
- [ ] Prometheus + Grafana Monitoring
- [ ] ELK Stack for Centralized Logging
- [ ] GitHub Actions CI/CD
- [ ] Kubernetes Deployment
- [ ] Cloud Deployment
- [ ] Automated Integration Testing
- [ ] Horizontal Service Scaling

---

# 🎯 Why Event-Driven Architecture?

The main advantage of this architecture is **loose coupling**.

When an order is created, the Order Service does not need to directly control every downstream operation.

Instead:

    Order Created
          │
          ▼
    Apache Kafka
          │
          ├────────► Payment
          │
          ├────────► Inventory
          │
          └────────► Notification

Each service can consume and process events independently.

This makes the system easier to:

- Scale
- Maintain
- Extend
- Monitor
- Deploy independently

---

# 🚀 Future Architecture

The project can be further extended toward a production-grade distributed system by adding:

    API Gateway
         │
         ▼
    Authentication
         │
         ▼
    Microservices
         │
         ▼
    Kafka Event Bus
         │
    ┌────┴────┐
    ▼         ▼
 Database   Cache
    │
    ▼
Monitoring + Logging + Tracing

Potential technologies include:

- Spring Security
- JWT
- Redis
- Resilience4j
- Prometheus
- Grafana
- Elasticsearch
- Kubernetes
- GitHub Actions

---

# 👨‍💻 Author

**Rishit Koshta**

B.Tech Computer Science & Engineering

- GitHub: [Rishit-Koshta](https://github.com/Rishit-Koshta)
- LinkedIn: [Rishit Koshta](https://linkedin.com/in/rishit-koshta)

---

# ⭐ Support

If you found this project useful, consider giving the repository a ⭐.

## Repository

https://github.com/Rishit-Koshta/Event-Driven-Microservices

---

# 📄 License

This project is available for educational and personal use.
