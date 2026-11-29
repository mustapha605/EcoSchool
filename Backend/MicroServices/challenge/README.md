# challenge microservice

Spring Boot 3.5.0 / Java 17 service managing **Eco-challenges**, **Proof Submissions**, and **Teacher Validations**.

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
