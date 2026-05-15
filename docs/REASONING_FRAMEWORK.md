# Framework de raisonnement technique — CCRJC

> Document personnel d'entraînement au raisonnement d'ingénieur.
> À relire avant chaque entretien et chaque décision technique importante.

---

## Pourquoi ce document existe

3 ans d'expérience en alternance ne sont pas un déficit de compétence.
C'est un déficit de **mise en récit** de cette expérience.

Un junior qui raisonne clairement impressionne plus qu'un senior qui récite.

La confiance ne vient pas de l'expérience.
Elle vient de la **qualité du raisonnement**.

Ce document est l'outil pour structurer cette qualité.

---

## Les réflexes à casser

```
❌ Sous-vendre son travail
   "J'ai juste fait..."
   "C'était un petit projet..."

❌ Répondre trop vite pour prouver qu'on sait
   → on zappe l'analyse
   → on donne la solution avant le problème

❌ Donner une réponse scolaire
   → on récite un cours
   → on ne contextualise pas

❌ Avoir peur des questions ouvertes
   → "ça dépend" paraît être une mauvaise réponse
   → alors que c'est souvent la bonne porte d'entrée
```

---

# Le framework CCRJC

```
C — Contexte        Je clarifie la situation
C — Contraintes     J'identifie ce qui borne le problème
R — Réponses        J'explore plusieurs options
J — Jugement        Je tranche avec un critère
C — Conséquences    J'assume les implications
```

C'est la structure d'un raisonnement d'ingénieur senior.
Pas la connaissance. La structure.

---

## Étape 1 — Contexte

**Avant de répondre, je reformule ou je pose des questions.**

Un junior répond. Un senior questionne.

### Phrases types

```
"Avant de répondre, j'aimerais préciser..."
"Ça dépend de plusieurs facteurs, le premier étant..."
"Je vais reformuler pour être sûr de comprendre..."
"Est-ce que tu peux préciser X ?"
```

### Exemple

**Question :** "Comment choisir entre REST et messaging asynchrone ?"

**Mauvaise réponse :**
> "REST c'est synchrone, messaging c'est asynchrone, donc ça dépend du besoin."

**Bonne réponse :**
> "Avant de répondre, j'aimerais clarifier le contexte. On parle de communication entre deux services internes, ou d'une API exposée à des clients externes ? Et est-ce que la réponse doit être immédiate pour l'utilisateur, ou est-ce qu'on tolère un traitement différé ?"

---

## Étape 2 — Contraintes

**J'identifie les forces qui bornent le problème.**

Tout problème d'ingénierie est un arbitrage entre contraintes contradictoires.

### Familles de contraintes

```
Techniques           Performance, scalabilité, sécurité, dette
Business             Délai, budget, ROI, criticité
Humaines             Taille équipe, niveau, turn-over
Organisationnelles   Process, conformité, audit
Historiques          Legacy, dépendances, choix passés
```

### Exemple appliqué

**Question :** "Tu migrerais cette base MySQL vers PostgreSQL ?"

**Raisonnement à voix haute :**
> "Je vois plusieurs contraintes à clarifier.
> Technique : qu'est-ce qui motive la migration ? Features, performance, licence ?
> Business : quelle fenêtre de downtime est acceptable ?
> Équipe : avons-nous des compétences PostgreSQL en interne ?
> Historique : combien d'applications dépendent de cette base ?"

---

## Étape 3 — Réponses (au pluriel)

**Je propose plusieurs options, pas une seule.**

Marqueur le plus puissant de séniorité.

### Template

```
"Je vois au moins [2 ou 3] options.

Option A : [nom]
  → Avantage principal :
  → Inconvénient principal :
  → Pertinent si :

Option B : [nom]
  → Avantage principal :
  → Inconvénient principal :
  → Pertinent si :
```

### Exemple

**Question :** "Comment gérer l'authentification entre services ?"

> "Plusieurs approches selon le contexte.
>
> **Option 1 : JWT propagé.** Chaque service valide le token. Stateless, mais révocation difficile.
>
> **Option 2 : API Gateway centralisée.** La gateway valide, propage l'identité dans un header. Centralisation, mais SPOF si mal conçue.
>
> **Option 3 : OAuth2 avec serveur d'autorisation dédié.** Robuste, mais coût d'infrastructure plus élevé."

---

## Étape 4 — Jugement

**Je tranche. Avec un critère explicite.**

Piège à éviter : rester dans le "ça dépend" sans jamais conclure.

### Formule magique

```
"Compte tenu de [critère décisif], je choisirais [option],
même si je sais que [inconvénient assumé]."
```

### Exemple

> "Compte tenu d'une petite équipe et d'un objectif de livraison rapide, je choisirais l'option 2, même si je sais qu'elle introduit une dépendance forte à la gateway. C'est un coût que j'accepte parce que la simplicité opérationnelle prime à ce stade."

Cette phrase montre :
- Un critère de décision (équipe + délai)
- Une décision claire
- La connaissance de l'inconvénient
- La maturité de l'assumer

---

## Étape 5 — Conséquences

**J'anticipe les implications de ma décision.**

Ce qui distingue un développeur d'un ingénieur : penser **après** la décision.

### Questions à se poser

```
- Qu'est-ce que cette décision rend plus difficile ensuite ?
- Qu'est-ce qu'elle facilite ?
- Quels signaux indiqueraient qu'il faut changer d'avis ?
- Comment rendre cette décision réversible ?
```

### Exemple

> "Si on part sur cette gateway, trois conséquences. Un : haute disponibilité obligatoire, donc plusieurs instances dès le départ. Deux : on perd la possibilité d'avoir des services avec des modèles d'auth différents. Trois : je rendrais la décision réversible en gardant les services capables de valider eux-mêmes les tokens en fallback. Signal de retour en arrière : si la gateway devient un goulot de performance."

---

# Exemple complet

**Question :** "Tu dois migrer une API legacy critique vers une nouvelle version. Comment tu t'y prends ?"

### [Contexte]
> "Avant de proposer une approche, j'aimerais clarifier. Quand tu dis 'critique', on parle d'une API avec des consommateurs externes qu'on ne maîtrise pas ? A-t-on une visibilité sur qui consomme et comment ?"

### [Contraintes]
> "Les contraintes que je vois : pas de rupture pour les clients existants, donc rétrocompatibilité au moins temporaire. Criticité = pas de big bang. Coexistence ancienne/nouvelle version pendant un temps."

### [Réponses multiples]
> "Je vois trois stratégies.
>
> Première : versioning par URI, /v1 et /v2 coexistent. Simple, lisible, duplique du code.
>
> Deuxième : versioning par header. URL plus propre, moins découvrable.
>
> Troisième : expand and contract sur le contrat. Plus subtil, fonctionne pour des évolutions mineures."

### [Jugement]
> "Compte tenu de la criticité et de la coexistence longue, je pars sur le versioning par URI. C'est explicite, chaque version évolue indépendamment, monitoring par version simplifié. J'accepte la duplication de code comme coût raisonnable pour la clarté du contrat."

### [Conséquences]
> "Trois implications. Un : stratégie claire de dépréciation de v1, communication aux consommateurs, date butoir. Deux : monitoring par version pour suivre l'adoption. Trois : politique de versioning pour l'avenir, parce que cette décision crée un précédent."

---

# Exercices d'entraînement

## Exercice 1 — Le raisonnement à voix haute

Prendre une question technique au hasard. Répondre à voix haute en s'enregistrant.

Réécouter. Vérifier la présence :
- d'au moins une question de clarification
- de contraintes évoquées
- de plusieurs options
- d'un jugement avec critère
- d'une conséquence anticipée

20 questions suffisent pour que ça devienne naturel.

## Exercice 2 — Le journal des décisions passées

Pour chaque décision technique vécue en alternance :

```
- Quel était le problème ?
- Quelles options avaient été envisagées ?
- Pourquoi cette option a été choisie ?
- Avec le recul, c'était le bon choix ?
- Qu'aurais-je fait différemment ?
```

Cet exercice transforme 3 ans d'alternance en 3 ans de matériau d'entretien.

## Exercice 3 — Les questions ouvertes

Forcer la prise de position nuancée sur :

```
- Code sur-testé ou code livré rapidement ?
- Quand refactoriser ?
- Quand accepter de la dette technique ?
- Quelle est la meilleure architecture ?
- Faut-il toujours documenter ?
```

---

# Les principes méta

## 1. La conviction calme

```
❌ "Je pense que peut-être on pourrait éventuellement..."
✅ "Je ferais X. Voici pourquoi."
```

Se tromper est acceptable. L'imprécision ne l'est pas.

## 2. L'aveu stratégique

Quand on ne sait pas, le dire. Mais montrer comment chercher.

> "Je n'ai jamais travaillé directement avec ça. Voici comment je l'aborderais : d'abord X, ensuite un POC sur Y, en m'inspirant du pattern Z que j'ai déjà utilisé dans un contexte proche."

Meilleur qu'une réponse confiante mais imprécise.

## 3. L'expérience contextualisée

Au lieu de "je sais faire X", raconter une situation :

> "Sur ma dernière mission, on a eu exactement ce problème. Voici ce qu'on a fait. Voici ce qui a marché. Voici ce que je referais différemment."

C'est ce qui transforme l'alternance en expérience tangible.

## 4. Le doute productif

> "Mon raisonnement repose sur l'hypothèse que [X]. Si cette hypothèse est fausse, ma conclusion change."

Summum de la rigueur intellectuelle.

---

# Récapitulatif — Structure à internaliser

```
1. Je clarifie    →  "Avant de répondre, j'aimerais préciser..."
2. Je borne       →  "Les contraintes que je vois..."
3. J'explore      →  "Je vois plusieurs options..."
4. Je tranche     →  "Compte tenu de X, je choisirais Y..."
5. J'assume       →  "Cela implique que..."
```

Cinq étapes. Une minute de réponse. Une posture d'ingénieur.

---

# Checklist avant entretien

```
□ J'ai relu ce document
□ J'ai préparé 3 anecdotes d'alternance structurées en CCRJC
□ J'ai préparé 5 questions à poser au recruteur
□ J'ai listé 3 décisions techniques que j'ai vraiment prises
□ J'ai listé 1 erreur passée et ce que j'en ai appris
□ Je suis prêt à dire "je ne sais pas, voici comment je chercherais"
```
