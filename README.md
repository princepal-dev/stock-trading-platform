# Stock Trading App

A microservices-based stock trading application built with Spring Boot, Python, MySQL, Redis, and Apache Kafka.

## Microservices

| Service | Description | Tech | Port |
| :--- | :--- | :--- | :--- |
| `stock-api-gateway` | API Gateway | Java 17 / Spring Boot | - |
| `stock-user-service` | User registration, login & auth | Java 17 / Spring Boot | `8081` |
| `stock-market-data-service` | Live stock prices & market data | Java 17 / Spring Boot | `8082` |
| `stock-order-service` | Order placement & management | Java 17 / Spring Boot | - |
| `stock-portfolio-service` | User portfolio & holdings | Java 17 / Spring Boot | - |
| `stock-notification-service` | Trade & alert notifications | Java 17 / Spring Boot | - |
| `stock-ai-service` | AI insights & analysis | Python | - |

## Infrastructure

Defined in `docker-compose.yml`:
- **MySQL 8.0** (`localhost:3306`) — Databases for services
- **Redis** (`localhost:6379`) — Price caching & rate limiting
- **Kafka (KRaft)** (`localhost:9092`) — Event streaming between services

## Prerequisites

- Docker & Docker Compose
- Java 17+
- Python 3.x

## Getting Started

1. **Start infrastructure (MySQL, Redis, Kafka):**
   ```bash
   docker compose up -d
   ```

2. **Run any Spring Boot service:**
   ```bash
   cd stock-user-service
   ./mvnw spring-boot:run
   ```

3. **Run the AI service:**
   ```bash
   cd stock-ai-service
   python main.py
   ```
