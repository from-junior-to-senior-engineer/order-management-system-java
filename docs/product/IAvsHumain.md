Ce que l'IA sait faire et ne sait pas faire — Guide complet
Le tableau de départ — étendu
┌──────────────────────────────────┬──────────────────────────────────────┐
│  CE QUE L'IA FAIT BIEN           │  CE QUE L'IA NE PEUT PAS FAIRE       │
│                                  │  À TA PLACE                          │
├──────────────────────────────────┼──────────────────────────────────────┤
│  Définir un concept              │  Comprendre POURQUOI tu l'utilises   │
│  technique précisément           │  dans ton contexte spécifique        │
├──────────────────────────────────┼──────────────────────────────────────┤
│  Générer du code propre          │  Défendre les compromis que          │
│  qui compile                     │  tu as faits sous pression           │
├──────────────────────────────────┼──────────────────────────────────────┤
│  Lister les bonnes pratiques     │  Naviguer dans un legacy réel        │
│  dans l'absolu                   │  avec des contraintes réelles        │
├──────────────────────────────────┼──────────────────────────────────────┤
│  Produire une architecture       │  Sentir quand une architecture       │
│  plausible sur papier            │  est trop complexe pour l'équipe     │
├──────────────────────────────────┼──────────────────────────────────────┤
│  Expliquer un bug connu          │  Debugger un problème que            │
│  avec sa solution                │  tu n'as jamais encore vu            │
├──────────────────────────────────┼──────────────────────────────────────┤
│  Rédiger de la documentation     │  Avoir vécu la conséquence           │
│  technique correcte              │  d'une mauvaise décision             │
├──────────────────────────────────┼──────────────────────────────────────┤
│  Simuler un entretien            │  Ressentir le stress réel            │
│  technique                       │  et performer malgré lui             │
├──────────────────────────────────┼──────────────────────────────────────┤
│  Connaître toutes les            │  Savoir laquelle choisir             │
│  options disponibles             │  dans ta situation précise           │
└──────────────────────────────────┴──────────────────────────────────────┘
Partie 1 — Ce que l'IA fait vraiment bien
1. La restitution de connaissances codifiées
Tout ce qui a été écrit, documenté, discuté publiquement — l'IA le connaît bien.

Exemples concrets :

"Explique-moi le cycle de vie d'un bean Spring"
→ Réponse précise, structurée, complète

"Quelle est la différence entre @Component et @Bean ?"
→ Réponse correcte immédiatement

"Comment fonctionne le protocole Kafka consumer group ?"
→ Explication solide
Pourquoi elle excelle ici :
Elle a ingéré des millions de pages de documentation, articles, Stack Overflow, livres techniques. Pour les concepts bien documentés, elle est souvent meilleure qu'une recherche Google.
2. La génération de code standard
// Tu demandes : "génère un endpoint REST paginé avec Spring"
// Elle produit quelque chose comme ça, correct du premier coup :

@GetMapping
public ResponseEntity<Page<OrderResponse>> getAllOrders(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size,
        @RequestParam(defaultValue = "createdAt") String sortBy) {

    Pageable pageable = PageRequest.of(page, size,
                        Sort.by(sortBy).descending());
    return ResponseEntity.ok(orderService.findAll(pageable));
}
Pour du code CRUD, des configurations standard, des patterns connus — elle est très rapide et souvent correcte.
3. La détection de patterns problématiques connus
// Tu lui montres ça :
@Service
public class OrderService {

    @Autowired
    private NotificationService notificationService; // field injection

    public void createOrder(Order order) {
        // 80 lignes de code mélangé
    }
}

// Elle identifie correctement :
// - field injection → problème de testabilité
// - méthode trop longue → violation SRP
// - couplage fort avec NotificationService
Elle reconnaît les anti-patterns documentés très bien.
4. La transformation et reformulation
Tu lui donnes : un texte technique brouillon
Elle produit   : une explication claire et structurée

Tu lui donnes : du code verbeux
Elle produit   : une version plus lisible

Tu lui donnes : une erreur de compilation
Elle identifie : souvent la cause correctement
5. La simulation de questions d'entretien
Elle peut jouer le rôle d'un recruteur technique et produire des questions pertinentes. C'est utile pour la préparation.
Mais avec une limite importante qu'on verra plus bas.
Partie 2 — Où l'IA commence à avoir des limites
1. Le code qui sort du standard
Situation : bug spécifique à ton environnement
            combinaison de versions inhabituelles
            comportement non documenté

L'IA va :
→ proposer des solutions plausibles
→ souvent la bonne en 2-3 essais
→ mais sans vraiment "comprendre" pourquoi ça ne marche pas
   dans ton cas précis

Ce qu'elle ne peut pas faire :
→ lire tes logs en temps réel
→ sentir ce qui cloche dans ton environnement spécifique
→ avoir l'intuition qui vient de 10 ans de debug
2. Les arbitrages avec contraintes réelles
Question abstraite :
"Kafka ou RabbitMQ ?"
→ Elle répond bien. Elle liste les critères, les cas d'usage.

Question réelle :
"Mon équipe de 3 personnes n'a jamais opéré Kafka,
 on a une deadline dans 6 semaines,
 l'infra est chez un hébergeur qui ne propose pas Kafka managé,
 et notre DSI veut minimiser les nouvelles technos.
 Kafka ou RabbitMQ ?"

→ Elle peut lister des éléments pertinents
→ Mais elle n'a pas vécu la pression de cette décision
→ Elle ne sait pas combien coûte vraiment l'apprentissage Kafka
   pour une équipe dans ce contexte précis
→ Elle ne ressent pas le risque
La différence :
Un arbitrage réel intègre des paramètres humains, organisationnels, politiques, émotionnels. L'IA n'a pas accès à ça.
3. La détection de ce qui va casser en production
L'IA peut te dire :
"Attention aux problèmes de performance sur les requêtes N+1"

Ce qu'elle ne peut pas faire :
→ Sentir que cette requête-là, dans ce volume de données-là,
   avec ces patterns d'accès-là, va exploser un vendredi soir
→ Avoir l'instinct du "ça sent mauvais" qui vient
   de l'expérience des incidents réels
Partie 3 — Ce que l'IA ne peut vraiment pas faire
1. Te donner de la mémoire procédurale
C'est le cœur de ton problème actuel.

Ce que l'IA peut faire :
→ t'expliquer parfaitement comment fonctionne Kafka

Ce qu'elle ne peut pas faire :
→ remplacer le moment où TU as configuré un consumer group,
   où TU as eu une erreur de désérialisation,
   où TU as passé 2h à comprendre pourquoi les messages
   n'étaient pas consommés

La différence en entretien :

Avec IA seule :
"Kafka utilise un système de consumer groups où chaque partition
 est assignée à un seul consumer..."
→ C'est correct mais ça sonne récité

Avec expérience réelle :
"J'ai eu un problème où deux instances de mon service
 consommaient les mêmes messages en double. J'ai mis du temps
 à comprendre que j'avais deux consumer groups différents
 au lieu d'un seul. Ce que ça m'a appris sur le partitionnement..."
→ C'est vivant. Ça crée de la confiance immédiatement.
L'IA peut te montrer la piscine. Elle ne peut pas nager à ta place.
2. Te donner de la confiance réelle
La confiance technique vient de :

┌─────────────────────────────────────────────────────┐
│  1. avoir rencontré un problème                     │
│  2. ne pas savoir quoi faire                        │
│  3. chercher, tâtonner, rater                       │
│  4. finalement comprendre                           │
│  5. avoir la solution dans les mains                │
└─────────────────────────────────────────────────────┘

L'IA court-circuite les étapes 2, 3, 4.

Elle te donne directement le 5.

Le problème : c'est précisément dans les étapes 2, 3, 4
que se construit la confiance.

Quand tu résous un problème seul :
→ ton cerveau encode "j'ai géré ça"
→ la prochaine fois tu es moins anxieux face à l'inconnu
→ tu développes la tolérance à l'ambiguité

Quand l'IA résout à ta place :
→ ton cerveau encode "j'ai vu quelqu'un gérer ça"
→ la prochaine fois l'inconnu reste inconnu
→ tu restes dépendant
3. Détecter ce que tu comprends vraiment
Scénario classique :

Tu lis une explication de l'IA sur les transactions JPA.
C'est clair. Tu comprends en lisant.
Tu penses : "ok j'ai compris."

Trois jours après, en entretien :
"Expliquez-moi ce qui se passe si une méthode
 @Transactional appelle une autre méthode @Transactional
 dans le même bean."

Et là... le vide.

Pourquoi ?

Parce que reconnaître une explication ≠ posséder le concept.

L'IA ne peut pas faire la différence entre :
→ tu as compris
→ tu as reconnu quelque chose de plausible

Toi non plus d'ailleurs, dans le moment.
C'est le piège de la compréhension passive.
4. Naviguer dans l'ambiguïté réelle
En entretien ou en mission, la vraie difficulté c'est :

"On a ce problème, on ne sait pas exactement ce qui le cause,
 les logs sont partiels, l'environnement est mal documenté,
 il faut une décision dans 30 minutes."

L'IA dans ce contexte :
→ peut aider à structurer la réflexion
→ peut suggérer des pistes

Mais elle ne peut pas :
→ prioriser avec ton intuition
→ sentir ce qui est urgent vs ce qui peut attendre
→ communiquer avec l'équipe sous stress
→ assumer la responsabilité de la décision
5. Simuler un vrai recruteur expérimenté
L'IA peut :
→ poser des questions d'entretien pertinentes
→ évaluer si ta réponse contient les bons mots-clés
→ suggérer comment améliorer ta réponse

L'IA ne peut pas :
→ détecter si tu récites ou si tu comprends vraiment
→ sentir ton niveau de confort avec un sujet
→ creuser exactement là où ta compréhension s'arrête
→ avoir l'expérience d'avoir vu 200 candidats sur ce poste

Un recruteur technique expérimenté fait exactement ça.
Il pose une question. Selon ta réponse, il creuse.
Pas selon les mots que tu utilises,
mais selon la façon dont tu les utilises.

C'est très difficile à simuler.
Partie 4 — Le danger spécifique pour les développeurs
Le cycle de la dépendance cognitive
PHASE 1 — Productivité perçue
┌─────────────────────────────────────┐
│  Tu utilises l'IA pour un problème  │
│  Ça marche. Tu es rapide.           │
│  Tu livres. C'est bien.             │
└─────────────────────────────────────┘
              ↓
PHASE 2 — Érosion silencieuse
┌─────────────────────────────────────┐
│  Tu utilises l'IA de plus en plus   │
│  tôt dans le processus de réflexion │
│  La friction cognitive disparaît    │
│  La mémorisation s'affaiblit        │
└─────────────────────────────────────┘
              ↓
PHASE 3 — Le révélateur
┌─────────────────────────────────────┐
│  Entretien technique                │
│  Panne de réseau                    │
│  Problème de prod à 3h du matin     │
│  Revue de code avec un senior       │
│                                     │
│  → Tu réalises que tu ne possèdes   │
│    pas vraiment les concepts        │
└─────────────────────────────────────┘
Ce n'est pas un manque d'intelligence. C'est un effet documenté de la délégation cognitive.
La bonne utilisation — le modèle à adopter
MAUVAIS USAGE — trop tôt

Problème rencontré
      ↓
Demande à l'IA immédiatement
      ↓
Applique la solution
      ↓
Passe à autre chose

Résultat : productivité court terme, fragilité long terme


BON USAGE — friction d'abord

Problème rencontré
      ↓
Tu réfléchis seul (minimum 20-30 min)
Tu tâtonnes, tu rates, tu cherches
      ↓
Si vraiment bloqué → l'IA comme outil de déblocage
pas comme outil de réflexion
      ↓
Tu comprends POURQUOI sa solution fonctionne
Tu la modifies, tu l'adaptes
      ↓
Tu l'expliques à voix haute sans l'IA

Résultat : un peu moins rapide, beaucoup plus solide
Le bon usage de l'IA une fois le projet terminé
Phase projet (maintenant)  →  Sans IA. Friction maximale.

Phase préparation orale    →  L'IA comme recruteur simulé.
                              Tu parles. Elle évalue.
                              Tu ne lis pas ses réponses.
                              Tu produis les tiennes.

Phase entretien réel       →  Évidemment sans IA.

Phase mission              →  L'IA comme accélérateur,
                              pas comme cerveau de remplacement.
                              Tu architectures. Tu décides.
                              Elle t'aide à aller plus vite
                              sur l'exécution.
Résumé en une phrase
L'IA est un outil d'amplification.
Elle amplifie ce que tu possèdes déjà.
Si tu possèdes peu, elle crée une illusion de compétence.
Si tu possèdes beaucoup, elle te rend redoutable.
C'est pour ça que construire la base sans elle d'abord n'est pas une posture anti-IA. C'est la façon la plus intelligente de l'utiliser ensuite.