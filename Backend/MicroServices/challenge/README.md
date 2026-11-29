# challenge microservice

Spring Boot 3.5.0 / Java 17 service managing **Eco-challenges**, **Proof Submissions**, and **Teacher Validations**.

## Eureka Discovery Client & API Gateway (Atelier 2 & 3)

This microservice registers itself as `challenge-service` with Eureka server and routes through the Spring Cloud API Gateway.

- Port: `8082`
- Nom dans Eureka : `CHALLENGE-SERVICE` (`spring.application.name=challenge-service`)
- Default Eureka URL: `http://localhost:8761/eureka/`
- API Gateway Port: `8080`

### Démarrage des services
```bash
# 1. Démarrer le serveur Eureka
cd Backend/Infrastructure/eureka-server && ./mvnw.cmd spring-boot:run

# 2. Démarrer l'API Gateway
cd Backend/Infrastructure/api-gateway && ./mvnw.cmd spring-boot:run

# 3. Démarrer le microservice challenge
cd Backend/MicroServices/challenge && ./mvnw.cmd spring-boot:run
```

### Accès direct vs via API Gateway

| Service | Accès direct | Accès via API Gateway |
|---|---|---|
| Hello endpoint | `http://localhost:8082/api/challenges/hello` | `http://localhost:8080/challenge-service/api/challenges/hello` ou `http://localhost:8080/challenge/hello` |
| Swagger UI | `http://localhost:8082/swagger-ui.html` | `http://localhost:8080/challenge-service/swagger-ui.html` |
| Health Actuator | `http://localhost:8082/actuator/health` | `http://localhost:8080/challenge-service/actuator/health` |
| Info Actuator | `http://localhost:8082/actuator/info` | `http://localhost:8080/challenge-service/actuator/info` |

## Endpoints
| Method | Path | Description |
|---|---|---|
| GET | /api/challenges/hello | Hello endpoint (Atelier 1) |
| GET | /api/challenge/hello | Hello endpoint alias (API Gateway) |
| GET | /api/challenges | List active challenges |
| POST | /api/challenges | Create a challenge |
| GET | /api/challenges/{id} | Get challenge details |
| POST | /api/challenges/{id}/submissions | Submit challenge proof |
| GET | /api/challenges/{id}/submissions | List submissions |
| PUT | /api/challenges/submissions/{subId}/review | Validate or reject submission |
