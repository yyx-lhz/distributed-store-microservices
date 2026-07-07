# Distributed Store Microservices

A Spring Boot microservices project for an online store order workflow. The system splits the store, warehouse, bank, delivery, and email capabilities into independent services and coordinates them through REST calls and RabbitMQ messages.

This project was built for the COMP5348 Enterprise-Scale Software Development group project.

## Architecture

| Service | Responsibility | Default URL |
| --- | --- | --- |
| store-app | Product catalog, users, order orchestration, delivery callbacks | http://localhost:8080/store-app |
| warehouse-service W01 | Inventory reservation and stock management | http://localhost:8091/warehouse-service |
| warehouse-service W02 | Second warehouse instance for distributed stock reservation | http://localhost:8092/warehouse-service |
| bank-service | Payment, refund, and account simulation | http://localhost:8081/bank-service |
| delivery-service | Delivery status simulation and callbacks | http://localhost:8082/delivery-service |
| email-service | Email notification logging | http://localhost:8083/email-service |

## Key Features

- Multi-service order workflow: stock reservation, payment, order confirmation, delivery callback, and email notification.
- RabbitMQ-based warehouse communication for reservation, response, rollback, and commit messages.
- Compensation logic for failed payments and cancelled orders, including inventory rollback and refund handling.
- PostgreSQL persistence for users, products, orders, inventory, payment records, delivery records, and email logs.
- Docker Compose setup for local PostgreSQL and RabbitMQ infrastructure.
- Swagger/OpenAPI configuration in the store application.

## Tech Stack

- Java 17
- Spring Boot 3.3
- Spring Data JPA / Hibernate
- Spring Security
- RabbitMQ
- PostgreSQL
- Gradle
- Docker Compose

## Prerequisites

- Java 17+
- Docker and Docker Compose
- Gradle, or the included Gradle wrapper

## Quick Start

Start PostgreSQL and RabbitMQ:

```bash
docker compose up -d
```

Build all services:

```bash
./gradlew clean build
```

Run each service in a separate terminal:

```bash
./gradlew store-app:bootRun
./gradlew warehouse-service:bootRun --args='--spring.profiles.active=w01'
./gradlew warehouse-service:bootRun --args='--spring.profiles.active=w02'
./gradlew bank-service:bootRun
./gradlew delivery-service:bootRun
./gradlew email-service:bootRun
```

Open the store UI:

```text
http://localhost:8080/store-app/testUI.html
```

RabbitMQ Management Console:

```text
http://localhost:15672
username: admin
password: admin
```

## Configuration

The default configuration runs against the PostgreSQL and RabbitMQ services from `docker-compose.yml`.

For custom infrastructure, copy `.env.example` and export the values in your shell or configure them in your run environment. The application properties read database and RabbitMQ settings from environment variables with local defaults.

## Database Setup

The PostgreSQL container creates these databases on first startup:

- `store_app`
- `warehouse_w01`
- `warehouse_w02`
- `bank`
- `delivery`
- `email`

Spring Boot uses `spring.jpa.hibernate.ddl-auto=update`, so tables are created automatically when each service starts.

## Project Structure

```text
.
├── store-app
├── warehouse-service
├── bank-service
├── delivery-service
├── email-service
├── docker/postgres/init.sql
├── database-erd.dbml
├── docker-compose.yml
└── build.gradle
```

## Notes

- This repository is configured for local development and demonstration.
- No cloud database credentials are committed. Use your own PostgreSQL instance for deployment.
- `database-erd.dbml` contains the logical ERD in dbdiagram.io format.
