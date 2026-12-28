# MS4 scoring (Spring Boot)

Scores, badges et classements de la plateforme EcoSchool.

## Prérequis
- JDK 17
- MySQL 8 (en marche)

## Lancer
1. Exécuter `database/scoring_db.sql` dans MySQL (crée la base `scoring_db`, les 3 tables et des données
   de test : 5 élèves répartis dans 2 classes, 4 badges). Attention : le script supprime les tables existantes.
2. Vérifier `src/main/resources/application.properties` (utilisateur et mot de passe MySQL).
   Par défaut : utilisateur `root`, mot de passe vide. On peut aussi définir les variables
   d'environnement `DB_USER`, `DB_PASSWORD`, `DB_HOST`, `DB_PORT`, `DB_NAME`, `PORT`.
3. Dans IntelliJ : ouvrir le fichier `pom.xml` comme projet, attendre l'import Maven, puis lancer
   la classe `ScoringApplication`.
   En ligne de commande : `mvn spring-boot:run`

## Adresses
- Swagger UI : http://localhost:8084/swagger-ui.html
- Contrat OpenAPI (JSON) : http://localhost:8084/v3/api-docs
- Test rapide : http://localhost:8084/api/scoring/hello
- Santé (Actuator) : http://localhost:8084/actuator/health · infos : /actuator/info · métriques : /actuator/metrics

## Structure (même organisation que le service Job du cours)
```
database/scoring_db.sql
src/main/java/com/awd/scoring
├── config/        OpenApiConfig, RabbitConfig (exchange, queues + DLQ, JSON converter)
├── controller/    BadgeController, PupilBadgeController, ScoreEntryController, ScoringController,
│                  ChallengeRewardController
├── dto/           records Request / Response, ChallengeDto
├── entity/        Badge, PupilBadge, ScoreEntry, SourceType
├── exception/     GlobalExceptionHandler, ResourceNotFoundException, ConflictException, BadRequestException,
│                  ServiceUnavailableException
├── feignClient/   ChallengeClient (OpenFeign -> CHALLENGE-SERVICE), ChallengeClientFallbackFactory
├── mapper/        ScoringMapper (méthodes statiques entité <-> DTO)
├── messaging/     SubmissionApprovedEvent / SubmissionApprovedListener,
│                  QuizPassedEvent / QuizPassedListener (@RabbitListener)
├── repository/    BadgeRepository, PupilBadgeRepository, ScoreEntryRepository
├── service/       BadgeService, PupilBadgeService, ScoreEntryService, ChallengeRewardService
└── ScoringApplication.java
```

## Endpoints
| Méthode | URI | Rôle |
|---|---|---|
| GET | /api/scoring/badges, /api/badges/{id} | Catalogue des badges |
| POST / PUT / PATCH / DELETE | /api/scoring/badges[/{id}] | Gérer les badges (409 : code/nom déjà pris, badge déjà attribué) |
| GET | /api/scoring/score-entries?pupilId=&classId=&sourceType=&page=&size= | Historique des points (paginé) |
| GET | /api/scoring/score-entries/{id} | Une entrée |
| POST | /api/scoring/score-entries | Enregistrer des points (appelé par MS2 / MS3) + attribution automatique des badges |
| DELETE | /api/scoring/score-entries/{id} | Supprimer une entrée (pas de PUT/PATCH : historique non modifiable) |
| GET | /api/scoring/pupils/{pupilId}/badges[/{badgeId}] | Badges d'un élève |
| POST | /api/scoring/pupils/{pupilId}/badges | Attribution manuelle d'un badge |
| DELETE | /api/scoring/pupils/{pupilId}/badges/{badgeId} | Retirer un badge |
| GET | /api/scoring/pupils/{pupilId}/score | Score d'un élève |
| GET | /api/scoring/classes/{classId}/score | Score d'une classe |
| GET | /api/scoring/classes/leaderboard | Classement des classes |
| GET | /api/scoring/classes/{classId}/leaderboard | Classement des élèves d'une classe |
| GET | /api/scoring/leaderboard?classId= | Classement global des élèves |
| POST | /api/scoring/challenge-rewards | Récompenser une soumission approuvée (challenge lu dans MS2 avec OpenFeign) |
| GET | /api/scoring/challenges/{challengeId} | Lire un challenge dans MS2 avec OpenFeign |

## Règles métier
- Un même événement (`sourceType` + `sourceId`) n'est compté qu'une fois → 409
- Après chaque `POST /api/scoring/score-entries`, les badges avec `requiredPoints > 0` atteints par le nouveau total
  sont attribués automatiquement ; les badges à `requiredPoints = 0` sont attribués à la main uniquement
- Un élève n'a un badge qu'une fois → 409 ; un badge déjà attribué ne peut pas être supprimé → 409
- `pupilId` / `classId` appartiennent à MS1 et ne sont pas vérifiés (limite connue, à traiter avec OpenFeign + Eureka)
- Pas d'authentification dans cette version (gérée par MS1, sécurité ajoutée plus tard)
- URI sans version, toutes sous le préfixe `/api/scoring/...` (comme `/api/jobs` pour Job) : la gateway envoie `/api/scoring/**` vers MS4 sans conflit avec MS1 (`/api/pupils/**`, `/api/classes/**`)

Toutes les erreurs sont au format Problem Details (RFC 9457) : 400, 404, 409.

## Workshop chapitre 4 — Service Discovery (Eureka) et observabilité (Actuator)

MS4 s'enregistre dans Eureka sous le nom logique **`SCORING-SERVICE`** (`spring.application.name=scoring-service`).

### Lancer
1. Démarrer le serveur Eureka (`Backend/Infrastructure/eureka-server`, port 8761) puis ouvrir http://localhost:8761
2. Démarrer MySQL, puis MS4 : il apparaît dans le dashboard en moins de 30 s (`scoring-service:8084`)
3. Deuxième instance sur un autre port : dans IntelliJ, dupliquer la configuration de lancement et ajouter
   la variable d'environnement `PORT=8094` (ou `mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8094`).
   Le dashboard affiche alors 2 instances : `scoring-service:8084` et `scoring-service:8094`

### Routage dynamique (aucune URL codée en dur)
MS4 est enregistré dans Eureka par son **nom** (`scoring-service`), pas par une adresse IP.
Les autres composants le trouvent par ce nom ; Eureka leur donne la liste des instances `UP`.

### Santé publiée dans Eureka
`eureka.client.healthcheck.enabled=true` : si MySQL est arrêté, `/actuator/health` passe à `DOWN` (composant `db`)
et, après environ 30 s, l'instance apparaît `DOWN` dans le dashboard : elle n'est plus proposée aux autres services.

## Workshop chapitre 5 — API Gateway

MS4 est joignable par la gateway (port 8080) : `http://localhost:8080/api/scoring/...`.
Toutes les routes de MS4 commencent par `/api/scoring`, donc une seule route suffit dans la gateway :
`/api/scoring/**` → `lb://SCORING-SERVICE`.

### Tester
1. Lancer dans l'ordre : Eureka (8761) → MS4 instance 1 (`8084`) → MS4 instance 2 (`PORT=8094`) → gateway (8080)
2. Appeler plusieurs fois `http://localhost:8080/api/scoring/hello`
   - la réponse contient `instance` : `scoring-service:8084` puis `scoring-service:8094`...
   - dans la console de chaque instance : `GET /api/scoring/hello served by instance scoring-service:8084`
   - dans la console de la gateway (logs `DEBUG`) : l'adresse de l'instance choisie pour chaque requête

### Algorithme de répartition de charge
- **Par défaut : Round Robin** (Spring Cloud LoadBalancer) — les instances sont choisies à tour de rôle :
  8084, 8094, 8084, 8094...
- **Random pour MS4 uniquement** (configuration dans la gateway, `@LoadBalancerClient(name = "SCORING-SERVICE")`) :
  l'instance est tirée au hasard, l'ordre n'est plus régulier. Les autres services restent en Round Robin.

### Statique ou dynamique ?
| | Statique `uri: http://localhost:8084` | Dynamique `uri: lb://SCORING-SERVICE` |
|---|---|---|
| Utilise Eureka | Non | Oui |
| Plusieurs instances | Non : toujours la même adresse | Oui : répartition de charge automatique |
| Si MS4 change de port ou de machine | Il faut modifier la gateway | Rien à changer |
| Si l'instance s'arrête | Erreur (`Connection refused`) | La gateway utilise une autre instance `UP` |
| Dépendance | Aucune | Eureka doit être démarré |
| Usage | Test rapide, service externe à adresse fixe | Microservices qui bougent ou montent en charge |

## Workshop chapitre 6 : communication synchrone (OpenFeign) et asynchrone (RabbitMQ) avec MS2 challenge

MS4 est le **consommateur**, MS2 challenge (`CHALLENGE-SERVICE` dans Eureka, port 8082) est le **fournisseur**.
MS2 n'est pas modifié. Même logique que `canditature-finale` du cours (branche `Chapter_06`) :
appel par le nom Eureka, règles métier 404 / 409, seuls des identifiants sont stockés, réponse enrichie.

### Scénario 1 — synchrone avec OpenFeign
`POST /api/scoring/challenge-rewards` (`ChallengeRewardService.reward`) :
1. `ChallengeClient.findById(challengeId)` appelle `GET /api/challenges/{id}` de MS2.
   `@FeignClient(name = "CHALLENGE-SERVICE")` : **aucune URL**, Eureka + Spring Cloud LoadBalancer choisissent l'instance
2. Challenge inconnu dans MS2 → **404** ; `status` différent de `ACTIVE` → **409** `Challenge X is not active` ;
   `targetPoints` absent ou ≤ 0 → **409** `Challenge X gives no points`
3. `ScoreEntryService.create` enregistre `targetPoints` points (`sourceType = SUBMISSION`, `sourceId = submission-{submissionId}`) :
   même soumission deux fois → **409** ; les badges atteints sont attribués automatiquement
4. Réponse **201** enrichie : `scoreEntry` (donnée locale) + `challenge` (donnée de MS2) + `pupilTotalPoints`

MS4 ne stocke que des identifiants : le challenge n'est jamais copié en base.
Le service n'est pas `@Transactional` : aucune transaction n'est ouverte pendant l'appel réseau.

`GET /api/scoring/challenges/{challengeId}` renvoie simplement le challenge lu dans MS2 (comme `getJob` du cours).

**Erreurs Feign** (`GlobalExceptionHandler`, Problem Details) :

| Cas | Statut |
|---|---|
| MS2 répond 404 (`FeignException.NotFound`) | 404 `Challenge not found in CHALLENGE-SERVICE` |
| Réponse de MS2 illisible (`DecodeException`) | 502 `Unreadable response from CHALLENGE-SERVICE` |
| MS2 arrêté, absent d'Eureka, timeout, 5xx (autre `FeignException`) | 503 `CHALLENGE-SERVICE unavailable` |
| Circuit breaker (fallback) | 503 `CHALLENGE-SERVICE unavailable, try again later` |

**Timeouts** : connexion 2 s, lecture 3 s (`spring.cloud.openfeign.client.config.CHALLENGE-SERVICE.*`).
Les logs Feign (`BASIC`) affichent méthode, URL, statut et durée de chaque appel.

**Circuit breaker** (Resilience4j, `spring.cloud.openfeign.circuitbreaker.enabled=true`) : fenêtre de 10 appels,
50 % d'échecs → circuit `OPEN` pendant 10 s (MS2 n'est plus appelé, réponse 503 immédiate), puis `HALF_OPEN` (3 appels de test).
`ChallengeClientFallbackFactory` ne masque pas les vraies réponses de MS2 : un 404 est relancé (reste un 404, et ne compte
pas comme un échec du circuit), une réponse illisible reste un 502 ; tout le reste devient un 503 clair.

### Scénario 2 — asynchrone avec RabbitMQ
Quand un enseignant valide une soumission (`PATCH /api/submissions/{id}/review?approved=true&teacherId=..` sur MS2),
MS2 publie un `SubmissionReviewedEvent` sur l'exchange topic `eco.events` avec la clé `submission.approved`.

La configuration RabbitMQ est dans `config/RabbitConfig` (avec `OpenApiConfig`), les événements et les consommateurs
dans `messaging/` : `SubmissionApprovedEvent` (l'événement), `SubmissionApprovedListener` (le consommateur).

Règle du cours : **le producteur possède l'exchange, chaque consommateur possède SA queue**.
MS2 publie sur `eco.events` sans savoir qui écoute ; MS4 déclare sa propre queue et sa dead-letter queue :

```
MS2 --publish--> [exchange topic "eco.events"]
                       | binding "submission.approved"
                       v
             [queue "scoring.submission-approved"] --> SubmissionApprovedListener
                       | message rejeté (sans requeue)
                       v
[exchange direct "eco.events.dlx"] --> [queue "scoring.submission-approved.dlq"]
```

- `RabbitConfig` déclare l'exchange `eco.events` (même déclaration que MS2), la queue durable
  `scoring.submission-approved` (nom `<service>.<événement>`) liée avec la clé `submission.approved`,
  et la dead-letter : exchange `eco.events.dlx` + queue `scoring.submission-approved.dlq`
- Le convertisseur JSON (ObjectMapper de Spring Boot) utilise `TypePrecedence.INFERRED` : l'en-tête `__TypeId__` de MS2
  (`com.awd.challenge.dto.SubmissionReviewedEvent`, classe absente de MS4) est ignoré, le JSON est converti en
  `SubmissionApprovedEvent` (type du paramètre du listener)
- `SubmissionApprovedListener` enregistre les points avec `ScoreEntryService.create`. Aucun appel Feign :
  l'événement contient déjà tout (« event-carried state transfer »)
- **Acquittement** (`default-requeue-rejected=false`, `prefetch=10`) :
  - traitement réussi → `ack`, le message quitte la queue
  - événement sans points → log `WARN` et `ack` (rien à payer, ce n'est pas une erreur)
  - 409 (`ConflictException`) = soumission déjà comptée (message reçu deux fois, ou déjà récompensée en synchrone) :
    idempotence, log `INFO` et `ack`
  - événement invalide (`pupilId` / `classId` / `submissionId` absent), JSON illisible ou base de données arrêtée →
    rejet **sans** requeue → le message part dans `scoring.submission-approved.dlq` (gardé pour analyse,
    jamais renvoyé en boucle)

**Pas de double paiement** : les deux scénarios utilisent le même `sourceId = submission-{submissionId}`
(`ScoringMapper.toSubmissionScoreEntry`). Une soumission n'est payée qu'une fois, en synchrone ou en asynchrone.

### Événement `quiz.passed` de MS3 (quiz)
Quand un élève réussit un quiz (`POST /api/quizzes/{id}/submit` sur MS3), MS3 publie sur `eco.events` avec la clé
`quiz.passed` : `{"attemptId", "quizId", "pupilId", "classId", "points", "occurredAt"}`.
MS4 applique exactement le même modèle que pour `submission.approved` :

```
MS3 --publish--> [exchange topic "eco.events"]
                       | binding "quiz.passed"
                       v
             [queue "scoring.quiz-passed"] --> QuizPassedListener
                       | message rejeté (sans requeue)
                       v
[exchange direct "eco.events.dlx"] --> [queue "scoring.quiz-passed.dlq"]
```

- `QuizPassedListener` enregistre `points` avec `sourceType = QUIZ` et `sourceId = quiz-attempt-{attemptId}`
  (`ScoringMapper.toQuizScoreEntry`), puis les badges atteints sont attribués automatiquement
- même tentative reçue deux fois → 409 → `ack` (idempotence) ; quiz sans points → `ack` ; événement sans
  `pupilId` / `classId` / `attemptId` → DLQ `scoring.quiz-passed.dlq`

### Synchrone ou asynchrone ?
| | OpenFeign (synchrone) | RabbitMQ (asynchrone) |
|---|---|---|
| Qui déclenche | Un client appelle MS4, MS4 appelle MS2 | MS2 publie un événement, MS4 le consomme |
| MS2 doit être démarré | Oui, sinon 503 | Non : les messages attendent dans la file durable |
| Réponse | Immédiate et enrichie (challenge + total) | Aucune réponse à l'émetteur |
| Gestion des pannes | Timeouts + circuit breaker | File durable, traitement idempotent (409 ignoré), dead-letter queue |

### Installer RabbitMQ (avec la console web de gestion)
- **Docker** (comme le cours) : à la racine du dépôt, `docker compose up -d rabbitmq`
  (image `rabbitmq:3.13-management`, utilisateur `guest` / `guest`)
- **Sans Docker, sous Windows** (scoop) :
  ```
  scoop bucket add extras
  scoop install erlang rabbitmq
  rabbitmq-plugins enable rabbitmq_management
  rabbitmq-server
  ```
  Pour un démarrage automatique avec Windows (terminal administrateur) : `rabbitmq-service install` puis `rabbitmq-service start`
- Console : http://localhost:15672 (`guest` / `guest`) : onglet **Exchanges** → `eco.events` (bindings),
  onglet **Queues** → `scoring.submission-approved` et `scoring.submission-approved.dlq`

Si une ancienne version de la queue `scoring.submission-approved` existe déjà sans dead-letter, MS4 ne peut pas la
redéclarer (`PRECONDITION_FAILED - inequivalent arg 'x-dead-letter-exchange'`) : la supprimer une fois dans la console
(onglet Queues → la queue → *Delete*) puis redémarrer MS4.

### Scénarios de test (Postman)
Toutes les requêtes MS4 se font sur `http://localhost:8084/api/scoring/...` **ou** par la gateway sur
`http://localhost:8080/api/scoring/...` (même chemin, route `lb://SCORING-SERVICE`).

**Prérequis** : MySQL (script `database/scoring_db.sql` exécuté), RabbitMQ (voir *Installer RabbitMQ*, console
http://localhost:15672, `guest` / `guest`), Eureka (8761), MS1 school-class (MS2 vérifie la classe à chaque soumission),
MS2 challenge (8082), MS4 (8084), gateway (8080).
Variables possibles : `RABBITMQ_HOST`, `RABBITMQ_PORT`, `RABBITMQ_USER`, `RABBITMQ_PASSWORD`.
RabbitMQ n'entre pas dans `/actuator/health` (`management.health.rabbit.enabled=false`) : s'il est arrêté, MS4 reste `UP`
dans Eureka, l'API et le scénario synchrone fonctionnent, et le listener se reconnecte tout seul quand RabbitMQ revient.

#### 1. Succès synchrone → 201
1. Créer un challenge `ACTIVE` dans MS2 : `POST http://localhost:8082/api/challenges`
   ```json
   {"title":"Zero waste week","description":"No plastic","category":"WASTE","targetPoints":50}
   ```
   (le `status` vaut `ACTIVE` par défaut ; l'`id` renvoyé est 1 sur une base vide)
2. Vérifier la lecture par Feign : `GET /api/scoring/challenges/1` → 200 avec le challenge lu dans MS2
3. `POST /api/scoring/challenge-rewards`
   ```json
   {"pupilId":"3","classId":"1","challengeId":1,"submissionId":12}
   ```
   → **201**, header `Location: .../api/scoring/score-entries/{id}`, corps :
   `scoreEntry` (`sourceType` `SUBMISSION`, `sourceId` `submission-12`, `points` 50), `challenge` (lu dans MS2)
   et `pupilTotalPoints` = **80** (30 points de test + 50)
4. L'élève 3 passe 50 points : `GET /api/scoring/pupils/3/badges` contient maintenant `ECO_STARTER` (attribution automatique)
5. Console MS4 :
   ```
   LoadBalancer chose CHALLENGE-SERVICE -> 192.168.x.x:8082 (instance challenge-service:8082)
   [ChallengeClient#findById] ---> GET http://CHALLENGE-SERVICE/api/challenges/1 HTTP/1.1
   [ChallengeClient#findById] <--- HTTP/1.1 200 (35ms)
   ```

#### 2. Challenge inexistant → 404
`POST /api/scoring/challenge-rewards` avec `"challengeId":999` (ou `GET /api/scoring/challenges/999`)
→ **404** Problem Details `Challenge not found in CHALLENGE-SERVICE`. Le log Feign montre `<--- HTTP/1.1 404`.
Rien n'est enregistré dans MS4, et ce 404 ne compte pas comme un échec pour le circuit breaker.

#### 3. Même submissionId une deuxième fois → 409
Renvoyer exactement la requête du scénario 1 → **409** `Points for SUBMISSION submission-12 have already been recorded`.
Le total de l'élève ne change pas. (Autres 409 : challenge dont le `status` n'est pas `ACTIVE`, ou `targetPoints` absent / ≤ 0.)

#### 4. MS2 arrêté → 503, puis circuit breaker ouvert
1. Arrêter MS2, puis envoyer `POST /api/scoring/challenge-rewards` (ou `GET /api/scoring/challenges/1`)
   → **503** `CHALLENGE-SERVICE unavailable, try again later` (jamais un 500).
   Console : `CHALLENGE-SERVICE call failed for challenge 1 (...), fallback returns 503`
   (`Connection refused` tant qu'Eureka liste encore MS2, puis `Load balancer does not contain an instance for the service CHALLENGE-SERVICE`)
2. Rappeler au moins 5 fois : avec 50 % d'échecs sur la fenêtre, le circuit passe `OPEN`.
   Les réponses 503 sont alors immédiates, **sans aucun log Feign** (MS2 n'est plus appelé) ; la cause logguée devient
   `CallNotPermittedException: CircuitBreaker 'ChallengeClient#findById(Long)' is OPEN`
3. Redémarrer MS2 : après 10 s le circuit passe `HALF_OPEN`, les 3 appels de test réussissent, il redevient `CLOSED`
   et le scénario 1 fonctionne de nouveau (avec un nouveau `submissionId`)

#### 5. Répartition de charge entre deux instances de MS2
1. Lancer une deuxième instance de MS2 avec la variable d'environnement `PORT=8092`
   (ou `mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8092`)
2. Dashboard Eureka http://localhost:8761 : `CHALLENGE-SERVICE` a 2 instances, `challenge-service:8082` et `challenge-service:8092`
3. Appeler plusieurs fois `GET /api/scoring/challenges/1` : la console MS4 alterne (Round Robin)
   ```
   LoadBalancer chose CHALLENGE-SERVICE -> 192.168.x.x:8082 (instance challenge-service:8082)
   LoadBalancer chose CHALLENGE-SERVICE -> 192.168.x.x:8092 (instance challenge-service:8092)
   ```
   Le log Feign affiche toujours `http://CHALLENGE-SERVICE/...` : c'est le nom logique, l'instance réelle est donnée par
   `LoadBalancedCallLogger` (`feignClient/`). Aucune URL n'a été modifiée dans MS4.
4. Arrêter une des deux instances : après sa disparition d'Eureka, tous les appels partent vers l'autre, sans erreur

#### 6. Asynchrone avec RabbitMQ
Attention : les données de test de MS4 contiennent déjà `submission-1` à `submission-4`. Une soumission de MS2 avec
l'id 1 à 4 serait donc ignorée comme « déjà comptée » : utiliser une soumission dont l'id est ≥ 5 (en créer plusieurs si besoin).

1. RabbitMQ démarré, MS4 démarré : la console RabbitMQ (onglet *Queues*) montre `scoring.submission-approved`,
   liée à l'exchange `eco.events` avec la clé `submission.approved`
2. Créer une soumission dans MS2 pour l'élève 1 (100 points dans les données de test) :
   `POST http://localhost:8082/api/challenges/1/submissions`
   ```json
   {"classId":1,"pupilId":1,"description":"No plastic all week"}
   ```
3. La valider : `PATCH http://localhost:8082/api/submissions/{id}/review?approved=true&teacherId=7`
4. Console MS4 :
   ```
   Event submission.approved received: SubmissionApprovedEvent[submissionId=5, challengeId=1, classId=1, pupilId=1, teacherId=7, points=50, status=APPROVED]
   Event processed: 50 points recorded for pupil 1 (submission 5, score entry 11)
   ```
5. `GET /api/scoring/score-entries?pupilId=1&sourceType=SUBMISSION` → nouvelle entrée `submission-5` de 50 points
6. `GET /api/scoring/pupils/1/badges` → `ECO_FRIEND` attribué automatiquement (total 150) ;
   `GET /api/scoring/pupils/1/score` → 150
7. **Message en attente** : arrêter MS4, créer et valider une autre soumission dans MS2. Dans la console RabbitMQ, la file
   `scoring.submission-approved` contient 1 message *Ready*. Redémarrer MS4 : le message est consommé au démarrage
   (mêmes logs qu'à l'étape 4) et la file revient à 0
8. **Pas de double paiement** : `POST /api/scoring/challenge-rewards` avec le même `submissionId` → 409 ;
   un message reçu pour une soumission déjà payée en synchrone donne seulement
   `Event already processed, nothing to do: ...` (log INFO, pas de boucle)
9. **Dead-letter queue** : dans la console RabbitMQ, onglet *Exchanges* → `eco.events` → *Publish message*,
   routing key `submission.approved`, propriété `content_type` = `application/json`, payload `{"submissionId":99}`
   (sans `pupilId` ni `classId`). Console MS4 : `Event submission.approved received: ...` puis l'erreur du rejet.
   Onglet *Queues* : le message n'est pas revenu dans `scoring.submission-approved`, il est dans
   `scoring.submission-approved.dlq` (*Get messages* pour le lire). Aucune entrée de score n'a été créée.
10. **Points d'un quiz (`quiz.passed`)** : créer un quiz actif avec des points dans MS3 (`POST http://localhost:8083/api/quizzes`,
    `"pointsAwarded":20` et une question avec une bonne réponse), puis `POST /api/quizzes/{id}/submit` avec
    `{"pupilId":1,"answers":[{"questionId":..,"optionId":..}]}` (bonne réponse). Console MS4 :
    `Event quiz.passed received: ...` puis `Event processed: 20 points recorded for pupil 1 (quiz .., attempt .., ...)`.
    `GET /api/scoring/score-entries?pupilId=1&sourceType=QUIZ` → nouvelle entrée `quiz-attempt-{attemptId}`.
