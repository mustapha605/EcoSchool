# challenge microservice

Spring Boot 3.5.0 / Java 17 service managing **Eco-challenges**, **Proof Submissions**, and **Teacher Validations**.

## Eureka Discovery Client (Atelier 2)

This microservice registers itself as `challenge-service` with a separately running Eureka server.
The default server URL is `http://localhost:8761/eureka/`; set
`EUREKA_CLIENT_SERVICEURL_DEFAULTZONE` to override it (for example, when the service runs in Docker).

```bash
# Start Eureka Server
cd Backend/Infrastructure/eureka-server && ./mvnw.cmd spring-boot:run

# Start Challenge Service
cd Backend/MicroServices/challenge && ./mvnw.cmd spring-boot:run
```

Once running, `CHALLENGE-SERVICE` appears as UP on the Eureka dashboard at `http://localhost:8761`.

## Run
```bash
./mvnw.cmd spring-boot:run
```
- Port: `8082`
- Swagger UI: http://localhost:8082/swagger-ui.html
- OpenAPI Docs: http://localhost:8082/v3/api-docs
- H2 Console: http://localhost:8082/h2

## Endpoints
| Method | Path | Description |
|---|---|---|
| GET | /api/challenges/hello | Hello endpoint (Atelier 1) |
| GET | /api/challenge/hello | Hello endpoint alias |
| GET | /api/challenges | List active challenges |
| POST | /api/challenges | Create a challenge |
| GET | /api/challenges/{id} | Get challenge details |
| POST | /api/challenges/{id}/submissions | Submit challenge proof |
| GET | /api/challenges/{id}/submissions | List submissions |
| PUT | /api/challenges/submissions/{subId}/review | Validate or reject submission |
