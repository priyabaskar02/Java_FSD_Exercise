# Employee Management API

Spring Boot 3.5.7 (Java 21, Maven) REST API for employee management with in-memory `ArrayList` storage, bean validation, global exception handling and Swagger UI. Built with the same structure as the User Registration project.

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
| POST | `/api/employees` | 201 Created / 400 / 409 |
| GET | `/api/employees` | 200 OK |
| GET | `/api/employees?department=IT` | 200 OK (filtered) |
| GET | `/api/employees/{id}` | 200 OK / 404 |
| PUT | `/api/employees/{id}` | 200 OK / 400 / 404 / 409 |
| DELETE | `/api/employees/{id}` | 200 OK / 404 |

## Employee fields
| Field | Rule |
|---|---|
| firstName, lastName | required, max 50 chars |
| email | required, valid format, unique (case-insensitive) |
| mobileNumber | required, exactly 10 digits |
| department, designation | required, max 50 chars |
| salary | required, greater than 0 |
| joiningDate | required, `yyyy-MM-dd`, not in the future |

Sample request body:
```json
{
  "firstName": "Priya",
  "lastName": "Sharma",
  "email": "priya.sharma@company.com",
  "mobileNumber": "9876543210",
  "department": "IT",
  "designation": "Software Engineer",
  "salary": 55000,
  "joiningDate": "2024-06-15"
}
```

## Project layout
```
src/main/java/com/training/employeemanagement/
├── EmployeeManagementApplication.java
├── model/        Employee
├── dto/          CreateEmployeeRequest, UpdateEmployeeRequest, EmployeeResponse
├── service/      EmployeeService
├── controller/   EmployeeController
├── config/       OpenApiConfig
└── common/       ApiResponse, ErrorResponse, exception/
```

## Build workflow
Phase-by-phase guide with all the code: [docs/BUILD_GUIDE.md](docs/BUILD_GUIDE.md)

> Data is stored in an `ArrayList`; restarting the app clears all employees.
