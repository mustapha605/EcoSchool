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
- Test rapide : http://localhost:8084/api/hello

## Structure
```
database/scoring_db.sql
src/main/java/tn/esprit/ecoschool/scoring
├── common/config        OpenApiConfig, ApiDocs
├── common/exception     GlobalExceptionHandler, ResourceNotFoundException, ConflictException, BadRequestException
├── controller/  dto/  entity/  mapper/  repository/  service/
└── ScoringApplication.java
```

## Endpoints
| Méthode | URI | Rôle |
|---|---|---|
| GET | /api/badges, /api/badges/{id} | Catalogue des badges |
| POST / PUT / PATCH / DELETE | /api/badges[/{id}] | Gérer les badges (409 : code/nom déjà pris, badge déjà attribué) |
| GET | /api/score-entries?pupilId=&classId=&sourceType=&page=&size= | Historique des points (paginé) |
| GET | /api/score-entries/{id} | Une entrée |
| POST | /api/score-entries | Enregistrer des points (appelé par MS2 / MS3) + attribution automatique des badges |
| DELETE | /api/score-entries/{id} | Supprimer une entrée (pas de PUT/PATCH : historique non modifiable) |
| GET | /api/pupils/{pupilId}/badges[/{badgeId}] | Badges d'un élève |
| POST | /api/pupils/{pupilId}/badges | Attribution manuelle d'un badge |
| DELETE | /api/pupils/{pupilId}/badges/{badgeId} | Retirer un badge |
| GET | /api/pupils/{pupilId}/score | Score d'un élève |
| GET | /api/classes/{classId}/score | Score d'une classe |
| GET | /api/classes/leaderboard | Classement des classes |
| GET | /api/classes/{classId}/leaderboard | Classement des élèves d'une classe |
| GET | /api/leaderboard?classId= | Classement global des élèves |

## Règles métier
- Un même événement (`sourceType` + `sourceId`) n'est compté qu'une fois → 409
- Après chaque `POST /api/score-entries`, les badges avec `requiredPoints > 0` atteints par le nouveau total
  sont attribués automatiquement ; les badges à `requiredPoints = 0` sont attribués à la main uniquement
- Un élève n'a un badge qu'une fois → 409 ; un badge déjà attribué ne peut pas être supprimé → 409
- `pupilId` / `classId` appartiennent à MS1 et ne sont pas vérifiés (limite connue, à traiter avec OpenFeign + Eureka)
- Pas d'authentification dans cette version (gérée par MS1, sécurité ajoutée plus tard)
- URI sans version (`/api/...`), comme l'API JobBoard du cours

Toutes les erreurs sont au format Problem Details (RFC 9457) : 400, 404, 409.
