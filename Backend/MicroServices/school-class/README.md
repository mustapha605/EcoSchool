# school-class microservice

Spring Boot 3.5 / Java 17 service for schools and classes. It registers with the project's Eureka server and exposes Spring Boot Actuator health, info, and metrics endpoints as required by the Eureka and Actuator workshops.

## Run

Start the Eureka server on port `8761`, then run this service from this directory:

```powershell
./mvnw.cmd spring-boot:run
```

The service uses port `8081` by default. To start another instance for the Eureka workshop, use a different port:

```powershell
$env:PORT = "8091"
./mvnw.cmd spring-boot:run
```

Both instances register under `SCHOOL-CLASS-SERVICE` in the Eureka dashboard at <http://localhost:8761>.

## Actuator endpoints

| Endpoint | Purpose |
|---|---|
| `/actuator/health` | Service and database health component details, including the custom `schoolDatabase` indicator |
| `/actuator/info` | Service name, version, description, and team |
| `/actuator/metrics` | Available application and JVM metrics |

For the default port, these are available at `http://localhost:8081/actuator/health`, `http://localhost:8081/actuator/info`, and `http://localhost:8081/actuator/metrics`.

## Existing API endpoints

| Method | Path | Description |
|---|---|---|
| GET | `/api/schools/hello` | Hello response |
| GET | `/api/schools` | List schools |
| POST | `/api/schools` | Register a school |
| GET | `/api/classes` | List classes, optionally filtered by `schoolId` |
| GET | `/api/classes/{id}` | Get class details by ID |

Swagger UI: <http://localhost:8081/swagger-ui.html>

OpenAPI JSON: <http://localhost:8081/v3/api-docs>

H2 console: <http://localhost:8081/h2>
