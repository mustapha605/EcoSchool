# User service

Spring Boot 3.5 / Java 17 microservice that keeps a local EcoSchool profile for each Keycloak user.

## Features

- JWT authentication with Keycloak realm roles mapped to `ROLE_ADMIN`, `ROLE_TEACHER` and `ROLE_PUPIL`.
- Just-in-time provisioning: `GET /api/users/me` creates the local profile on the first authenticated request.
- Profile CRUD: administrators can list/filter, change activation status and delete profiles; users can read and update their own profile.
- H2 persistence by default, Actuator health check and RabbitMQ events published to exchange `user.events` with routing keys `user.created` and `user.deactivated`.

## Run

```bash
mvn spring-boot:run
```

The default port is `8086`. Swagger is available at `/swagger-ui.html`; the H2 console is at `/h2` in local development.

## API

| Method | Endpoint | Access |
| --- | --- | --- |
| GET | `/api/users` | ADMIN |
| GET | `/api/users/{id}` | ADMIN or owner |
| GET | `/api/users/me` | authenticated |
| PUT | `/api/users/me` | authenticated |
| PATCH | `/api/users/{id}/status` | ADMIN |
| DELETE | `/api/users/{id}` | ADMIN |
| GET | `/api/users/statistics` | ADMIN |

`GET /api/users` accepts `role`, `schoolId`, `classId`, and the usual Spring pagination parameters.
