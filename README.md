# Digital Banking System

A distributed banking backend built with **Java, Spring Boot, Spring
Cloud Gateway, Apache Kafka, Redis, MySQL, and Docker Compose**.

The project is organized as six independently runnable services. It
demonstrates REST-based service communication, asynchronous event
processing, transaction workflows, fraud checks, OTP verification,
payment-order integration, and gateway-level rate limiting.

> **Project status:** This is a learning and portfolio project, not a
> production banking platform. The current implementation has important
> security, reliability, and consistency limitations; these are listed
> near the end of this document.

## Table of contents

-   [Architecture](#architecture)
-   [Services](#services)
-   [Technology stack](#technology-stack)
-   [Key workflows](#key-workflows)
-   [Repository structure](#repository-structure)
-   [Ports and infrastructure](#ports-and-infrastructure)
-   [Prerequisites](#prerequisites)
-   [Configuration](#configuration)
-   [Run with Docker Compose](#run-with-docker-compose)
-   [Run services locally](#run-services-locally)
-   [API overview](#api-overview)
-   [Example transfer workflow](#example-transfer-workflow)
-   [Health checks and useful
    commands](#health-checks-and-useful-commands)
-   [Current limitations](#current-limitations)
-   [Possible improvements](#possible-improvements)

## Architecture

The API Gateway is the entry point for client requests. It routes
requests to the appropriate service and uses Redis for request rate
limiting. Services use synchronous REST calls when an immediate response
is required and Kafka events for asynchronous workflows.

``` mermaid
flowchart LR
    Client[Client / Postman] --> Gateway[API Gateway :8080]

    Gateway --> Account[Account Service :8081]
    Gateway --> Transaction[Transaction Service :8082]
    Gateway --> Payment[Payment Service :8083]

    Transaction <-->|OpenFeign REST| Account
    Fraud[Fraud Detection Service :8084] -->|OpenFeign REST| Account

    Account <--> Kafka[(Apache Kafka)]
    Transaction <--> Kafka
    Fraud <--> Kafka
    Notification[Notification Service :8085] <--> Kafka
    Payment <--> Kafka

    Gateway -. rate limiting .-> Redis[(Redis)]
    Transaction -. OTP .-> Redis
    Fraud -. fraud counters .-> Redis

    Account --> AccountDB[(MySQL)]
    Transaction --> TransactionDB[(MySQL)]
    Payment --> PaymentDB[(MySQL)]
    Payment <-->|Payment orders / webhook| Razorpay[Razorpay]
```

### Communication approach

-   **REST / OpenFeign:** Used for synchronous account operations where
    a caller needs an immediate result, such as balance lookup or
    debit/credit operations.
-   **Apache Kafka:** Used to publish and consume business events so
    services can react asynchronously.
-   **Redis:** Used by the gateway's rate limiter, transaction OTP
    storage, and fraud-detection counters.
-   **MySQL:** Used by account, transaction, and payment services. Each
    service has its own database schema.

## Services

  --------------------------------------------------------------------------------
  Service                                             Port Responsibility
  --------------------------- ---------------------------- -----------------------
  `api-gateway`                                       8080 Routes incoming
                                                           requests and applies
                                                           Redis-backed rate
                                                           limiting.

  `account-service`                                   8081 Creates and manages
                                                           accounts, reads
                                                           balances, and performs
                                                           debit, credit, and
                                                           account-block
                                                           operations. It also
                                                           reacts to transaction
                                                           events.

  `transaction-service`                               8082 Coordinates transfers,
                                                           stores transaction
                                                           records, handles OTP
                                                           verification, and
                                                           performs compensating
                                                           refunds.

  `payment-service`                                   8083 Creates Razorpay
                                                           payment orders and
                                                           processes payment
                                                           webhook events.

  `fraud-detection-service`                           8084 Consumes
                                                           initiated-transaction
                                                           events and evaluates
                                                           configured fraud rules
                                                           using Redis and account
                                                           information.

  `notification-service`                              8085 Consumes business
                                                           events and currently
                                                           writes notification
                                                           messages to application
                                                           logs.
  --------------------------------------------------------------------------------

## Technology stack

  -----------------------------------------------------------------------
  Technology                          Purpose
  ----------------------------------- -----------------------------------
  Java                                Application development

  Spring Boot                         Independent service applications
                                      and REST APIs

  Spring Cloud Gateway                API routing and gateway filters

  Spring Cloud OpenFeign              Declarative synchronous
                                      service-to-service HTTP calls

  Spring Data JPA / Hibernate         Persistence and ORM

  MySQL                               Relational data storage

  Apache Kafka                        Asynchronous event messaging

  Redis                               Rate limiting, OTP expiry, and
                                      fraud-related counters

  Razorpay SDK                        Payment order integration

  Maven                               Build and dependency management

  Docker Compose                      Local infrastructure and service
                                      orchestration

  Spring Boot Actuator                Health endpoints
  -----------------------------------------------------------------------

Check each service's `pom.xml` for the exact dependency versions used in
your checkout.

## Key workflows

### Fund transfer and fraud screening

1.  The client sends a transfer request through the API Gateway.
2.  The gateway applies its Redis-backed rate limiter and forwards the
    request to `transaction-service`.
3.  `transaction-service` calls `account-service` to debit the sender
    and stores the transaction.
4.  The transaction service publishes a `transaction.initiated` event to
    Kafka.
5.  `fraud-detection-service` consumes the event and evaluates the
    configured fraud rules.
6.  If the transfer passes the checks, the transaction is completed and
    a `transaction.completed` event is published.
7.  `account-service` consumes the completion event and credits the
    receiver. `notification-service` consumes relevant events and logs
    alerts.
8.  If additional verification is required, the transaction service
    generates an OTP and stores it in Redis with an expiry.
9.  The client submits the OTP to the verification endpoint. Depending
    on the result, the transfer is completed or the compensation /
    fraud-handling path is triggered.

The implementation uses a **saga-style workflow** with a compensating
credit operation for certain failure paths. This is not a distributed
ACID transaction.

### Payment workflow

1.  The client requests a payment order through `payment-service`.
2.  The service creates an order using the Razorpay integration.
3.  Razorpay sends a webhook event to the payment service.
4.  The payment service updates the payment status and publishes a
    payment event for interested consumers.

Razorpay credentials are required to exercise the payment integration.
Use test credentials and never commit real keys.

## Repository structure

The repository contains six separate Maven projects:

``` text
digital-banking-system/
├── account-service/
├── api-gateway/
├── fraud-detection-service/
├── notification-service/
├── payment-service/
├── transaction-service/
├── docker-compose.yml
├── .gitignore
└── README.md
```

Each service has its own `pom.xml`, source code, application
configuration, and (where included) Dockerfile and Maven wrapper. Refer
to the service directories for the detailed package structure.

## Ports and infrastructure

  Component                    Port
  ------------------------- -------
  API Gateway                  8080
  Account Service              8081
  Transaction Service          8082
  Payment Service              8083
  Fraud Detection Service      8084
  Notification Service         8085
  MySQL                        3306
  Redis                        6379
  Kafka (host access)          9092
  Kafka (Docker network)      29092
  Zookeeper                    2181

The Docker Compose configuration uses the internal service names (for
example, `mysql`, `redis`, and `kafka`) for container-to-container
communication. When running an application directly on your computer,
use `localhost` and the host-mapped ports instead.

## Prerequisites

For the Docker-based setup:

-   Git
-   Docker Desktop with Docker Compose
-   A terminal

For running services directly:

-   JDK version compatible with the service `pom.xml`
-   Maven or the included Maven wrapper
-   MySQL
-   Redis
-   Kafka and its configured coordination service

## Configuration

Review the `application.yml` files and `docker-compose.yml` before
starting the project.

The Compose configuration expects a MySQL root password through
`MYSQL_ROOT_PASSWORD`. The payment service can also use Razorpay test
credentials:

``` env
MYSQL_ROOT_PASSWORD=change_me
RAZORPAY_KEY_ID=your_razorpay_test_key_id
RAZORPAY_KEY_SECRET=your_razorpay_test_key_secret
RAZORPAY_WEBHOOK_SECRET=your_razorpay_test_webhook_secret
```

Use these as local environment variables or place them in a local `.env`
file if your Compose configuration loads it. Keep `.env` out of Git. Do
not put real credentials in source code, screenshots, or commits.

Before running, confirm that the environment-variable names match the
placeholders in your actual Compose and Spring configuration files.

## Run with Docker Compose

Run these commands from the repository root.

``` bash
# Build each Maven service
for service in account-service api-gateway fraud-detection-service notification-service payment-service transaction-service; do
  (cd "$service" && ./mvnw -DskipTests clean package) || break
done
```

On Windows Git Bash, use `./mvnw` if executable; otherwise use the
service's `mvnw.cmd` from Command Prompt or PowerShell.

After configuring the required environment variables:

``` bash
docker compose up -d --build
docker compose ps
```

View logs for a service:

``` bash
docker compose logs -f transaction-service
```

Stop the stack:

``` bash
docker compose down
```

Stop the stack and remove its named volumes (this also deletes persisted
MySQL container data):

``` bash
docker compose down -v
```

> The Compose file and Dockerfiles in the repository are the source of
> truth for the exact build and startup configuration. If the build
> command or JAR name differs in your checkout, adjust it to match that
> service's `pom.xml` and Dockerfile.

## Run services locally

For local development in an IDE, you can run infrastructure in Docker
and launch each Spring Boot service from Eclipse or IntelliJ.

1.  Start the infrastructure containers defined in Compose (for example
    MySQL, Redis, Kafka, and Zookeeper).
2.  Configure each service to use `localhost` and the published ports.
3.  Start `account-service` first because other services call it.
4.  Start `transaction-service`, `fraud-detection-service`,
    `notification-service`, and `payment-service`.
5.  Start `api-gateway` after its downstream services are available.

Use each service's `application.yml` and environment variables to
configure database credentials, Kafka bootstrap servers, Redis host, and
the account-service URL. The gateway may need local route URLs pointing
to `localhost` rather than Docker service names.

## API overview

The following routes are described by the current project configuration.
Confirm controller mappings and gateway routes in the source before
relying on them, as they may change during development.

  ----------------------------------------------------------------------------------------------------
  Method                  Route                                                Description
  ----------------------- ---------------------------------------------------- -----------------------
  `POST`                  `/api/v1/accounts`                                   Create an account

  `GET`                   `/api/v1/accounts/{accountNumber}`                   Retrieve account
                                                                               details

  `GET`                   `/api/v1/accounts/{accountNumber}/balance`           Retrieve an account
                                                                               balance

  `PUT`                   `/api/v1/accounts/{accountNumber}/block`             Block an account

  `PUT`                   `/api/v1/accounts/{accountNumber}/deduct?amount=`    Internal debit
                                                                               operation

  `PUT`                   `/api/v1/accounts/{accountNumber}/credit?amount=`    Internal credit /
                                                                               compensation operation

  `POST`                  `/api/v1/transactions/transfer`                      Initiate a fund
                                                                               transfer

  `GET`                   `/api/v1/transactions/{transactionId}`               Retrieve transaction
                                                                               details

  `GET`                   `/api/v1/transactions/account/{accountNumber}`       Retrieve transfers sent
                                                                               by an account

  `POST`                  `/api/v1/transactions/{transactionId}/verify?otp=`   Verify a transaction
                                                                               OTP

  `POST`                  `/api/v1/payments/create-order`                      Create a Razorpay
                                                                               payment order

  `POST`                  `/api/v1/payments/webhook`                           Receive a payment
                                                                               webhook
  ----------------------------------------------------------------------------------------------------

The gateway exposes the business routes on port `8080`. Services may
also expose their own ports for local development. Avoid exposing
internal debit/credit operations publicly in a production deployment.

## Example transfer workflow

The following is an illustrative request. Use account numbers returned
by your own account-creation requests.

``` bash
curl -X POST http://localhost:8080/api/v1/transactions/transfer \
  -H "Content-Type: application/json" \
  -d '{
    "senderAccountNumber": "YOUR_SENDER_ACCOUNT",
    "receiverAccountNumber": "YOUR_RECEIVER_ACCOUNT",
    "amount": 500.00,
    "description": "Sample transfer"
  }'
```

The response initially represents the transaction's current processing
state. Because fraud screening and subsequent processing use Kafka,
query the transaction endpoint after the event consumers have processed
the message:

``` bash
curl http://localhost:8080/api/v1/transactions/YOUR_TRANSACTION_ID
```

If additional verification is requested, retrieve the OTP through the
project's current notification/logging mechanism and submit it:

``` bash
curl -X POST "http://localhost:8080/api/v1/transactions/YOUR_TRANSACTION_ID/verify?otp=YOUR_OTP"
```

Do not use real customer information in demo requests.

## Health checks and useful commands

If Actuator health endpoints are enabled in the service configuration:

  Service                   Health URL
  ------------------------- -----------------------------------------
  API Gateway               `http://localhost:8080/actuator/health`
  Account Service           `http://localhost:8081/actuator/health`
  Transaction Service       `http://localhost:8082/actuator/health`
  Payment Service           `http://localhost:8083/actuator/health`
  Fraud Detection Service   `http://localhost:8084/actuator/health`
  Notification Service      `http://localhost:8085/actuator/health`

Useful Docker commands:

``` bash
docker compose ps
docker compose logs -f
docker compose logs -f account-service
docker compose down
```

## Current limitations

This repository is a portfolio / learning project. The current
implementation should not be used to process real money or sensitive
customer data.

Areas that require additional engineering include:

-   **Security:** Authentication and authorization are not implemented
    across all APIs. Internal account operations need protection and
    should not be publicly exposed.
-   **Webhook verification:** Verify Razorpay webhook signatures before
    trusting payment events.
-   **Consistency:** A database update and Kafka publish are not
    necessarily atomic. A transactional outbox pattern would help
    prevent lost events.
-   **Idempotency:** Transfer requests and Kafka consumers need
    idempotency safeguards to prevent duplicate processing.
-   **Concurrency:** Balance updates need concurrency control, such as
    optimistic locking or atomic conditional updates.
-   **Messaging reliability:** Add retries, dead-letter topics, and
    robust error handling for failed Kafka consumers.
-   **Timeout handling:** Add scheduled handling for transactions that
    remain in processing or verification states beyond their allowed
    time.
-   **Validation and error responses:** Apply consistent validation and
    return appropriate HTTP status codes for business errors.
-   **Testing:** Add unit, integration, and service-contract tests,
    including tests with containers for MySQL, Kafka, and Redis.
-   **Observability:** Add correlation IDs, distributed tracing,
    metrics, and structured logs. Never log credentials or OTPs in
    production.

## Possible improvements

-   Add Spring Security with JWT or OAuth2.
-   Add a transactional outbox and idempotent event consumers.
-   Add retry policies, dead-letter topics, and circuit breakers.
-   Improve balance consistency and transaction reconciliation.
-   Verify payment webhook signatures and implement payment-to-account
    reconciliation.
-   Add automated tests with JUnit, Mockito, and Testcontainers.
-   Add OpenAPI documentation and a Postman collection.
-   Add CI with GitHub Actions and container image scanning.
-   Add centralized logging, metrics, and distributed tracing.
-   Add deployment manifests for a cloud or Kubernetes environment.

------------------------------------------------------------------------

**Digital Banking System** --- a Java and Spring Boot microservices
project exploring distributed systems, event-driven communication, and
transaction processing.
