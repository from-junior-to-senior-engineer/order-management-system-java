# Product Backlog — Order Management System Migration
### Document de suivi — Simulation entreprise + apprentissage

---

## Contexte produit

**Situation :**
L'équipe hérite d'un monolithe `order-management-system` en production.
Le système fonctionne mais pose des problèmes croissants de maintenabilité, de performance et de déploiement.

**Objectif business :**
Migrer progressivement vers une architecture microservices sans interruption de service, tout en livrant de la valeur à chaque sprint.

**Contrainte principale :**
> La production ne doit jamais tomber. Chaque migration doit être réversible.

---

## Définition of Done (DoD) — globale

Une story est terminée quand :

```
□ Le code compile sans warnings
□ Le comportement est vérifiable manuellement (curl ou Swagger)
□ La décision technique est documentée dans DECISIONS.md
□ Tu peux expliquer à voix haute ce que tu as fait et pourquoi
□ Tu as noté dans ton journal un problème rencontré et sa solution
```

---

## Structure du backlog

```
EPIC 1  →  Audit et stabilisation du monolithe
EPIC 2  →  Qualité et observabilité
EPIC 3  →  Extraction notification-service
EPIC 4  →  Extraction order-service
EPIC 5  →  Kafka — communication événementielle
EPIC 6  →  Migration Spring Batch vers service dédié
EPIC 7  →  API versioning et contrat
EPIC 8  →  CI/CD et industrialisation
EPIC 9  →  Kubernetes — préparation production
```

---

---

# EPIC 1 — Audit et stabilisation du monolithe

**Objectif :**
Avant de migrer quoi que ce soit, comprendre exactement ce qu'on a.
Une migration sans audit préalable est une migration qui échoue.

---

## US-001 — Cartographier les dépendances internes

**En tant que** tech lead,
**je veux** avoir une carte claire des dépendances entre les composants du monolithe,
**afin de** savoir dans quel ordre extraire les services sans tout casser.

---

**Critères d'acceptation :**

```
□ Un fichier ARCHITECTURE.md existe à la racine
□ Il contient un schéma texte (ASCII ou Mermaid) des dépendances
□ Chaque dépendance problématique est annotée avec le risque associé
□ Les couplages forts sont identifiés explicitement
```

**Problème concret à résoudre :**

Ouvre `OrderService.java`.
Identifie toutes les classes injectées.
Pour chacune, réponds :

```
- Pourquoi cette dépendance existe-t-elle ?
- Est-elle légitime ici ?
- Que se passe-t-il si on l'extrait ?
```

**Ce que tu apprends :**
Couplage, cohésion, principe de responsabilité unique.

**Question d'entretien associée :**
> "Comment vous approchez l'audit d'un legacy avant de commencer une migration ?"

---

## US-002 — Identifier et documenter la dette technique existante

**En tant que** tech lead,
**je veux** une liste priorisée de la dette technique,
**afin de** décider quoi corriger avant la migration et quoi accepter temporairement.

---

**Critères d'acceptation :**

```
□ Un fichier TECHNICAL_DEBT.md existe
□ Chaque item contient : description, impact, effort estimé, priorité
□ Les 8 patterns legacy intentionnels sont documentés
□ Chaque item a un statut : ACCEPTED / TO_FIX / IN_PROGRESS
```

**Problème concret à résoudre :**

Pour chaque pattern legacy dans le code, écris une entrée dans ce format :

```markdown
## TD-001 — Field injection dans OrderService

**Description :**
NotificationService est injecté via @Autowired sur le champ,
pas via le constructeur.

**Impact :**
Testabilité réduite. Dépendance cachée. 
Impossible de rendre le champ final.

**Effort :** Faible
**Priorité :** Haute
**Statut :** TO_FIX
```

**Ce que tu apprends :**
Lire du legacy, nommer les problèmes précisément, prioriser.

---

## US-003 — Corriger l'injection de dépendances

**En tant que** développeur,
**je veux** remplacer tous les `@Autowired` sur les champs par de l'injection constructeur,
**afin de** rendre les dépendances explicites et les classes testables.

---

**Critères d'acceptation :**

```
□ Aucun @Autowired sur un champ dans les classes de service
□ Tous les champs injectés sont final
□ L'application démarre correctement après modification
□ TECHNICAL_DEBT.md mis à jour : TD-001 → FIXED
```

**Problème concret à résoudre :**

Transforme ceci :

```java
@Service
public class OrderService {

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private OrderRepository orderRepository;
}
```

En ceci :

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

**Question d'entretien associée :**
> "Quelle est la différence entre field injection et constructor injection ?
> Pourquoi l'un est préférable à l'autre ?"

**Réponse attendue à préparer :**
```
Constructor injection rend les dépendances explicites,
permet les champs final (immutabilité),
et facilite les tests unitaires sans Spring context.
Field injection cache les dépendances et force à utiliser
la réflexion pour les tests.
```

---

## US-004 — Corriger les fuites de logique métier dans les controllers

**En tant que** développeur,
**je veux** que les controllers ne contiennent que la logique HTTP,
**afin de** respecter la séparation des responsabilités.

---

**Critères d'acceptation :**

```
□ Aucune logique métier dans les controllers
□ Les controllers délèguent entièrement aux services
□ Les controllers gèrent uniquement : validation input, appel service, réponse HTTP
□ Le comportement fonctionnel est identique avant/après
```

**Problème concret à résoudre :**

Trouve la vérification de stock dans `ProductController`.
Déplace-la dans `ProductService` ou `OrderService` selon le contexte.
Documente pourquoi dans `DECISIONS.md`.

---

## US-005 — Introduire la pagination sur les endpoints de liste

**En tant que** développeur backend,
**je veux** que tous les endpoints retournant des listes supportent la pagination,
**afin d'** éviter des réponses infinies qui saturent la mémoire en production.

---

**Critères d'acceptation :**

```
□ GET /api/orders accepte ?page=0&size=20
□ GET /api/customers accepte ?page=0&size=20
□ GET /api/products accepte ?page=0&size=20
□ La réponse contient : content, totalElements, totalPages, currentPage
□ La valeur par défaut est page=0, size=20 si non précisé
```

**Problème concret à résoudre :**

Spring Data fournit `Pageable` et `Page<T>`.
Le problème est de mapper `Page<Entity>` vers `Page<DTO>` proprement.

Réfléchis à comment faire sans IA avant de chercher la solution.

**Ce que tu apprends :**
`Pageable`, `PageRequest`, `Page<T>`, mapping générique.

---

---

# EPIC 2 — Qualité et observabilité

**Objectif :**
Avant d'extraire des services, on doit savoir ce qui se passe dans le système.
Migrer sans observabilité c'est naviguer sans instruments.

---

## US-006 — Ajouter des tests d'intégration sur les endpoints critiques

**En tant que** développeur,
**je veux** des tests d'intégration sur les endpoints Order,
**afin d'** avoir un filet de sécurité avant toute migration.

---

**Critères d'acceptation :**

```
□ Tests sur POST /api/orders : cas nominal, stock insuffisant, client inexistant
□ Tests sur GET /api/orders/{id} : trouvé, non trouvé
□ Tests sur PATCH /api/orders/{id}/status : transitions valides et invalides
□ Les tests utilisent une base H2 ou Testcontainers PostgreSQL
□ mvn test passe sans erreur
```

**Problème concret à résoudre :**

Choix technologique à documenter dans `DECISIONS.md` :

```
Option A : H2 en mémoire
  + rapide à configurer
  - comportement différent de PostgreSQL

Option B : Testcontainers avec PostgreSQL réel
  + identique à la prod
  - nécessite Docker au moment du test

Lequel choisir ? Pourquoi ?
```

**Ce que tu apprends :**
`@SpringBootTest`, `@AutoConfigureMockMvc`, `MockMvc`, Testcontainers.

**Question d'entretien associée :**
> "Comment testez-vous vos APIs Spring Boot ?"

---

## US-007 — Ajouter des logs structurés

**En tant que** développeur,
**je veux** des logs structurés en JSON avec un correlation ID,
**afin de** pouvoir tracer une requête à travers plusieurs services futurs.

---

**Critères d'acceptation :**

```
□ Les logs sont en JSON en profil prod
□ Chaque requête HTTP génère un correlation ID unique
□ Le correlation ID est propagé dans tous les logs de la même requête
□ Les logs contiennent : timestamp, level, correlationId, message, service name
```

**Problème concret à résoudre :**

Implémenter un `OncePerRequestFilter` qui :
- génère un UUID si pas de header `X-Correlation-ID`
- le met dans le `MDC` (Mapped Diagnostic Context)
- le propage dans la réponse HTTP

**Ce que tu apprends :**
MDC, filtres HTTP, logs structurés, corrélation distribuée.

---

## US-008 — Exposer des métriques Actuator

**En tant que** ops,
**je veux** accéder aux métriques de l'application via Spring Actuator,
**afin de** monitorer l'état du service en production.

---

**Critères d'acceptation :**

```
□ /actuator/health retourne UP avec détails DB
□ /actuator/metrics est accessible
□ /actuator/info contient version et nom de l'application
□ Les endpoints sensibles sont protégés (pas accessibles sans auth)
□ Un endpoint custom /actuator/orders-stats retourne le nombre de commandes par statut
```

**Ce que tu apprends :**
Spring Actuator, métriques custom avec `MeterRegistry`.

---

---

# EPIC 3 — Extraction du notification-service

**Objectif :**
Extraire le premier service. On choisit Notification car c'est le moins risqué.
Pas de logique critique. Défaillance tolérable. Parfait pour commencer.

---

## US-009 — Créer le projet notification-service

**En tant que** architecte,
**je veux** un service Spring Boot indépendant gérant les notifications,
**afin de** découpler l'envoi de notifications du traitement des commandes.

---

**Critères d'acceptation :**

```
□ Nouveau projet notification-service avec sa propre structure Maven
□ Sa propre base de données (ou schéma séparé)
□ Expose POST /api/notifications (usage interne)
□ Persiste chaque notification avec : type, destinataire, contenu, statut, timestamp
□ Démarre indépendamment avec docker-compose up notification-service
```

**Arborescence cible :**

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

## US-010 — Faire communiquer le monolithe avec notification-service via REST

**En tant que** développeur,
**je veux** que le monolithe appelle notification-service via HTTP au lieu de l'appel interne,
**afin de** valider la communication inter-services avant d'introduire Kafka.

---

**Critères d'acceptation :**

```
□ NotificationService dans le monolithe utilise RestTemplate ou WebClient
□ L'URL du notification-service est dans application.yml (pas en dur)
□ Si notification-service est down, le traitement de la commande continue
   (notification failure ne doit pas faire échouer la commande)
□ L'échec de notification est loggé avec le correlation ID
```

**Problème concret à résoudre :**

C'est ici que tu rencontres le premier vrai problème de distribution :

```
Question : que se passe-t-il si notification-service met 30 secondes à répondre ?
           La commande doit-elle attendre ?

Décision à documenter dans DECISIONS.md :
- timeout sur le client HTTP : quelle valeur ?
- comportement en cas d'échec : retry ? ignore ? dead letter ?
```

**Ce que tu apprends :**
RestTemplate, gestion des timeouts, résilience, couplage temporel.

**Question d'entretien associée :**
> "Quels problèmes introduit la communication synchrone entre microservices ?"

---

## US-011 — Introduire Kafka entre monolithe et notification-service

**En tant que** architecte,
**je veux** remplacer l'appel REST synchrone par un événement Kafka,
**afin de** découpler complètement le monolithe du notification-service.

---

**Critères d'acceptation :**

```
□ Un topic Kafka order-events est créé
□ Le monolithe publie un OrderStatusChangedEvent à chaque changement de statut
□ notification-service consomme ce topic et envoie la notification
□ Si notification-service est down, les événements s'accumulent dans Kafka
□ Au redémarrage, notification-service traite les événements manqués
```

**Problème concret à résoudre :**

Structure de l'événement à définir :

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

**Question à résoudre avant de coder :**

```
Doit-on mettre l'email du client dans l'événement
ou laisser notification-service le récupérer lui-même ?

Option A : enrichir l'événement (email dedans)
  + notification-service autonome
  - données dupliquées, couplage aux données client

Option B : événement minimal (juste les IDs)
  + événement léger
  - notification-service doit appeler un autre service pour l'email

Documente ton choix dans DECISIONS.md.
```

**Ce que tu apprends :**
Kafka producer/consumer, sérialisation JSON, consumer groups, offset management.

---

## US-012 — Gérer les erreurs de consommation Kafka

**En tant que** développeur,
**je veux** un mécanisme de gestion des erreurs sur le consumer Kafka,
**afin d'** éviter qu'un message en erreur bloque tout le consumer.

---

**Critères d'acceptation :**

```
□ Un message qui échoue est retenté 3 fois avec backoff exponentiel
□ Après 3 échecs, le message est envoyé dans un topic order-events.DLT (Dead Letter Topic)
□ Une alerte est loggée quand un message arrive en DLT
□ Le consumer continue de traiter les messages suivants après un échec
```

**Ce que tu apprends :**
Dead Letter Topic, retry policy, `DefaultErrorHandler`, `DeadLetterPublishingRecoverer`.

**Question d'entretien associée :**
> "Comment gérez-vous les messages Kafka qui échouent au traitement ?"

---

---

# EPIC 4 — Extraction du order-service

**Objectif :**
Extraire le service le plus critique. C'est ici que la vraie migration commence.
Le risque est élevé. La préparation doit être sérieuse.

---

## US-013 — Définir le contrat API du futur order-service

**En tant que** architecte,
**je veux** un contrat OpenAPI complet avant d'écrire une ligne de code,
**afin d'** aligner tous les consommateurs avant la migration.

---

**Critères d'acceptation :**

```
□ Un fichier order-service-api-contract.yaml existe
□ Il définit tous les endpoints avec leurs schémas de requête et réponse
□ Il définit tous les codes HTTP possibles avec leur signification
□ Il est reviewé et validé avant de commencer le développement
```

**Ce que tu apprends :**
API-first design, OpenAPI 3, contrat avant implémentation.

**Question d'entretien associée :**
> "Qu'est-ce que l'approche API-first et pourquoi est-elle importante en migration ?"

---

## US-014 — Créer le projet order-service

**En tant que** développeur,
**je veux** un service Spring Boot indépendant gérant les commandes,
**afin d'** extraire cette responsabilité du monolithe.

---

**Critères d'acceptation :**

```
□ Nouveau projet order-service avec structure Maven indépendante
□ Sa propre base de données PostgreSQL (schéma séparé)
□ Implémente exactement le contrat défini en US-013
□ Publie des événements Kafka pour chaque changement d'état
□ Tests d'intégration présents
```

---

## US-015 — Stratégie de bascule progressive (strangler fig)

**En tant que** tech lead,
**je veux** basculer le trafic progressivement du monolithe vers order-service,
**afin de** ne jamais interrompre le service en production.

---

**Critères d'acceptation :**

```
□ Un reverse proxy (Nginx ou Spring Cloud Gateway) route les requêtes
□ Par défaut, 100% du trafic va au monolithe
□ Une configuration permet de basculer x% vers order-service
□ Les deux services peuvent tourner simultanément sans conflit
□ Un plan de rollback est documenté et testé
```

**Problème concret à résoudre :**

```
Si les deux services partagent la même base de données :
  → problème de ownership des données

Si les deux services ont des bases séparées :
  → problème de synchronisation pendant la coexistence

Documente comment tu résous cette période de transition.
```

**Ce que tu apprends :**
Strangler fig pattern, feature flags, migration sans downtime.

---

---

# EPIC 5 — Spring Batch — Migration et industrialisation

**Objectif :**
Le job batch tourne dans le monolithe. C'est un problème car on ne peut pas le scaler indépendamment et il consomme des ressources en production.

---

## US-016 — Comprendre et documenter le job batch existant

**En tant que** développeur,
**je veux** comprendre exactement ce que fait le job batch actuel,
**afin de** pouvoir le migrer sans perdre de fonctionnalité.

---

**Critères d'acceptation :**

```
□ BATCH_DOCUMENTATION.md décrit : input, processing, output, déclenchement
□ Les edge cases sont identifiés : que se passe-t-il si le job s'arrête à mi-chemin ?
□ La stratégie de reprise est documentée (restart vs re-run complet)
□ Les performances actuelles sont mesurées (temps d'exécution, volume de données)
```

**Question d'entretien associée :**
> "Comment fonctionne Spring Batch ? Expliquez les concepts de Job, Step, Reader, Processor, Writer."

**Réponse à préparer :**
```
Un Job est composé de Steps.
Chaque Step suit le pattern Read-Process-Write.
Spring Batch gère automatiquement les checkpoints via le JobRepository.
En cas d'échec, le job peut reprendre depuis le dernier checkpoint
sans retraiter les données déjà traitées.
C'est ce qu'on appelle le restart capability.
```

---

## US-017 — Ajouter la gestion des erreurs dans le job batch

**En tant que** développeur,
**je veux** que le job batch gère les erreurs ligne par ligne sans s'arrêter,
**afin de** traiter le maximum de données même en cas d'erreur partielle.

---

**Critères d'acceptation :**

```
□ Une ligne en erreur est loggée et skipée (pas d'arrêt du job)
□ Le nombre de lignes en erreur est configurable (skip limit)
□ Un rapport d'exécution est disponible après chaque run
□ Si le skip limit est dépassé, le job s'arrête avec FAILED
□ Les lignes skippées sont écrites dans un fichier d'erreurs séparé
```

**Ce que tu apprends :**
`SkipPolicy`, `SkipListener`, `FaultTolerant step`, `JobExecutionListener`.

---

## US-018 — Extraire le batch dans un service dédié

**En tant que** architecte,
**je veux** que le job batch tourne dans un service indépendant,
**afin de** ne pas impacter la production lors des runs.

---

**Critères d'acceptation :**

```
□ Nouveau projet batch-service indépendant
□ Peut être déclenché via message Kafka ou appel REST interne
□ Résultats publiés sur un topic Kafka batch-results
□ Le monolithe n'a plus aucune dépendance à Spring Batch
```

---

---

# EPIC 6 — API Versioning

**Objectif :**
Aujourd'hui, toutes les APIs sont sous `/api/`. Impossible de faire évoluer le contrat sans casser les consommateurs.

---

## US-019 — Introduire le versioning sur les APIs Order

**En tant que** développeur,
**je veux** versionner les APIs Order,
**afin de** pouvoir introduire des changements sans casser les clients existants.

---

**Critères d'acceptation :**

```
□ Les nouvelles APIs sont sous /api/v2/orders
□ Les anciennes APIs /api/orders continuent de fonctionner (deprecated)
□ Les APIs v1 retournent un header : Deprecation: true
□ La documentation Swagger distingue v1 et v2
□ Un plan de fin de vie v1 est documenté
```

**Problème concret à résoudre :**

Trois stratégies de versioning existent. Documente ton choix :

```
Option A : URL versioning       /api/v2/orders
Option B : Header versioning    Accept: application/vnd.api.v2+json
Option C : Param versioning     /api/orders?version=2

Avantages et inconvénients de chacune ?
Laquelle choisir pour ce contexte ? Pourquoi ?
```

**Question d'entretien associée :**
> "Comment gérez-vous la compatibilité descendante lors d'une évolution d'API ?"

---

## US-020 — Implémenter un changement breaking entre v1 et v2

**En tant que** développeur,
**je veux** modifier la structure de la réponse Order en v2,
**afin de** pratiquer un vrai changement breaking de contrat.

---

**Critères d'acceptation :**

```
□ En v1 : le champ s'appelle "customerName" (string)
□ En v2 : remplacé par un objet "customer" { id, name, email }
□ Les deux versions retournent des données correctes
□ Les tests couvrent les deux versions
```

**Ce que tu apprends :**
Gestion concrète des breaking changes, coexistence de versions.

---

---

# EPIC 7 — Sécurité

---

## US-021 — Auditer la configuration de sécurité actuelle

**En tant que** développeur,
**je veux** identifier les failles dans la configuration Security actuelle,
**afin de** les corriger avant d'exposer les services.

---

**Critères d'acceptation :**

```
□ Chaque endpoint est documenté avec son niveau d'accès requis
□ Les failles identifiées sont dans TECHNICAL_DEBT.md
□ Au minimum : vérifier CSRF, CORS, exposition Actuator, JWT expiration
```

**Questions à résoudre :**

```
1. Le secret JWT est-il dans application.yml commité en Git ?
   → Si oui, c'est une faille critique. Comment corriger ?

2. Les endpoints /actuator sont-ils publics ?
   → Que risque-t-on si c'est le cas ?

3. Le token JWT a-t-il une durée d'expiration raisonnable ?
   → Quelle est la bonne valeur et pourquoi ?
```

---

## US-022 — Propager le contexte de sécurité entre services

**En tant que** développeur,
**je veux** que l'identité de l'utilisateur soit propagée du monolithe vers les microservices,
**afin que** chaque service puisse appliquer ses propres règles d'autorisation.

---

**Critères d'acceptation :**

```
□ Le token JWT est transmis dans le header Authorization des appels inter-services
□ notification-service valide le token (ou fait confiance au réseau interne ?)
□ La décision de validation est documentée dans DECISIONS.md
```

**Problème concret à résoudre :**

```
Question architecturale importante :

Dans un réseau de microservices internes,
doit-on valider le JWT dans chaque service
ou faire confiance au service appelant ?

Option A : Zero trust — chaque service valide le JWT
  + sécurité maximale
  - couplage au mécanisme d'auth, overhead

Option B : Trust the network — seule la gateway valide
  + simplicité
  - si un service est compromis, tout est compromis

Qu'est-ce qu'une API Gateway apporte ici ?
```

---

---

# EPIC 8 — CI/CD et industrialisation

---

## US-023 — Pipeline GitLab CI pour le monolithe

**En tant que** développeur,
**je veux** un pipeline CI/CD complet pour le monolithe,
**afin d'** automatiser les vérifications et déploiements.

---

**Critères d'acceptation :**

```
□ Stage test     : mvn test avec rapport JUnit
□ Stage quality  : vérification coverage minimum 60%
□ Stage build    : mvn package, production du jar
□ Stage docker   : build et push image vers registry
□ Stage deploy   : déploiement en staging automatique
□ Stage prod     : déploiement en prod manuel (when: manual)
□ Rollback documenté : comment revenir en arrière si le deploy échoue ?
```

**Problème concret à résoudre :**

```
Comment éviter de déployer si les tests échouent ?
Comment stocker les secrets (DB password, JWT secret)
dans GitLab CI sans les committer ?

→ GitLab CI Variables
→ Différence entre Variable et Secret dans GitLab ?
```

**Ce que tu apprends :**
`.gitlab-ci.yml`, stages, artifacts, variables d'environnement, déploiement conditionnel.

---

## US-024 — Stratégie de rollback

**En tant que** ops,
**je veux** pouvoir revenir à la version précédente en moins de 5 minutes,
**afin de** limiter l'impact d'un déploiement problématique.

---

**Critères d'acceptation :**

```
□ La procédure de rollback est documentée dans RUNBOOK.md
□ Le rollback est testable sans aller en production
□ Les images Docker sont taguées avec le numéro de commit (pas juste "latest")
□ Le pipeline peut être déclenché sur un tag précédent pour re-déployer
```

**Question d'entretien associée :**
> "Que faites-vous concrètement si un déploiement casse la production ?"

**Réponse à structurer :**
```
1. Stabiliser : rollback immédiat sans investigation
2. Communiquer : informer les parties prenantes
3. Investiguer : analyser les logs avec le correlation ID
4. Corriger : fix forward ou fix du problème
5. Post-mortem : RCA documenté pour éviter la récurrence
```

---

---

# EPIC 9 — Kubernetes

---

## US-025 — Écrire les manifests Kubernetes pour le monolithe

**En tant que** développeur,
**je veux** des manifests Kubernetes pour déployer le monolithe,
**afin de** comprendre les primitives de déploiement en production.

---

**Critères d'acceptation :**

```
□ Deployment avec 2 replicas minimum
□ Service de type ClusterIP
□ ConfigMap pour la configuration non-sensible
□ Secret pour les credentials (DB password, JWT secret)
□ Resource limits et requests définis (CPU et mémoire)
□ Liveness probe et Readiness probe configurés
□ L'application démarre proprement sur Minikube ou Kind
```

**Problème concret à résoudre :**

```
Quelle est la différence entre Liveness et Readiness probe ?

Liveness  → "est-ce que le process est vivant ?"
            si échec : Kubernetes redémarre le pod

Readiness → "est-ce que le service est prêt à recevoir du trafic ?"
            si échec : Kubernetes retire le pod du load balancer
            mais ne le redémarre pas

→ Pour une app Spring Boot avec Flyway, pourquoi
  la Readiness probe est cruciale au démarrage ?
```

---

## US-026 — Configurer un Rolling Update

**En tant que** ops,
**je veux** que les mises à jour se déploient progressivement,
**afin de** maintenir la disponibilité pendant les déploiements.

---

**Critères d'acceptation :**

```
□ Strategy type: RollingUpdate configurée
□ maxSurge: 1 et maxUnavailable: 0 (zéro downtime)
□ Le comportement est observable pendant un déploiement simulé
□ Le rollback Kubernetes est testé : kubectl rollout undo
```

**Ce que tu apprends :**
Rolling update, Recreate strategy, `kubectl rollout status`, `kubectl rollout undo`.

---

---

# DECISIONS.md — Template à utiliser

Crée ce fichier à la racine. Remplis-le à chaque décision technique.

```markdown
# Architecture Decision Records

## ADR-001 — [Titre de la décision]

**Date :** JJ/MM/AAAA
**Statut :** PROPOSED / ACCEPTED / DEPRECATED

### Contexte
Quelle situation nous a amené à prendre cette décision ?

### Problème
Quelle question précise devait être tranchée ?

### Options considérées
1. Option A — avantages / inconvénients
2. Option B — avantages / inconvénients

### Décision
Quelle option a été choisie et pourquoi ?

### Conséquences
Qu'est-ce que cette décision implique pour la suite ?
Quelles portes ferme-t-elle ? Quelles portes ouvre-t-elle ?
```

---

# Journal d'apprentissage — Template quotidien

```markdown
## Journal — JJ/MM/AAAA

**Story travaillée :** US-XXX

**Ce que j'ai fait :**

**Problème rencontré :**

**Comment je l'ai résolu :**

**Ce que je comprends maintenant que je ne comprenais pas avant :**

**Question que je ne saurais pas encore répondre à l'oral :**

**Ce que je peux maintenant expliquer clairement :**
```

---

# Tableau de suivi

```
EPIC    STORY   TITRE                                    STATUT
------  ------  ---------------------------------------  ----------
EP1     US-001  Cartographier les dépendances            □ À faire
EP1     US-002  Documenter la dette technique            □ À faire
EP1     US-003  Corriger l'injection de dépendances      □ À faire
EP1     US-004  Logique métier hors controllers          □ À faire
EP1     US-005  Pagination sur les listes                □ À faire
EP2     US-006  Tests d'intégration endpoints            □ À faire
EP2     US-007  Logs structurés + correlation ID         □ À faire
EP2     US-008  Métriques Actuator                       □ À faire
EP3     US-009  Créer notification-service               □ À faire
EP3     US-010  Communication REST inter-services        □ À faire
EP3     US-011  Kafka entre monolithe et notif           □ À faire
EP3     US-012  Dead Letter Topic                        □ À faire
EP4     US-013  Contrat API order-service                □ À faire
EP4     US-014  Créer order-service                      □ À faire
EP4     US-015  Bascule progressive strangler fig        □ À faire
EP5     US-016  Documenter le job batch                  □ À faire
EP5     US-017  Gestion erreurs batch                    □ À faire
EP5     US-018  Extraire batch-service                   □ À faire
EP6     US-019  Versioning APIs Order                    □ À faire
EP6     US-020  Breaking change v1 vers v2               □ À faire
EP7     US-021  Audit sécurité                           □ À faire
EP7     US-022  Propagation contexte sécurité            □ À faire
EP8     US-023  Pipeline GitLab CI                       □ À faire
EP8     US-024  Stratégie de rollback                    □ À faire
EP9     US-025  Manifests Kubernetes                     □ À faire
EP9     US-026  Rolling Update                           □ À faire
```