# User Registration API

Spring Boot 3.5.7 (Java 21, Maven) REST API for user registration with in-memory `ArrayList` storage, BCrypt password hashing, bean validation, global exception handling and Swagger UI.

## Quick start
```bash
mvn clean install
mvn spring-boot:run
```
- Swagger UI: http://localhost:8080/swagger-ui/index.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs

## Endpoints
| Method | Path | Result |
|---|---|---|
| POST | `/api/users/register` | 201 Created |
| GET | `/api/users` | 200 OK |
| GET | `/api/users/{id}` | 200 OK / 404 |
| PUT | `/api/users/{id}` | 200 OK / 404 / 409 |
| DELETE | `/api/users/{id}` | 204 No Content / 404 |

## Project layout
```
src/main/java/com/training/userregistration/
├── UserRegistrationApplication.java
├── model/        User
├── dto/          RegisterRequest, UpdateUserRequest, UserResponse
├── service/      UserService
├── controller/   UserController
├── config/       PasswordConfig, OpenApiConfig
└── common/       ApiResponse, ErrorResponse, exception/
```

## Build workflow (step by step)
Full phase-by-phase guide with all the code: [docs/BUILD_GUIDE.md](docs/BUILD_GUIDE.md)
(interactive HTML version: [docs/build-guide.html](docs/build-guide.html)).

1. Project initialization (Spring Initializr)
2. Build configuration (`pom.xml`)
3. Package structure
4. Application entry point
5. Model layer
6. DTO layer
7. Configuration layer
8. Common response layer
9. Common exception layer
10. Business logic layer (service)
11. REST controller layer
12. Compile, run and document
13. API verification
14. Negative testing

> Data is stored in an `ArrayList`; restarting the app clears all users.
