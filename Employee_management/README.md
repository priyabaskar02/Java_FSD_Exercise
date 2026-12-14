# Employee Management REST API

Spring Boot 3 + MongoDB Atlas CRUD service for managing employees cleanly with DTO validation, OpenAPI/Swagger UI, and centralized exception handling.

## Configuration

Update `src/main/resources/application.properties` or pass environment variables:

```properties
spring.application.name=employee-management
spring.data.mongodb.uri=mongodb+srv://<username>:<password>@<cluster-url>/employee_management_db?retryWrites=true&w=majority
spring.data.mongodb.database=employee_management_db
server.port=8080
```

## Endpoints

* `POST /api/employees` — Create a new employee (unique email enforced)
* `GET /api/employees` — List all employees
* `GET /api/employees/{id}` — Fetch employee by ID
* `PUT /api/employees/{id}` — Update employee details
* `PATCH /api/employees/{id}/status` — Update employee status (`ACTIVE`, `INACTIVE`, `ON_LEAVE`)
* `DELETE /api/employees/{id}` — Delete employee by ID

Swagger UI is available at `http://localhost:8080/swagger-ui.html`.
