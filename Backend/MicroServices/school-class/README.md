# school-class microservice

Spring Boot 3.5 / Java 17 service that owns schools, classes, and pupils. Its REST API supplies school and pupil data to other services; class and pupil lookup endpoints are the synchronous contracts described in the project design.

## Architecture

- Owns its relational data store. Local runs use in-memory H2; Docker Compose points the service to its MySQL 8 container.
- Registers as `school-class-service` with Eureka and reports health through Actuator.
- Exposes REST and OpenAPI/Swagger contracts. It does not publish RabbitMQ events in this service scope.

## Run

Start Eureka on port `8761`, then run this service from this directory:

```powershell
./mvnw.cmd spring-boot:run
```

The service uses port `8081` by default. To run another instance for Eureka discovery, open a second terminal in this directory:

```powershell
$env:PORT = "8091"
./mvnw.cmd spring-boot:run
```

Both instances register under `SCHOOL-CLASS-SERVICE` in the Eureka dashboard at <http://localhost:8761>.

## REST API

| Method | Path | Purpose | Responses |
|---|---|---|---|
| GET | `/api/schools/hello` | Workshop hello endpoint | `200` |
| GET | `/api/schools?page=0&size=20` | Paged school list, including class counts | `200` |
| POST | `/api/schools` | Register a school | `201`, `400`, `409` |
| GET | `/api/schools/{id}` | Get school details | `200`, `404` |
| GET | `/api/classes?schoolId={id}` | List classes, optionally filtered by school | `200`, `400` |
| POST | `/api/classes` | Create a class for an existing school | `201`, `400`, `404` |
| GET | `/api/classes/{id}` | Get class data for synchronous service calls | `200`, `404` |
| POST | `/api/classes/{id}/pupils` | Enroll a pupil in a class | `201`, `400`, `404`, `409` |
| GET | `/api/pupils/{id}` | Get pupil data for synchronous service calls | `200`, `404` |

School creation example:

```json
{
  "name": "Eco School",
  "city": "Tunis",
  "postalCode": "1000",
  "country": "Tunisia",
  "principalEmail": "principal@example.tn"
}
```

Class creation example:

```json
{
  "name": "6A",
  "gradeLevel": "6",
  "academicYear": "2026-2027",
  "schoolId": 1
}
```

Pupil enrollment example (`POST /api/classes/1/pupils`):

```json
{
  "firstName": "Amira",
  "lastName": "Ben Ali",
  "email": "amira@example.tn"
}
```

Invalid request fields return `400`, missing schools/classes/pupils return `404`, and duplicate school names, principal emails, or pupil emails return `409`.

## Eureka and Actuator

| Endpoint | Purpose |
|---|---|
| `/actuator/health` | Service health, H2/MySQL health, and the custom `schoolDatabase` check |
| `/actuator/info` | Service name, version, description, and team |
| `/actuator/metrics` | Available application and JVM metrics |

For the default port, open `http://localhost:8081/actuator/health`, `http://localhost:8081/actuator/info`, and `http://localhost:8081/actuator/metrics`.

Swagger UI: <http://localhost:8081/swagger-ui.html>

OpenAPI JSON: <http://localhost:8081/v3/api-docs>

H2 console for local runs: <http://localhost:8081/h2>
