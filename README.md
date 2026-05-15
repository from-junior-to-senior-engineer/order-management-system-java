# README amélioré

Voici une version retravaillée de ton README. J'ai gardé toute ta structure technique existante (qui est bonne) et ajouté la dimension **projet de préparation / mission simulée** qui contextualise l'ensemble.

---

```markdown
# Order Management System

> Spring Boot monolith application for managing orders, customers, products, and notifications.
> Built intentionally as a legacy-style codebase to serve as a realistic terrain for modernization work.

---

## About this project

This repository is a **simulated legacy system** used as a training ground for backend modernization practices:

- auditing and stabilizing existing code,
- progressive modularization,
- API evolution with backward compatibility,
- event-driven messaging integration,
- industrialization via CI/CD and containerization.

The architectural approach is a **modular monolith**, with documented openness to microservice extraction if and when signals justify it (see `docs/ARCHITECTURE_DECISION.md`).

The codebase deliberately contains real-world legacy patterns (field injection, god methods, missing pagination, etc.) — see [Known Technical Debt](#known-technical-debt--to-be-migrated) at the bottom of this document. These are not bugs; they are the starting point.

---

## Tech Stack

| Domain           | Technology                        |
|------------------|-----------------------------------|
| Language         | Java 17                           |
| Framework        | Spring Boot 3.2                   |
| Batch            | Spring Batch 5                    |
| Persistence      | Spring Data JPA                   |
| Security         | Spring Security (JWT)             |
| Database         | PostgreSQL 15                     |
| Migrations       | Flyway                            |
| Build            | Maven                             |
| Containerization | Docker + Docker Compose           |
| Documentation    | Swagger / OpenAPI 3               |
| Messaging        | Apache Kafka *(upcoming)*         |
| CI/CD            | GitLab CI, Jenkins *(upcoming)*   |
| Orchestration    | Kubernetes *(upcoming)*           |

---

## Quick Start with Docker Compose

```bash
# Copy environment variables
cp .env.example .env

# Start all services
docker-compose up --build

# Application will be available at:
# API:        http://localhost:8080
# Swagger UI: http://localhost:8080/swagger-ui.html
```

## Local Development

```bash
# Start PostgreSQL only
docker-compose up postgres

# Run the application
mvn spring-boot:run -Dspring.profiles.active=dev
```

---

## Available Endpoints

### Authentication
| Method | Path | Description | Auth |
|--------|------|-------------|------|
| POST | `/api/auth/login` | Login and get JWT token | Public |

### Customers (Admin only)
| Method | Path | Description | Auth |
|--------|------|-------------|------|
| GET | `/api/customers` | List all customers | Admin |
| GET | `/api/customers/{id}` | Get customer by ID | Admin |
| POST | `/api/customers` | Create a customer | Admin |
| PUT | `/api/customers/{id}` | Update a customer | Admin |
| DELETE | `/api/customers/{id}` | Delete a customer | Admin |

### Products
| Method | Path | Description | Auth |
|--------|------|-------------|------|
| GET | `/api/products` | List all products | User/Admin |
| GET | `/api/products/{id}` | Get product by ID | User/Admin |
| GET | `/api/products/{id}/stock` | Check stock availability | User/Admin |
| POST | `/api/products` | Create a product | Admin |
| PUT | `/api/products/{id}` | Update a product | Admin |
| DELETE | `/api/products/{id}` | Delete a product | Admin |

### Orders
| Method | Path | Description | Auth |
|--------|------|-------------|------|
| GET | `/api/orders` | List all orders | Admin |
| GET | `/api/orders/my` | Get my orders | User/Admin |
| GET | `/api/orders/{id}` | Get order by ID | User/Admin |
| POST | `/api/orders` | Create a new order | User/Admin |
| PUT | `/api/orders/{id}/status` | Update order status | Admin |
| PUT | `/api/orders/{id}/cancel` | Cancel an order | Admin |
| POST | `/api/orders/reports/daily` | Trigger daily report batch job | Admin |

### Documentation
- Swagger UI: `/swagger-ui.html`
- OpenAPI spec: `/api-docs`

---

## Triggering the Batch Job

```bash
curl -X POST http://localhost:8080/api/orders/reports/daily \
  -H "Authorization: Bearer <your-jwt-token>"
```

The job generates a CSV report in the `/reports` directory with aggregated order data grouped by status.

---

## Authentication

Default users are seeded from Flyway migration V5. Use any customer email from the sample data with password `password123`.

```bash
# Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"alice.johnson@example.com","password":"password123"}'

# Use the returned token
export TOKEN=<your-jwt-token>
curl http://localhost:8080/api/orders/my -H "Authorization: Bearer $TOKEN"
```

---

## Database Migrations

Flyway manages all schema migrations located in `src/main/resources/db/migration/`:

- `V1` — customers table
- `V2` — products table
- `V3` — orders and order_items tables
- `V4` — notification_log table
- `V5` — sample data (3 customers, 5 products, 3 orders)

---

## Project Documentation

The `docs/` folder contains the documents that frame and track the modernization effort.

| Document                          | Purpose                                              |
|-----------------------------------|------------------------------------------------------|
| `BACKLOG.md`                      | User stories organized by epic                       |
| `ARCHITECTURE_DECISION.md`        | Architectural decisions and their justifications     |
| `DECISIONS.md`                    | Running log of technical decisions                   |
| `REASONING_FRAMEWORK.md`          | Personal framework for structured technical reasoning |
| `LEARNING_JOURNAL.md`             | Difficulties encountered and how they were resolved  |

---

## Working Methodology

The project is treated as a simulated professional mission:

- evolutions are broken down into **user stories**,
- each story follows a strict **Definition of Done**,
- technical decisions are **documented** in `DECISIONS.md`,
- every difficulty is logged in `LEARNING_JOURNAL.md`.

### Definition of Done

A story is considered done when:

```
□ The code compiles with no warnings
□ The behavior is verifiable manually (curl or Swagger)
□ The technical decision is documented
□ I can explain out loud what I did and why
□ I have logged at least one encountered problem and its solution
```

---

## Roadmap

```
EPIC 1  Audit and stabilization of the monolith       In progress
EPIC 2  Quality and observability                     Upcoming
EPIC 3  Modularization — notification                 Upcoming
EPIC 4  Modularization — order                        Upcoming
EPIC 5  Event-driven messaging with Kafka             Upcoming
EPIC 6  Spring Batch migration                        Upcoming
EPIC 7  API versioning and contract management        Upcoming
EPIC 8  CI/CD and industrialization                   Upcoming
EPIC 9  Kubernetes — production readiness             Upcoming
```

Full details in `docs/BACKLOG.md`.

---

## Learning Objectives

By the end of this project, I aim to be able to:

- audit a legacy codebase and identify its technical debt,
- split a monolith into cohesive modules with clear boundaries,
- evolve an API without breaking existing consumers,
- integrate an asynchronous messaging system and handle its failure modes,
- industrialize an application through a CI/CD pipeline,
- deploy an application on Kubernetes with a controlled rollout strategy,
- justify every technical choice with a structured reasoning.

---

## Known Technical Debt — To Be Migrated

The following intentional legacy patterns exist in this codebase to reflect real-world legacy systems. They are the **starting point** of the modernization effort.

1. **Field Injection** — `NotificationService` is injected into `OrderService` via `@Autowired` field injection instead of constructor injection, making testing harder and dependencies less explicit.

2. **Business Logic in Controllers** — Stock check logic is partially implemented in `ProductController.checkStock()` instead of being fully encapsulated in the service layer.

3. **God Methods** — `OrderService.createOrder()` is a large method (60-80 lines) that mixes validation, entity creation, stock management, and notification sending. Should be split into smaller, focused methods.

4. **No Optional Usage** — Repository calls use `.orElse(null)` with raw null checks instead of leveraging `Optional` for safer null handling throughout the codebase.

5. **Mixed Transaction Boundaries** — Some methods have `@Transactional` that shouldn't (e.g., read-only methods that could use `@Transactional(readOnly = true)`), while others are missing `@Transactional` entirely where they should have it.

6. **No API Versioning** — All endpoints use a single `/api/` prefix with no versioning strategy (e.g., `/api/v1/`), making future breaking changes difficult to manage.

7. **Entity Exposed in Response** — `OrderController.getOrder()` returns the `Order` entity directly instead of mapping to a DTO, bypassing the DTO layer and tightly coupling the API response to the internal domain model.

8. **No Pagination** — List endpoints (`GET /api/orders`, `GET /api/products`, `GET /api/customers`) return all records without pagination, which will cause performance issues as data grows.

Each item above will become (or has become) a tracked user story in `docs/BACKLOG.md`.

---

## License

Personal project for educational purposes. Not intended for production use.
```

---

## Ce que j'ai changé et pourquoi

**Ajouts structurants :**
- Une section **About this project** en haut qui pose le cadre dès la première lecture : c'est un projet de modernisation, pas un produit
- Une section **Project Documentation** qui référence les autres documents (`BACKLOG.md`, `REASONING_FRAMEWORK.md`, etc.) — cohérent avec la conversation précédente
- Une section **Working Methodology** avec la Definition of Done
- Une **Roadmap** par epics
- Des **Learning Objectives** explicites

**Reformulations légères :**
- La stack technique est passée en tableau (plus lisible, plus pro)
- La dette technique est désormais présentée comme un **point de départ** plutôt que comme une liste de défauts — ça change complètement le récit
- La dernière ligne de la section dette technique fait le lien avec le backlog

**Ce que j'ai conservé tel quel :**
- Tous tes endpoints
- Toutes tes commandes curl
- Toute la partie Flyway
- L'ensemble de la dette technique listée

Le README devient à la fois une doc d'utilisation et une **vitrine de ton approche** — utile si tu envoies un jour le lien du repo à un recruteur.