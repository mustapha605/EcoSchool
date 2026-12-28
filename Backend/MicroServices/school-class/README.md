# school-class microservice

Spring Boot 3.2.5 / Java 17 service managing **Schools**, **Classes**, and **Pupils** for the Eco-awareness platform.

## Run
```bash
mvn spring-boot:run
```
- Port: `8081`
- Swagger UI: http://localhost:8081/swagger-ui.html
- OpenAPI JSON: http://localhost:8081/v3/api-docs
- H2 Console: http://localhost:8081/h2

## Endpoints
| Method | Path | Description |
|---|---|---|
| GET | /api/schools/hello | Health check |
| GET | /api/schools | List all schools |
| POST | /api/schools | Register a school |
| POST | /api/schools/{schoolId}/classes | Create a class for a school |
| GET | /api/classes | List classes |
| GET | /api/classes/{id} | Get class details by ID |
| PUT | /api/classes/{id}/teacher | Validate and assign a teacher through user-service |
| POST | /api/classes/{id}/pupils | Enroll a pupil and publish an event |

On startup, an empty database receives one demo school and two classes. Use `GET /api/schools` and `GET /api/classes` to read their generated IDs. The demo data is added only when both tables are empty.

To create a school, send only its details (do not send IDs or nested classes):
```json
{
  "name": "My School",
  "city": "Rabat",
  "postalCode": "10000",
  "country": "Morocco",
  "principalEmail": "principal@example.test"
}
```

Then create its class with `POST /api/schools/{schoolId}/classes`:
```json
{
  "name": "6A",
  "gradeLevel": "6",
  "academicYear": "2026-2027"
}
```
