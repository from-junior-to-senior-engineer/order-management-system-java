# Product Backlog — Order Management System Migration
### Tracking document — Enterprise simulation + learning

---

## Product Context

**Situation:**
The team inherits a production monolith `order-management-system`.
The system works but causes growing problems with maintainability, performance, and deployment.

**Business objective:**
Progressively migrate to a microservice architecture without service interruption, while delivering value every sprint.

**Primary constraint:**
> Production must never go down. Every migration must be reversible.

---

## Definition of Done (DoD) — Global

A story is done when:

```
□ The code compiles without warnings
□ The behavior is verifiable manually (curl or Swagger)
□ The technical decision is documented in DECISIONS.md
□ You can explain out loud what you did and why
□ You have logged an encountered problem and its solution in your journal
```

---

## Backlog Structure

```
EPIC 1  →  Audit and monolith stabilization
EPIC 2  →  Quality and observability
EPIC 3  →  Notification service extraction
EPIC 4  →  Order service extraction
EPIC 5  →  Kafka — event-driven communication
EPIC 6  →  Spring Batch migration to dedicated service
EPIC 7  →  API versioning and contract
EPIC 8  →  CI/CD and industrialization
EPIC 9  →  Kubernetes — production readiness
```

---

---

# EPIC 1 — Audit and Monolith Stabilization

**Objective:**
Before migrating anything, understand exactly what we have.
A migration without a prior audit is a migration that fails.

---

## US-001 — Map Internal Dependencies

**As a** tech lead,
**I want** a clear map of dependencies between monolith components,
**so that** I know in which order to extract services without breaking everything.

---

**Acceptance criteria:**

```
□ An ARCHITECTURE.md file exists at the root
□ It contains a text diagram (ASCII or Mermaid) of dependencies
□ Each problematic dependency is annotated with its associated risk
□ Strong couplings are explicitly identified
```

**Concrete problem to solve:**

Open `OrderService.java`.
Identify all injected classes.
For each one, answer:

```
- Why does this dependency exist?
- Is it legitimate here?
- What happens if we extract it?
```

**What you learn:**
Coupling, cohesion, Single Responsibility Principle.

**Associated interview question:**
> "How do you approach auditing a legacy system before starting a migration?"

---

## US-002 — Identify and Document Existing Technical Debt

**As a** tech lead,
**I want** a prioritized list of technical debt,
**so that** I can decide what to fix before migration and what to temporarily accept.

---

**Acceptance criteria:**

```
□ A TECHNICAL_DEBT.md file exists
□ Each item contains: description, impact, estimated effort, priority
□ All 8 intentional legacy patterns are documented
□ Each item has a status: ACCEPTED / TO_FIX / IN_PROGRESS
```

**Concrete problem to solve:**

For each legacy pattern in the code, write an entry in this format:

```markdown
## TD-001 — Field Injection in OrderService

**Description:**
NotificationService is injected via @Autowired on the field,
not via constructor.

**Impact:**
Reduced testability. Hidden dependency.
Cannot make the field final.

**Effort:** Low
**Priority:** High
**Status:** TO_FIX
```

**What you learn:**
Reading legacy code, naming problems precisely, prioritizing.

---

## US-003 — Fix Dependency Injection

**As a** developer,
**I want** to replace all `@Autowired` on fields with constructor injection,
**so that** dependencies are explicit and classes are testable.

---

**Acceptance criteria:**

```
□ No @Autowired on a field in service classes
□ All injected fields are final
□ The application starts correctly after modification
□ TECHNICAL_DEBT.md updated: TD-001 → FIXED
```

**Concrete problem to solve:**

Transform this:

```java
@Service
public class OrderService {

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private OrderRepository orderRepository;
}
```

Into this:

```java
@Service
public class OrderService {

    private final NotificationService notificationService;
    private final OrderRepository orderRepository;

    public OrderService(NotificationService notificationService,
                        OrderRepository orderRepository) {
        this.notificationService = notificationService;
        this.orderRepository = orderRepository;
    }
}
```

**Associated interview question:**
> "What is the difference between field injection and constructor injection?
> Why is one preferable over the other?"

**Expected answer to prepare:**
```
Constructor injection makes dependencies explicit,
enables final fields (immutability),
and facilitates unit testing without a Spring context.
Field injection hides dependencies and forces you to use
reflection for tests.
```

---

## US-004 — Fix Business Logic Leaks in Controllers

**As a** developer,
**I want** controllers to only contain HTTP logic,
**so that** we respect separation of responsibilities.

---

**Acceptance criteria:**

```
□ No business logic in controllers
□ Controllers fully delegate to services
□ Controllers only handle: input validation, service call, HTTP response
□ Functional behavior is identical before/after
```

**Concrete problem to solve:**

Find the stock check in `ProductController`.
Move it to `ProductService` or `OrderService` depending on context.
Document why in `DECISIONS.md`.

---

## US-005 — Introduce Pagination on List Endpoints

**As a** backend developer,
**I want** all list-returning endpoints to support pagination,
**so that** we avoid infinite responses that saturate memory in production.

---

**Acceptance criteria:**

```
□ GET /api/orders accepts ?page=0&size=20
□ GET /api/customers accepts ?page=0&size=20
□ GET /api/products accepts ?page=0&size=20
□ Response contains: content, totalElements, totalPages, currentPage
□ Default values are page=0, size=20 if not specified
```

**Concrete problem to solve:**

Spring Data provides `Pageable` and `Page<T>`.
The problem is mapping `Page<Entity>` to `Page<DTO>` cleanly.

Think about how to do this without AI before looking for the solution.

**What you learn:**
`Pageable`, `PageRequest`, `Page<T>`, generic mapping.

---

---

# EPIC 2 — Quality and Observability

**Objective:**
Before extracting services, we need to know what's happening in the system.
Migrating without observability is like navigating without instruments.

---

## US-006 — Add Integration Tests on Critical Endpoints

**As a** developer,
**I want** integration tests on Order endpoints,
**so that** I have a safety net before any migration.

---

**Acceptance criteria:**

```
□ Tests on POST /api/orders: nominal case, insufficient stock, non-existent customer
□ Tests on GET /api/orders/{id}: found, not found
□ Tests on PATCH /api/orders/{id}/status: valid and invalid transitions
□ Tests use H2 or Testcontainers PostgreSQL
□ mvn test passes without error
```

**Concrete problem to solve:**

Technology choice to document in `DECISIONS.md`:

```
Option A: In-memory H2
  + quick to configure
  - different behavior from PostgreSQL

Option B: Testcontainers with real PostgreSQL
  + identical to production
  - requires Docker at test time

Which to choose? Why?
```

**What you learn:**
`@SpringBootTest`, `@AutoConfigureMockMvc`, `MockMvc`, Testcontainers.

**Associated interview question:**
> "How do you test your Spring Boot APIs?"

---

## US-007 — Add Structured Logging

**As a** developer,
**I want** JSON structured logs with a correlation ID,
**so that** I can trace a request across multiple future services.

---

**Acceptance criteria:**

```
□ Logs are in JSON in prod profile
□ Each HTTP request generates a unique correlation ID
□ The correlation ID is propagated into all logs of the same request
□ Logs contain: timestamp, level, correlationId, message, service name
```

**Concrete problem to solve:**

Implement a `OncePerRequestFilter` that:
- generates a UUID if no `X-Correlation-ID` header
- puts it in the `MDC` (Mapped Diagnostic Context)
- propagates it in the HTTP response

**What you learn:**
MDC, HTTP filters, structured logging, distributed correlation.

---

## US-008 — Expose Actuator Metrics

**As an** ops engineer,
**I want** to access application metrics via Spring Actuator,
**so that** I can monitor the service state in production.

---

**Acceptance criteria:**

```
□ /actuator/health returns UP with DB details
□ /actuator/metrics is accessible
□ /actuator/info contains application version and name
□ Sensitive endpoints are protected (not accessible without auth)
□ A custom endpoint /actuator/orders-stats returns order count by status
```

**What you learn:**
Spring Actuator, custom metrics with `MeterRegistry`.

---

---

# EPIC 3 — Notification Service Extraction

**Objective:**
Extract the first service. We choose Notification because it's the least risky.
No critical logic. Tolerable failure. Perfect to start with.

---

## US-009 — Create the Notification Service Project

**As an** architect,
**I want** an independent Spring Boot service managing notifications,
**so that** I decouple notification sending from order processing.

---

**Acceptance criteria:**

```
□ New notification-service project with its own Maven structure
□ Its own database (or separate schema)
□ Exposes POST /api/notifications (internal use)
□ Persists each notification with: type, recipient, content, status, timestamp
□ Starts independently with docker-compose up notification-service
```

**Target directory structure:**

```
notification-service/
├── Dockerfile
├── pom.xml
└── src/main/java/com/legacy/notification/
    ├── NotificationApplication.java
    ├── controller/
    │   └── NotificationController.java
    ├── service/
    │   └── NotificationService.java
    ├── repository/
    │   └── NotificationRepository.java
    ├── entity/
    │   └── Notification.java
    └── dto/
        ├── NotificationRequest.java
        └── NotificationResponse.java
```

---

## US-010 — Make the Monolith Communicate with Notification Service via REST

**As a** developer,
**I want** the monolith to call notification-service via HTTP instead of the internal call,
**so that** I validate inter-service communication before introducing Kafka.

---

**Acceptance criteria:**

```
□ NotificationService in the monolith uses RestTemplate or WebClient
□ The notification-service URL is in application.yml (not hardcoded)
□ If notification-service is down, order processing continues
   (notification failure must not fail the order)
□ Notification failure is logged with the correlation ID
```

**Concrete problem to solve:**

This is where you encounter the first real distributed systems problem:

```
Question: What happens if notification-service takes 30 seconds to respond?
          Should the order wait?

Decision to document in DECISIONS.md:
- HTTP client timeout: what value?
- Behavior on failure: retry? ignore? dead letter?
```

**What you learn:**
RestTemplate, timeout management, resilience, temporal coupling.

**Associated interview question:**
> "What problems does synchronous communication between microservices introduce?"

---

## US-011 — Introduce Kafka Between Monolith and Notification Service

**As an** architect,
**I want** to replace the synchronous REST call with a Kafka event,
**so that** I completely decouple the monolith from the notification service.

---

**Acceptance criteria:**

```
□ A Kafka topic order-events is created
□ The monolith publishes an OrderStatusChangedEvent on every status change
□ notification-service consumes this topic and sends the notification
□ If notification-service is down, events accumulate in Kafka
□ On restart, notification-service processes missed events
```

**Concrete problem to solve:**

Event structure to define:

```json
{
  "eventId": "uuid",
  "eventType": "ORDER_STATUS_CHANGED",
  "occurredAt": "2024-01-15T10:30:00Z",
  "orderId": 123,
  "customerId": 456,
  "previousStatus": "PENDING",
  "newStatus": "CONFIRMED",
  "customerEmail": "client@example.com"
}
```

**Question to resolve before coding:**

```
Should we put the customer email in the event
or let notification-service fetch it itself?

Option A: Enrich the event (email included)
  + notification-service is autonomous
  - duplicated data, coupling to customer data

Option B: Minimal event (just IDs)
  + lightweight event
  - notification-service must call another service for the email

Document your choice in DECISIONS.md.
```

**What you learn:**
Kafka producer/consumer, JSON serialization, consumer groups, offset management.

---

## US-012 — Handle Kafka Consumer Errors

**As a** developer,
**I want** an error handling mechanism on the Kafka consumer,
**so that** a failing message doesn't block the entire consumer.

---

**Acceptance criteria:**

```
□ A failing message is retried 3 times with exponential backoff
□ After 3 failures, the message is sent to a order-events.DLT (Dead Letter Topic)
□ An alert is logged when a message arrives in DLT
□ The consumer continues processing subsequent messages after a failure
```

**What you learn:**
Dead Letter Topic, retry policy, `DefaultErrorHandler`, `DeadLetterPublishingRecoverer`.

**Associated interview question:**
> "How do you handle Kafka messages that fail processing?"

---

---

# EPIC 4 — Order Service Extraction

**Objective:**
Extract the most critical service. This is where the real migration begins.
Risk is high. Preparation must be thorough.

---

## US-013 — Define the Future Order Service API Contract

**As an** architect,
**I want** a complete OpenAPI contract before writing a single line of code,
**so that** all consumers are aligned before migration.

---

**Acceptance criteria:**

```
□ An order-service-api-contract.yaml file exists
□ It defines all endpoints with their request and response schemas
□ It defines all possible HTTP codes with their meaning
□ It is reviewed and validated before development starts
```

**What you learn:**
API-first design, OpenAPI 3, contract before implementation.

**Associated interview question:**
> "What is the API-first approach and why is it important in migration?"

---

## US-014 — Create the Order Service Project

**As a** developer,
**I want** an independent Spring Boot service managing orders,
**so that** I extract this responsibility from the monolith.

---

**Acceptance criteria:**

```
□ New order-service project with independent Maven structure
□ Its own PostgreSQL database (separate schema)
□ Implements exactly the contract defined in US-013
□ Publishes Kafka events for every state change
□ Integration tests present
```

---

## US-015 — Progressive Traffic Switching (Strangler Fig)

**As a** tech lead,
**I want** to progressively switch traffic from the monolith to order-service,
**so that** I never interrupt service in production.

---

**Acceptance criteria:**

```
□ A reverse proxy (Nginx or Spring Cloud Gateway) routes requests
□ By default, 100% of traffic goes to the monolith
□ A configuration allows switching x% to order-service
□ Both services can run simultaneously without conflict
□ A rollback plan is documented and tested
```

**Concrete problem to solve:**

```
If both services share the same database:
  → data ownership problem

If both services have separate databases:
  → data synchronization problem during coexistence

Document how you resolve this transition period.
```

**What you learn:**
Strangler fig pattern, feature flags, zero-downtime migration.

---

---

# EPIC 5 — Spring Batch — Migration and Industrialization

**Objective:**
The batch job runs inside the monolith. This is a problem because we can't scale it independently and it consumes resources in production.

---

## US-016 — Understand and Document the Existing Batch Job

**As a** developer,
**I want** to understand exactly what the current batch job does,
**so that** I can migrate it without losing functionality.

---

**Acceptance criteria:**

```
□ BATCH_DOCUMENTATION.md describes: input, processing, output, triggering
□ Edge cases are identified: what happens if the job stops midway?
□ Restart strategy is documented (restart vs full re-run)
□ Current performance is measured (execution time, data volume)
```

**Associated interview question:**
> "How does Spring Batch work? Explain the concepts of Job, Step, Reader, Processor, Writer."

**Answer to prepare:**
```
A Job is composed of Steps.
Each Step follows the Read-Process-Write pattern.
Spring Batch automatically manages checkpoints via the JobRepository.
On failure, the job can resume from the last checkpoint
without reprocessing already-processed data.
This is what we call restart capability.
```

---

## US-017 — Add Error Handling in the Batch Job

**As a** developer,
**I want** the batch job to handle errors line by line without stopping,
**so that** we process the maximum amount of data even with partial errors.

---

**Acceptance criteria:**

```
□ An errored line is logged and skipped (job doesn't stop)
□ The number of errored lines is configurable (skip limit)
□ An execution report is available after each run
□ If skip limit is exceeded, the job stops with FAILED
□ Skipped lines are written to a separate error file
```

**What you learn:**
`SkipPolicy`, `SkipListener`, `FaultTolerant step`, `JobExecutionListener`.

---

## US-018 — Extract the Batch into a Dedicated Service

**As an** architect,
**I want** the batch job to run in an independent service,
**so that** it doesn't impact production during runs.

---

**Acceptance criteria:**

```
□ New independent batch-service project
□ Can be triggered via Kafka message or internal REST call
□ Results published on a Kafka topic batch-results
□ The monolith no longer has any Spring Batch dependency
```

---

---

# EPIC 6 — API Versioning

**Objective:**
Currently all APIs are under `/api/`. Impossible to evolve the contract without breaking consumers.

---

## US-019 — Introduce Versioning on Order APIs

**As a** developer,
**I want** to version the Order APIs,
**so that** I can introduce changes without breaking existing clients.

---

**Acceptance criteria:**

```
□ New APIs are under /api/v2/orders
□ Old APIs /api/orders continue to work (deprecated)
□ v1 APIs return a header: Deprecation: true
□ Swagger documentation distinguishes v1 and v2
□ A v1 end-of-life plan is documented
```

**Concrete problem to solve:**

Three versioning strategies exist. Document your choice:

```
Option A: URL versioning       /api/v2/orders
Option B: Header versioning    Accept: application/vnd.api.v2+json
Option C: Param versioning     /api/orders?version=2

Advantages and disadvantages of each?
Which to choose for this context? Why?
```

**Associated interview question:**
> "How do you handle backward compatibility during an API evolution?"

---

## US-020 — Implement a Breaking Change Between v1 and v2

**As a** developer,
**I want** to modify the Order response structure in v2,
**so that** I practice a real breaking contract change.

---

**Acceptance criteria:**

```
□ In v1: the field is called "customerName" (string)
□ In v2: replaced by a "customer" object { id, name, email }
□ Both versions return correct data
□ Tests cover both versions
```

**What you learn:**
Concrete handling of breaking changes, version coexistence.

---

---

# EPIC 7 — Security

---

## US-021 — Audit the Current Security Configuration

**As a** developer,
**I want** to identify vulnerabilities in the current Security configuration,
**so that** I can fix them before exposing the services.

---

**Acceptance criteria:**

```
□ Each endpoint is documented with its required access level
□ Identified vulnerabilities are in TECHNICAL_DEBT.md
□ At minimum: verify CSRF, CORS, Actuator exposure, JWT expiration
```

**Questions to resolve:**

```
1. Is the JWT secret in application.yml committed to Git?
   → If yes, that's a critical vulnerability. How to fix?

2. Are /actuator endpoints public?
   → What's the risk if they are?

3. Does the JWT token have a reasonable expiration duration?
   → What's the right value and why?
```

---

## US-022 — Propagate Security Context Between Services

**As a** developer,
**I want** the user identity to be propagated from the monolith to microservices,
**so that** each service can apply its own authorization rules.

---

**Acceptance criteria:**

```
□ The JWT token is transmitted in the Authorization header of inter-service calls
□ notification-service validates the token (or trusts the internal network?)
□ The validation decision is documented in DECISIONS.md
```

**Concrete problem to solve:**

```
Important architectural question:

In a network of internal microservices,
should we validate the JWT in each service
or trust the calling service?

Option A: Zero trust — each service validates the JWT
  + maximum security
  - coupling to auth mechanism, overhead

Option B: Trust the network — only the gateway validates
  + simplicity
  - if one service is compromised, everything is compromised

What does an API Gateway bring here?
```

---

---

# EPIC 8 — CI/CD and Industrialization

---

## US-023 — GitLab CI Pipeline for the Monolith

**As a** developer,
**I want** a complete CI/CD pipeline for the monolith,
**so that** I can automate verifications and deployments.

---

**Acceptance criteria:**

```
□ Stage test     : mvn test with JUnit report
□ Stage quality  : minimum 60% coverage check
□ Stage build    : mvn package, producing the jar
□ Stage docker   : build and push image to registry
□ Stage deploy   : automatic staging deployment
□ Stage prod     : manual production deployment (when: manual)
□ Rollback documented: how to revert if deploy fails?
```

**Concrete problem to solve:**

```
How to prevent deployment if tests fail?
How to store secrets (DB password, JWT secret)
in GitLab CI without committing them?

→ GitLab CI Variables
→ Difference between Variable and Secret in GitLab?
```

**What you learn:**
`.gitlab-ci.yml`, stages, artifacts, environment variables, conditional deployment.

---

## US-024 — Rollback Strategy

**As an** ops engineer,
**I want** to be able to revert to the previous version in under 5 minutes,
**so that** I limit the impact of a problematic deployment.

---

**Acceptance criteria:**

```
□ The rollback procedure is documented in RUNBOOK.md
□ The rollback is testable without going to production
□ Docker images are tagged with the commit number (not just "latest")
□ The pipeline can be triggered on a previous tag to redeploy
```

**Associated interview question:**
> "What do you do concretely if a deployment breaks production?"

**Answer to structure:**
```
1. Stabilize: immediate rollback without investigation
2. Communicate: inform stakeholders
3. Investigate: analyze logs with the correlation ID
4. Fix: fix forward or fix the problem
5. Post-mortem: documented RCA to prevent recurrence
```

---

---

# EPIC 9 — Kubernetes

---

## US-025 — Write Kubernetes Manifests for the Monolith

**As a** developer,
**I want** Kubernetes manifests to deploy the monolith,
**so that** I understand production deployment primitives.

---

**Acceptance criteria:**

```
□ Deployment with at least 2 replicas
□ Service of type ClusterIP
□ ConfigMap for non-sensitive configuration
□ Secret for credentials (DB password, JWT secret)
□ Resource limits and requests defined (CPU and memory)
□ Liveness probe and Readiness probe configured
□ Application starts cleanly on Minikube or Kind
```

**Concrete problem to solve:**

```
What is the difference between Liveness and Readiness probes?

Liveness  → "is the process alive?"
            if failed: Kubernetes restarts the pod

Readiness → "is the service ready to receive traffic?"
            if failed: Kubernetes removes the pod from the load balancer
            but does not restart it

→ For a Spring Boot app with Flyway, why
  is the Readiness probe crucial at startup?
```

---

## US-026 — Configure a Rolling Update

**As an** ops engineer,
**I want** updates to deploy progressively,
**so that** availability is maintained during deployments.

---

**Acceptance criteria:**

```
□ Strategy type: RollingUpdate configured
□ maxSurge: 1 and maxUnavailable: 0 (zero downtime)
□ Behavior is observable during a simulated deployment
□ Kubernetes rollback is tested: kubectl rollout undo
```

**What you learn:**
Rolling update, Recreate strategy, `kubectl rollout status`, `kubectl rollout undo`.

---

---

# DECISIONS.md — Template to Use

Create this file at the root. Fill it in for every technical decision.

```markdown
# Architecture Decision Records

## ADR-001 — [Decision Title]

**Date:** DD/MM/YYYY
**Status:** PROPOSED / ACCEPTED / DEPRECATED

### Context
What situation led us to make this decision?

### Problem
What specific question needed to be resolved?

### Options Considered
1. Option A — advantages / disadvantages
2. Option B — advantages / disadvantages

### Decision
Which option was chosen and why?

### Consequences
What does this decision imply going forward?
What doors does it close? What doors does it open?
```

---

# Learning Journal — Daily Template

```markdown
## Journal — DD/MM/YYYY

**Story worked on:** US-XXX

**What I did:**

**Problem encountered:**

**How I resolved it:**

**What I now understand that I didn't understand before:**

**Question I still couldn't answer confidently out loud:**

**What I can now explain clearly:**
```

---

# Tracking Table

```
EPIC    STORY   TITLE                                    STATUS
------  ------  ---------------------------------------  ----------
EP1     US-001  Map internal dependencies                □ To do
EP1     US-002  Document technical debt                  □ To do
EP1     US-003  Fix dependency injection                 □ To do
EP1     US-004  Business logic outside controllers       □ To do
EP1     US-005  Pagination on lists                      □ To do
EP2     US-006  Integration tests on endpoints           □ To do
EP2     US-007  Structured logs + correlation ID         □ To do
EP2     US-008  Actuator metrics                         □ To do
EP3     US-009  Create notification-service              □ To do
EP3     US-010  REST inter-service communication         □ To do
EP3     US-011  Kafka between monolith and notif         □ To do
EP3     US-012  Dead Letter Topic                        □ To do
EP4     US-013  Order service API contract               □ To do
EP4     US-014  Create order-service                     □ To do
EP4     US-015  Progressive switch strangler fig         □ To do
EP5     US-016  Document batch job                       □ To do
EP5     US-017  Batch error handling                     □ To do
EP5     US-018  Extract batch-service                    □ To do
EP6     US-019  Order API versioning                     □ To do
EP6     US-020  Breaking change v1 to v2                 □ To do
EP7     US-021  Security audit                           □ To do
EP7     US-022  Security context propagation             □ To do
EP8     US-023  GitLab CI pipeline                       □ To do
EP8     US-024  Rollback strategy                        □ To do
EP9     US-025  Kubernetes manifests                     □ To do
EP9     US-026  Rolling update                           □ To do
```
