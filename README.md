# Order Management System — Legacy Modernization Project

> Projet personnel de préparation à une mission backend Java sur migration et évolution d'API.
> Objectif : maîtriser une stack complète dans un contexte de modernisation d'un système existant.

---

## Contexte

Ce dépôt contient un système de gestion de commandes initialement développé comme un **monolithe legacy**.

Le projet sert de terrain d'entraînement pour pratiquer :

- l'audit et la stabilisation d'un code existant,
- la modularisation progressive,
- l'évolution d'APIs avec rétrocompatibilité,
- l'intégration de messaging événementiel,
- l'industrialisation via CI/CD et conteneurisation.

L'approche retenue est celle du **monolithe modulaire**, avec ouverture documentée vers une extraction en microservices si les signaux le justifient (voir `docs/ARCHITECTURE_DECISION.md`).

---

## Stack technique

| Domaine          | Technologie                      |
|------------------|----------------------------------|
| Langage          | Java 17                          |
| Framework        | Spring Boot 3                    |
| Batch            | Spring Batch                     |
| API              | REST                             |
| Base de données  | PostgreSQL                       |
| Messaging        | Apache Kafka                     |
| Build            | Maven                            |
| Conteneurisation | Docker, Docker Compose           |
| Orchestration    | Kubernetes (en préparation)      |
| CI/CD            | GitLab CI, Jenkins               |

---

## Démarrage rapide

### Prérequis

- Java 17+
- Maven 3.9+
- Docker et Docker Compose

### Lancer l'environnement local

```bash
# Démarrer les dépendances (PostgreSQL, Kafka)
docker compose up -d

# Compiler le projet
./mvnw clean install

# Lancer l'application
./mvnw spring-boot:run
```

L'application est disponible sur `http://localhost:8080`.
Swagger UI : `http://localhost:8080/swagger-ui.html`.

---

## Structure du projet

```
.
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/company/oms/
│   │   │       ├── order/          Module commandes
│   │   │       ├── customer/       Module clients
│   │   │       ├── notification/   Module notifications
│   │   │       ├── batch/          Jobs Spring Batch
│   │   │       └── common/         Code transverse
│   │   └── resources/
│   └── test/
├── docs/                           Documentation projet
├── docker-compose.yml              Environnement local
├── Dockerfile                      Image applicative
└── pom.xml
```

---

## Documentation

Le dossier `docs/` contient les documents qui accompagnent l'évolution du projet.

| Document                          | Contenu                                       |
|-----------------------------------|-----------------------------------------------|
| `BACKLOG.md`                      | User stories organisées par epic              |
| `ARCHITECTURE_DECISION.md`        | Décisions architecturales et justifications   |
| `DECISIONS.md`                    | Journal des décisions techniques au fil de l'eau |
| `REASONING_FRAMEWORK.md`          | Framework personnel de raisonnement technique |
| `LEARNING_JOURNAL.md`             | Journal d'apprentissage, difficultés, solutions |

---

## Méthodologie de travail

Le projet est traité comme une mission professionnelle simulée :

- les évolutions sont découpées en **user stories**,
- chaque story respecte une **Definition of Done** stricte,
- les décisions techniques sont **documentées** dans `DECISIONS.md`,
- chaque difficulté rencontrée est consignée dans `LEARNING_JOURNAL.md`.

### Definition of Done

Une story est terminée quand :

```
□ Le code compile sans warnings
□ Le comportement est vérifiable manuellement (curl ou Swagger)
□ La décision technique est documentée
□ Je peux expliquer à voix haute ce que j'ai fait et pourquoi
□ J'ai consigné un problème rencontré et sa solution
```

---

## Roadmap

```
EPIC 1  Audit et stabilisation du monolithe       En cours
EPIC 2  Qualité et observabilité                  À venir
EPIC 3  Modularisation — notification             À venir
EPIC 4  Modularisation — order                    À venir
EPIC 5  Messaging événementiel avec Kafka         À venir
EPIC 6  Migration Spring Batch                    À venir
EPIC 7  API versioning et contrat                 À venir
EPIC 8  CI/CD et industrialisation                À venir
EPIC 9  Kubernetes — préparation production       À venir
```

Détail complet dans `docs/BACKLOG.md`.

---

## Objectifs d'apprentissage

À l'issue du projet, je dois être capable de :

- auditer un code legacy et identifier sa dette technique,
- découper un monolithe en modules cohérents avec frontières claires,
- faire évoluer une API sans casser les consommateurs existants,
- intégrer un système de messaging asynchrone et gérer ses cas d'erreur,
- industrialiser une application via pipeline CI/CD,
- déployer une application sur Kubernetes avec stratégie de rollout,
- justifier chaque choix technique avec un raisonnement structuré.

---

## Licence

Projet personnel à but pédagogique. Non destiné à un usage en production.
