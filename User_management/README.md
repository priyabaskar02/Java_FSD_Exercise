# User Registration API

Spring Boot 3.5.7 (Java 21, Maven) REST API for user registration with MongoDB Atlas storage, BCrypt password hashing, bean validation, global exception handling, and Swagger UI.

## Quick start
```bash
mvn clean install
mvn spring-boot:run
- Swagger UI: http://localhost:8080/swagger-ui/index.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs

## Endpoints
| Method | Path | Result |
|---|---|---|
| POST | `/api/users` or `/api/auth/register` | 201 Created / 400 / 409 |
| GET | `/api/users` | 200 OK |
| GET | `/api/users/{id}` | 200 OK / 404 |
| PUT | `/api/users/{id}` | 200 OK / 400 / 404 / 409 |
| DELETE | `/api/users/{id}` | 200 OK / 404 |

## User fields
| Field | Rule |
|---|---|
| `fullName` / `name` | required, non-blank |
| `email` | required, valid format, unique |
| `password` | required, hashed with BCrypt |
| `role` / `status` | optional / default value |
