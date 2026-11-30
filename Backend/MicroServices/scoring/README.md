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
├── config/        OpenApiConfig
├── controller/    BadgeController, PupilBadgeController, ScoreEntryController, ScoringController
├── dto/           records Request / Response
├── entity/        Badge, PupilBadge, ScoreEntry, SourceType
├── exception/     GlobalExceptionHandler, ResourceNotFoundException, ConflictException, BadRequestException
├── mapper/        ScoringMapper (méthodes statiques entité <-> DTO)
├── repository/    BadgeRepository, PupilBadgeRepository, ScoreEntryRepository
├── service/       BadgeService, PupilBadgeService, ScoreEntryService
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

