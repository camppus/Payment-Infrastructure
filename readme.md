# Payment Infrastructure

## Modular, Event-Driven Payment Processing Platform

**Version:** 1.0\
**Architecture:** Modular Architecture + Event-Driven Architecture\
**Approach:** Domain-Driven Design (DDD)\
**Primary Goal:** Build a scalable, extensible and provider-agnostic
payment infrastructure using Java and Spring Boot.

------------------------------------------------------------------------

# 1. Vision

Build a payment infrastructure capable of orchestrating financial
operations across multiple payment providers, managing transactions,
maintaining financial ledgers, processing asynchronous operations and
delivering notifications.

The system must support independent modules that can evolve, scale and
eventually be deployed as independent services without requiring changes
to other modules.

## Architectural Principles

1.  Loose Coupling: Modules must not depend on the internal
    implementation of other modules.
2.  Event-Driven Communication: Cross-module communication happens
    through domain events.
3.  Provider Agnostic: Payment providers must be interchangeable.
4.  Domain Isolation: Each module owns its business rules and data.
5.  Eventual Consistency: Asynchronous workflows are supported where
    strong consistency is unnecessary.
6.  Idempotency: Financial operations must prevent duplicate processing.
7.  Auditability: Every financial operation must be traceable.
8.  Fault Tolerance: External provider failures must not compromise the
    entire infrastructure.
9.  Security First: API authentication, authorization, encryption and
    audit controls.
10. Independent Evolution: Modules communicate through versioned
    contracts.

------------------------------------------------------------------------

# 2. High-Level Architecture

``` mermaid
flowchart TB
    CLIENT[External Applications]

    API[API Gateway]

    AUTH[Authentication]
    APIKEYS[API Keys]
    PAYMENTS[Payments]
    PROVIDERS[Provider Management]
    LEDGER[Ledger]
    NOTIFICATIONS[Notifications]
    WEBHOOKS[Webhooks]

    BUS[Event Bus / Message Broker]

    WORKERS[Background Workers]
    SCHEDULER[Scheduler]

    CLIENT --> API

    API --> AUTH
    API --> APIKEYS
    API --> PAYMENTS

    PAYMENTS --> BUS
    PROVIDERS --> BUS
    LEDGER --> BUS
    NOTIFICATIONS --> BUS
    WEBHOOKS --> BUS

    BUS --> WORKERS
    SCHEDULER --> WORKERS

    WORKERS --> BUS
```

The Event Bus is the primary communication mechanism between bounded
contexts.

Modules must not access another module's database or invoke its internal
services.

------------------------------------------------------------------------

# 3. Core Modules

## 3.1 Payments Module

Responsible for orchestrating financial transactions.

### Responsibilities

-   Payment creation.
-   Payment authorization.
-   Payment confirmation.
-   Payment cancellation.
-   Payment refunds.
-   Payment status management.
-   Idempotency management.
-   Transaction lifecycle orchestration.

### Payment Lifecycle

``` text
CREATED
   |
   v
PENDING
   |
   +----> PROCESSING
   |          |
   |          +----> SUCCEEDED
   |          |
   |          +----> FAILED
   |
   +----> CANCELLED
   |
   +----> EXPIRED
```

### Events

-   payment.created
-   payment.processing
-   payment.succeeded
-   payment.failed
-   payment.cancelled
-   payment.refunded

The Payments module must not know how individual providers implement
their APIs.

It only interacts with provider abstractions.

------------------------------------------------------------------------

## 3.2 Providers Module

Responsible for integrating external payment providers.

### Responsibilities

-   Provider registration.
-   Provider configuration.
-   Provider credentials.
-   Payment processing adapters.
-   Provider health monitoring.
-   Provider selection and routing.
-   Provider-specific error translation.
-   Webhook signature verification.

### Provider Abstraction

Every provider must implement a common Java contract.

``` java
public interface PaymentProvider {

    String getName();

    InitializePaymentResult initializePayment(
        InitializePaymentCommand command
    );

    ProviderPaymentResult getPayment(
        String providerReference
    );

    RefundResult refund(
        RefundCommand command
    );

    boolean verifyWebhook(
        WebhookVerificationCommand command
    );
}
```

Provider-specific implementations are Spring-managed components:

``` java
@Component
public class WiPayProvider implements PaymentProvider {

    @Override
    public String getName() {
        return "WIPAY";
    }

    @Override
    public InitializePaymentResult initializePayment(
        InitializePaymentCommand command
    ) {
        // Delegate to the WiPay API client and map its response.
        throw new UnsupportedOperationException("Implement provider integration");
    }

    @Override
    public ProviderPaymentResult getPayment(String providerReference) {
        throw new UnsupportedOperationException("Implement provider integration");
    }

    @Override
    public RefundResult refund(RefundCommand command) {
        throw new UnsupportedOperationException("Implement provider integration");
    }

    @Override
    public boolean verifyWebhook(WebhookVerificationCommand command) {
        throw new UnsupportedOperationException("Implement provider integration");
    }
}
```

### Example Structure

``` text
providers/
├── domain/
│   ├── Provider.java
│   └── ProviderStatus.java
│
├── application/
│   ├── ProviderRegistry.java
│   ├── ProviderRouter.java
│   └── ProviderHealthService.java
│
├── infrastructure/
│   ├── wipay/
│   │   ├── WiPayProvider.java
│   │   ├── WiPayClient.java
│   │   └── WiPayMapper.java
│   │
│   ├── stripe/
│   │   ├── StripeProvider.java
│   │   └── StripeMapper.java
│   │
│   └── mappers/
│
└── contracts/
```

Adding a new provider must not require modifications to the Payments
domain.

------------------------------------------------------------------------

## 3.3 Ledger Module

Responsible for financial accounting and transaction records.

The Ledger is the financial source of truth for recorded movements.

### Responsibilities

-   Double-entry bookkeeping.
-   Account management.
-   Debit and credit entries.
-   Transaction posting.
-   Balance calculation.
-   Ledger reconciliation.
-   Financial audit trail.
-   Reversal entries.

### Core Entities

``` text
LedgerAccount
LedgerTransaction
LedgerEntry
LedgerBalance
LedgerReconciliation
```

### Double-Entry Principle

Every posted transaction must satisfy:

``` text
Total Debits = Total Credits
```

Example:

A customer deposits 10,000 AOA.

``` text
Customer Account:
    DEBIT:  10,000 AOA

Platform Clearing Account:
    CREDIT: 10,000 AOA
```

The actual accounting direction must follow the defined account
ownership and chart of accounts.

### Critical Rules

-   Posted entries are immutable.
-   Corrections happen through reversal transactions.
-   Every entry references its originating business transaction.
-   Amounts use integer minor units or precise decimal arithmetic, never
    floating-point types.
-   Currency must be explicitly defined.
-   Duplicate financial postings must be prevented.
-   Ledger posting must be atomic.

The Ledger must never depend on the Payments database to calculate
financial balances.

------------------------------------------------------------------------

## 3.4 Notifications Module

Responsible for communicating operational events to external users and
systems.

### Supported Channels

-   Email
-   SMS
-   Push Notifications
-   Webhooks
-   In-app Notifications

### Responsibilities

-   Notification templates.
-   Channel selection.
-   Delivery management.
-   Retry policies.
-   Delivery tracking.
-   Notification preferences.
-   Dead-letter handling.

### Event Examples

``` text
payment.succeeded
payment.failed
withdrawal.completed
withdrawal.failed
account.created
api_key.created
```

The Notifications module subscribes to events and decides whether a
notification should be delivered.

Other modules must never call email or SMS providers directly.

------------------------------------------------------------------------

## 3.5 Workers Module

Responsible for asynchronous and background processing.

Workers execute tasks without blocking API requests.

### Responsibilities

-   Event consumption.
-   Payment status verification.
-   Provider polling.
-   Webhook processing.
-   Ledger posting orchestration.
-   Notification delivery.
-   Reconciliation.
-   Expired transaction processing.
-   Scheduled tasks.

### Worker Categories

``` text
workers/
├── payments/
│   ├── PaymentProcessingWorker.java
│   └── PaymentVerificationWorker.java
│
├── ledger/
│   └── LedgerPostingWorker.java
│
├── notifications/
│   └── NotificationDeliveryWorker.java
│
├── reconciliation/
│   └── ReconciliationWorker.java
│
└── webhooks/
    └── WebhookDeliveryWorker.java
```

### Reliability Requirements

-   At-least-once message delivery.
-   Idempotent consumers.
-   Exponential backoff.
-   Dead Letter Queues (DLQ).
-   Message acknowledgment.
-   Retry limits.
-   Distributed locking where necessary.
-   Consumer observability.

Workers must not assume that an event is delivered only once.

------------------------------------------------------------------------

## 3.6 Queues Module

Provides infrastructure abstractions for asynchronous communication.

### Responsibilities

-   Message publishing.
-   Message consumption.
-   Queue configuration.
-   Retry management.
-   Dead Letter Queues.
-   Message acknowledgment.
-   Message serialization.
-   Consumer registration.

### Abstract Contract

``` java
public interface EventBus {

    void publish(DomainEvent<?> event);

    <T> void subscribe(
        String eventName,
        Class<T> payloadType,
        EventHandler<T> handler
    );
}
```

A possible event handler contract:

``` java
@FunctionalInterface
public interface EventHandler<T> {

    void handle(DomainEvent<T> event);
}
```

### Event Envelope

``` java
public record DomainEvent<T>(
    UUID id,
    String name,
    int version,
    UUID aggregateId,
    String aggregateType,
    Instant occurredAt,
    UUID correlationId,
    UUID causationId,
    UUID tenantId,
    T payload
) {}
```

### Infrastructure Implementations

``` text
messaging/
├── contracts/
│   ├── EventBus.java
│   ├── EventHandler.java
│   └── DomainEvent.java
│
├── rabbitmq/
│   ├── RabbitMqEventBus.java
│   ├── RabbitMqConfiguration.java
│   └── RabbitMqMessageConverter.java
│
├── outbox/
└── inbox/
```

The application must depend on the EventBus abstraction rather than
RabbitMQ, Redis or Kafka directly.

RabbitMQ can be the initial message broker.

Kafka can be introduced later if event streaming and high-throughput
event consumption become necessary.

------------------------------------------------------------------------

## 3.7 API Keys Module

Responsible for external application authentication and API access
control.

### Responsibilities

-   API key generation.
-   API key validation.
-   Key rotation.
-   Key revocation.
-   Permissions and scopes.
-   Rate limiting policies.
-   Environment restrictions.
-   Usage tracking.

### API Key Structure

``` text
pk_live_xxxxxxxxxxxxx
pk_test_xxxxxxxxxxxxx
```

Store only a cryptographic hash of the secret key.

The original secret must only be displayed once during creation.

### Security Requirements

-   Secure random generation using Java's `SecureRandom`.
-   Store a cryptographic hash or keyed HMAC of the secret; use a
    server-side secret for keyed hashing.
-   Scope-based authorization.
-   Expiration support.
-   Revocation support.
-   Constant-time secret comparison where applicable.
-   Rate limiting.
-   Audit logging.

Example scopes:

``` text
payments:read
payments:write
refunds:write
ledger:read
webhooks:read
```

API keys must be associated with an account, application or
organization.

------------------------------------------------------------------------

## 3.8 Authentication Module

Responsible for identity and access management.

### Responsibilities

-   User authentication.
-   Access tokens.
-   Refresh tokens.
-   Session management.
-   Password management.
-   OTP verification.
-   Role-based authorization.
-   Permission management.
-   Authentication audit logs.

### Authentication Strategies

-   Spring Security.
-   JWT access and refresh tokens.
-   OAuth 2.0 / OpenID Connect where external authorization is required.
-   API Key authentication for machine-to-machine access.

Authentication and API Keys are separate bounded contexts.

API Keys authenticate applications, while user authentication
establishes human identity.

------------------------------------------------------------------------

# 4. Event-Driven Communication

This is the most important architectural decision.

Modules must not communicate through direct service calls for
cross-module business workflows.

Instead, they publish and consume events through a shared messaging
abstraction.

## Event Structure

All events should follow a standardized envelope.

``` java
public record DomainEvent<T>(
    UUID id,
    String name,
    int version,
    UUID aggregateId,
    String aggregateType,
    Instant occurredAt,
    UUID correlationId,
    UUID causationId,
    UUID tenantId,
    T payload
) {}
```

### Example Event

``` java
public record PaymentSucceededPayload(
    UUID paymentId,
    BigDecimal amount,
    String currency,
    String provider
) {}
```

``` java
DomainEvent<PaymentSucceededPayload> event =
    new DomainEvent<>(
        UUID.randomUUID(),
        "payment.succeeded",
        1,
        paymentId,
        "Payment",
        Instant.now(),
        correlationId,
        causationId,
        tenantId,
        new PaymentSucceededPayload(
            paymentId,
            new BigDecimal("10000.00"),
            "AOA",
            "WIPAY"
        )
    );
```

------------------------------------------------------------------------

# 5. Event Communication Flow

## Payment Creation

``` mermaid
sequenceDiagram
    participant Client
    participant API
    participant Payments
    participant Database
    participant Outbox
    participant Broker
    participant Worker
    participant Provider

    Client->>API: Create Payment
    API->>Payments: Create Payment
    Payments->>Database: Save PENDING
    Payments->>Outbox: Save payment.created
    Payments-->>Client: Payment Response

    Outbox->>Broker: Publish Event
    Broker->>Worker: Consume Event
    Worker->>Provider: Initialize Payment
    Provider-->>Worker: Provider Response
    Worker->>Broker: Publish Result Event
```

## Successful Payment

``` mermaid
flowchart TD
    A[payment.succeeded] --> B[Event Bus]

    B --> C[Ledger Consumer]
    B --> D[Notifications Consumer]
    B --> E[Webhooks Consumer]
    B --> F[Analytics Consumer]

    C --> G[Post Ledger Entries]
    D --> H[Send Notification]
    E --> I[Deliver Webhook]
    F --> J[Update Analytics]
```

Each consumer operates independently.

If the Notifications module fails, the Ledger must continue working.

------------------------------------------------------------------------

# 6. Outbox Pattern

A critical requirement for financial systems.

Never save a transaction in the database and publish its event as two
unrelated operations.

This can produce inconsistent states.

Use the Transactional Outbox Pattern.

### Flow

1.  Execute business operation.
2.  Save the business entity.
3.  Save the corresponding event in the Outbox table.
4.  Commit both operations in the same database transaction.
5.  An Outbox Publisher reads pending events.
6.  Publish events to the message broker.
7.  Mark events as published.

``` text
Database Transaction
    |
    +-- INSERT Payment
    |
    +-- INSERT OutboxEvent
    |
    +-- COMMIT
```

The publisher must support retries and duplicate publication.

Consumers must be idempotent.

In Spring, the business entity and outbox record should be persisted
within the same database transaction using `@Transactional`. Publishing
to RabbitMQ happens after the durable database commit, through a
separate outbox publisher.

------------------------------------------------------------------------

# 7. Idempotency and Deduplication

Every financial operation must have an idempotency strategy.

### HTTP Idempotency

``` http
POST /v1/payments
Idempotency-Key: unique-request-key
```

The system must associate the key with:

-   Account ID.
-   Operation type.
-   Request fingerprint.
-   Original response.
-   Expiration policy.

A repeated request with the same key and same payload must not create a
new transaction.

A repeated key with a different payload must be rejected.

### Event Idempotency

Maintain a consumer inbox table.

``` text
ProcessedEvents
---------------
id
consumer_name
event_id
processed_at
```

Enforce a unique constraint on:

``` text
(consumer_name, event_id)
```

The inbox record and the consumer's database changes must be committed
atomically.

------------------------------------------------------------------------

# 8. Module Structure

Recommended modular monolith structure for the initial implementation.

``` text
server/
└── src/
    ├── main/
    │   ├── java/
    │   │   └── com/paymentplatform/
    │   │       ├── PaymentPlatformApplication.java
    │   │       │
    │   │       ├── payments/
    │   │       │   ├── domain/
    │   │       │   ├── application/
    │   │       │   ├── infrastructure/
    │   │       │   └── api/
    │   │       │
    │   │       ├── providers/
    │   │       ├── ledger/
    │   │       ├── notifications/
    │   │       ├── workers/
    │   │       ├── apikeys/
    │   │       ├── auth/
    │   │       ├── webhooks/
    │   │       ├── reconciliation/
    │   │       ├── accounts/
    │   │       │
    │   │       ├── messaging/
    │   │       │   ├── contracts/
    │   │       │   ├── rabbitmq/
    │   │       │   ├── outbox/
    │   │       │   └── inbox/
    │   │       │
    │   │       └── shared/
    │   │           ├── domain/
    │   │           ├── security/
    │   │           └── observability/
    │   │
    │   └── resources/
    │       ├── application.yml
    │       └── db/migration/
    │
    └── test/
        └── java/com/paymentplatform/
```

Each module must expose a public contract.

Internal domain entities, repositories and services must remain private.

Use Java package boundaries and, where useful, Spring Modulith to verify
module dependencies and prevent accidental coupling.

------------------------------------------------------------------------

# 9. Database Ownership

Each module owns its data.

  Module           Main Data
  ---------------- ----------------------------------------------
  Payments         Payments, refunds, idempotency records
  Providers        Provider configurations, credentials, health
  Ledger           Accounts, transactions, entries, balances
  Notifications    Templates, preferences, delivery logs
  API Keys         Keys, scopes, usage records
  Auth             Users, sessions, credentials, roles
  Webhooks         Endpoints, delivery attempts
  Queues           Infrastructure-managed messages
  Reconciliation   Reconciliation jobs and discrepancies

A modular monolith can initially use one PostgreSQL instance.

However, database schemas and repository boundaries must enforce
ownership.

Other modules must never query tables they do not own.

------------------------------------------------------------------------

# 10. Security Architecture

Security must be applied across all modules.

### Requirements

-   TLS for external communication.
-   Encryption at rest.
-   Secrets management.
-   API key hashing.
-   Webhook signature verification.
-   RBAC and scope-based permissions.
-   Rate limiting.
-   Audit logs.
-   Input validation using Jakarta Validation.
-   Protection against replay attacks.
-   Tenant isolation.
-   Sensitive data redaction.

Provider credentials must never be exposed through API responses or
event payloads.

Events should contain references to sensitive data, not the secrets
themselves.

------------------------------------------------------------------------

# 11. Reliability and Resilience

Every external dependency must be treated as unreliable.

### Required Patterns

  Pattern               Purpose
  --------------------- ---------------------------------------------
  Retry                 Recover from temporary failures
  Exponential Backoff   Avoid overwhelming failing services
  Circuit Breaker       Stop repeated calls to failing providers
  Timeout               Bound operation duration
  Bulkhead              Isolate resource failures
  Idempotency           Prevent duplicate operations
  Outbox                Guarantee durable event publication
  Inbox                 Prevent duplicate event processing
  Dead Letter Queue     Preserve unprocessable messages
  Saga                  Coordinate multi-step distributed workflows

Use Resilience4j for provider-facing resilience policies such as
retries, circuit breakers, time limiters and bulkheads. Retry policies
must be operation-specific: do not blindly retry payment creation.

### Important Financial Rule

A timeout from a provider does not necessarily mean the payment failed.

The provider may have processed the transaction but failed to return a
response.

Such transactions must enter an UNKNOWN or REQUIRES_RECONCILIATION state
until their status is verified.

Never automatically retry a payment creation operation without a
provider-specific idempotency strategy.

------------------------------------------------------------------------

# 12. Distributed Workflows and Sagas

Some operations involve multiple modules.

For example, a withdrawal may involve:

1.  Withdrawal request.
2.  Funds reservation.
3.  Provider processing.
4.  Ledger posting.
5.  Notification delivery.

These operations cannot be treated as one database transaction.

Use the Saga Pattern.

``` mermaid
flowchart TD
    A[Withdrawal Requested]
    B[Reserve Funds]
    C[Process With Provider]
    D[Confirm Ledger Posting]
    E[Notify Customer]

    A --> B
    B --> C
    C --> D
    D --> E

    C -->|Failure| F[Release Reserved Funds]
    B -->|Failure| G[Reject Withdrawal]
```

The workflow must define compensating actions.

Notification delivery should not determine whether a financial
transaction succeeds.

------------------------------------------------------------------------

# 13. Observability

The infrastructure must provide visibility across asynchronous
operations.

### Logging

Structured JSON logs containing:

-   traceId
-   correlationId
-   causationId
-   eventId
-   paymentId
-   provider
-   module
-   operation
-   duration
-   status

### Metrics

-   Payment success rate.
-   Payment failure rate.
-   Provider latency.
-   Queue processing latency.
-   Queue depth.
-   Retry count.
-   DLQ message count.
-   Ledger posting failures.
-   Webhook delivery success rate.

### Tracing

Use OpenTelemetry instrumentation with Spring Boot Actuator and
Micrometer.

Recommended integrations:

-   Prometheus
-   Grafana
-   OpenTelemetry
-   Loki
-   Jaeger

------------------------------------------------------------------------

# 14. Recommended Technology Stack

  Layer                   Technology
  ----------------------- ------------------------------
  Backend                 Java + Spring Boot
  Architecture            DDD + Hexagonal Architecture
  Database                PostgreSQL
  Message Broker          RabbitMQ
  Messaging Integration   Spring AMQP
  Cache                   Redis
  ORM / Persistence       Spring Data JPA / JDBC
  Database Migrations     Flyway
  Authentication          Spring Security
  Validation              Jakarta Validation
  Resilience              Resilience4j
  API Documentation       Springdoc OpenAPI
  Observability           Micrometer + OpenTelemetry
  Metrics                 Prometheus + Grafana
  Containers              Docker
  CI/CD                   GitHub Actions
  Testing                 JUnit 5 + Testcontainers
  Build                   Maven
  Secrets                 Environment Secrets / Vault

------------------------------------------------------------------------

# 15. Deployment Strategy

Start with a modular monolith.

Do not introduce microservices simply because the architecture contains
multiple modules.

### Initial Deployment

``` text
                    API
                     |
              Spring Boot App
                     |
         +-----------+-----------+
         |           |           |
      Modules    PostgreSQL   RabbitMQ
         |                       |
         |                    Workers
         |                       |
         +-----------------------+
```

Workers can initially run as separate processes using the same codebase
and module contracts.

### Future Deployment

``` text
API Gateway
    |
    +---- Payments Service
    |
    +---- Provider Service
    |
    +---- Ledger Service
    |
    +---- Notification Service
    |
    +---- Webhook Service
    |
    +---- Worker Services
              |
           Event Bus
```

Extract a module into a microservice only when there is a measurable
reason:

-   Independent scaling.
-   Different availability requirements.
-   Deployment isolation.
-   Team ownership.
-   Resource isolation.
-   Operational requirements.

------------------------------------------------------------------------

# 16. Architectural Constraints

The following rules must be enforced.

1.  No direct cross-module database access.
2.  No importing internal services from another module.
3.  No circular dependencies.
4.  No direct provider integration inside Payments.
5.  No direct notification calls from business modules.
6.  No synchronous cross-module communication for ordinary business
    workflows.
7.  No publishing events before the database transaction commits.
8.  No financial balance modifications without ledger rules.
9.  No mutable posted ledger entries.
10. No event consumer without idempotency.
11. No sensitive credentials in events or logs.
12. No business logic inside message broker adapters.

------------------------------------------------------------------------

# 17. Implementation Roadmap

## Phase 1 --- Foundation

-   Project structure.
-   Module boundaries.
-   Database infrastructure.
-   Event contracts.
-   Event bus abstraction.
-   RabbitMQ integration.
-   Transactional Outbox.
-   Inbox and idempotency infrastructure.

## Phase 2 --- Financial Core

-   Accounts module.
-   Payments module.
-   Providers abstraction.
-   First provider integration.
-   Ledger module.
-   Double-entry accounting.

## Phase 3 --- Asynchronous Processing

-   Worker infrastructure.
-   Payment verification.
-   Notification module.
-   Webhooks module.
-   Retry and DLQ strategies.

## Phase 4 --- Security

-   Authentication.
-   API Keys.
-   Scopes and permissions.
-   Rate limiting.
-   Audit logging.
-   Secrets management.

## Phase 5 --- Reliability

-   Saga orchestration.
-   Reconciliation.
-   Provider health checks.
-   Circuit breakers.
-   Observability.
-   Disaster recovery.

## Phase 6 --- Scaling

-   Independent worker scaling.
-   Read replicas.
-   Database partitioning where justified.
-   Service extraction when necessary.
-   Multi-tenant isolation.

------------------------------------------------------------------------

# 18. Definition of Done

The infrastructure is considered production-ready only when:

-   [ ] Modules are independently testable.
-   [ ] Modules expose stable public contracts.
-   [ ] No forbidden direct module dependencies exist.
-   [ ] Events are versioned.
-   [ ] Transactional Outbox is implemented.
-   [ ] Consumer Inbox is implemented.
-   [ ] Financial operations are idempotent.
-   [ ] Ledger uses double-entry accounting.
-   [ ] Provider integrations are abstracted.
-   [ ] Failed messages are recoverable.
-   [ ] Payment reconciliation is implemented.
-   [ ] API credentials are securely stored.
-   [ ] All financial operations are auditable.
-   [ ] Distributed workflows support compensation.
-   [ ] Metrics, logs and tracing are available.
-   [ ] Backup and recovery procedures are tested.

------------------------------------------------------------------------

# Final Architectural Principle

**Modules own business capabilities. Events communicate facts. Contracts
define boundaries. Infrastructure provides transport.**

The system should be designed so that replacing RabbitMQ with Kafka,
replacing a payment provider, extracting the Ledger into an independent
service, or introducing a new notification channel does not require
rewriting the business logic of unrelated modules.

The objective is not to build a distributed system from day one.

The objective is to build a system whose boundaries make distribution
possible without making the initial implementation unnecessarily
complex.
