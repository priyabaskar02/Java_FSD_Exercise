# Spring Boot User Registration – Student Build Guide

Step-by-step workflow to build the project from scratch, with the complete code for every file.
(The original interactive version is in [`build-guide.html`](build-guide.html) – open it in a browser.)

## What you are going to build
A REST API that lets a client register users and perform CRUD operations. User data is stored in a Java `ArrayList`, so this version does **not** use a database.

| Feature | Details |
|---|---|
| Operations | Register, list, fetch by ID, update and delete users |
| Validation | Required fields, email format, password length, mobile number |
| Password handling | BCrypt hashing through Spring's `PasswordEncoder` |
| API documentation | Swagger UI generated from OpenAPI |

> **Limitation:** `ArrayList` data exists only while the application is running. Restarting clears all users. This is a learning exercise, not a production system.

## How to use this guide
1. Follow the numbered phases in order.
2. Create each file at the exact path shown.
3. Copy the complete code, save, and continue.
4. Run the checkpoints when instructed. Do not skip compile errors.

---

## Phase 1 – Project initialization
Open [Spring Initializr](https://start.spring.io) and select:

| Setting | Value |
|---|---|
| Project | Maven |
| Language | Java |
| Spring Boot | 3.5.7 |
| Group | com.training |
| Artifact | user-registration |
| Package name | com.training.userregistration |
| Packaging | Jar |
| Java | 21 |

Dependencies: **Spring Web**, **Validation**. Click Generate, extract the ZIP and open the `user-registration` folder in VS Code or IntelliJ.

Verify Java and Maven:
```bash
java -version
mvn -version
```
Confirm Java 21 is active and Maven is installed.

## Phase 2 – Build configuration
Replace the contents of `pom.xml` with:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.5.7</version>
        <relativePath/>
    </parent>

    <groupId>com.training</groupId>
    <artifactId>user-registration</artifactId>
    <version>0.0.1-SNAPSHOT</version>
    <name>user-registration</name>
    <description>Spring Boot User Registration API using ArrayList</description>

    <properties>
        <java.version>21</java.version>
    </properties>

    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.security</groupId>
            <artifactId>spring-security-crypto</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springdoc</groupId>
            <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
            <version>2.8.9</version>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>
```
Download dependencies and compile (project root, same level as `pom.xml`):
```bash
mvn clean install
```
**Checkpoint:** Maven should finish with `BUILD SUCCESS`.

## Phase 3 – Package structure
Inside `src/main/java/com/training/userregistration/` create the packages `model`, `dto`, `service`, `controller`, `config`, and `common` (with a nested `exception` package). The main application class stays directly in the base package.

```
user-registration/
├── pom.xml
└── src/main/java/com/training/userregistration/
    ├── UserRegistrationApplication.java
    ├── model/
    ├── dto/
    ├── service/
    ├── controller/
    ├── config/
    └── common/
        ├── ApiResponse.java
        ├── ErrorResponse.java
        └── exception/
```
> **Common mistake:** do not create these packages next to `com` or inside `src/main/resources`.

## Phase 4 – Application entry point
`src/main/java/com/training/userregistration/UserRegistrationApplication.java`

`@SpringBootApplication` enables auto-configuration and component scanning.

```java
package com.training.userregistration;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class UserRegistrationApplication {

    public static void main(String[] args) {
        SpringApplication.run(UserRegistrationApplication.class, args);
    }
}
```
First startup check (stop with `Ctrl + C` afterwards):
```bash
mvn spring-boot:run
```

## Phase 5 – Model layer
`src/main/java/com/training/userregistration/model/User.java`

Represents one user. The password field is internal only; the API never exposes it.

```java
package com.training.userregistration.model;

public class User {

    private Integer id;
    private String firstName;
    private String lastName;
    private String email;

    // Store a BCrypt hash, never the original password.
    private String password;

    private String mobileNumber;

    public User() {
    }

    public User(Integer id, String firstName, String lastName,
                String email, String password, String mobileNumber) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.password = password;
        this.mobileNumber = mobileNumber;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getMobileNumber() { return mobileNumber; }
    public void setMobileNumber(String mobileNumber) { this.mobileNumber = mobileNumber; }
}
```
## Phase 6 – DTO layer
DTOs define the data exchanged between client and API.

### 1. RegisterRequest
`src/main/java/com/training/userregistration/dto/RegisterRequest.java` – validation annotations check required fields, email format, password length and mobile number.

```java
package com.training.userregistration.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class RegisterRequest {

    @NotBlank(message = "First name is required")
    @Size(max = 50, message = "First name cannot exceed 50 characters")
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(max = 50, message = "Last name cannot exceed 50 characters")
    private String lastName;

    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid email address")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 72, message = "Password must be between 8 and 72 characters")
    private String password;

    @NotBlank(message = "Mobile number is required")
    @Pattern(regexp = "^[0-9]{10}$", message = "Mobile number must contain exactly 10 digits")
    private String mobileNumber;

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getMobileNumber() { return mobileNumber; }
    public void setMobileNumber(String mobileNumber) { this.mobileNumber = mobileNumber; }
}
```
### 2. UpdateUserRequest
`src/main/java/com/training/userregistration/dto/UpdateUserRequest.java` – no password field, so a profile update never changes the password.

```java
package com.training.userregistration.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class UpdateUserRequest {

    @NotBlank(message = "First name is required")
    @Size(max = 50)
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(max = 50)
    private String lastName;

    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid email address")
    private String email;

    @NotBlank(message = "Mobile number is required")
    @Pattern(regexp = "^[0-9]{10}$", message = "Mobile number must contain exactly 10 digits")
    private String mobileNumber;

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getMobileNumber() { return mobileNumber; }
    public void setMobileNumber(String mobileNumber) { this.mobileNumber = mobileNumber; }
}
```
### 3. UserResponse
`src/main/java/com/training/userregistration/dto/UserResponse.java` – a Java record with no password component.

```java
package com.training.userregistration.dto;

public record UserResponse(
        Integer id,
        String firstName,
        String lastName,
        String email,
        String mobileNumber
) {
}
```
## Phase 7 – Configuration layer
### 1. PasswordConfig
`src/main/java/com/training/userregistration/config/PasswordConfig.java` – registers the `PasswordEncoder` bean, injected into `UserService`.

```java
package com.training.userregistration.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class PasswordConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
```
### 2. OpenApiConfig
`src/main/java/com/training/userregistration/config/OpenApiConfig.java` – API title, version and description for OpenAPI.

```java
package com.training.userregistration.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(info = @Info(
        title = "User Registration API",
        version = "1.0",
        description = "Beginner Spring Boot user registration and CRUD API"
))
public class OpenApiConfig {
}
```
## Phase 8 – Common response layer
Create the `common` package directly under `com.training.userregistration`.

### 1. ApiResponse
`src/main/java/com/training/userregistration/common/ApiResponse.java` – generic wrapper for successful responses.

```java
package com.training.userregistration.common;

import java.time.LocalDateTime;

public record ApiResponse<T>(
        boolean success,
        String message,
        T data,
        LocalDateTime timestamp
) {
    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(true, message, data, LocalDateTime.now());
    }
}
```
### 2. ErrorResponse
`src/main/java/com/training/userregistration/common/ErrorResponse.java` – time, status, error category, message and optional field errors.

```java
package com.training.userregistration.common;

import java.time.LocalDateTime;
import java.util.Map;

public record ErrorResponse(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        Map<String, String> validationErrors
) {
}
```
## Phase 9 – Common exception layer
All three files belong to package `com.training.userregistration.common.exception`.

### 1. ResourceNotFoundException (→ HTTP 404)
`src/main/java/com/training/userregistration/common/exception/ResourceNotFoundException.java`

```java
package com.training.userregistration.common.exception;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
```
### 2. DuplicateEmailException (→ HTTP 409)
`src/main/java/com/training/userregistration/common/exception/DuplicateEmailException.java`

```java
package com.training.userregistration.common.exception;

public class DuplicateEmailException extends RuntimeException {
    public DuplicateEmailException(String message) {
        super(message);
    }
}
```
### 3. GlobalExceptionHandler
`src/main/java/com/training/userregistration/common/exception/GlobalExceptionHandler.java` – `@RestControllerAdvice`: 404 missing user, 409 duplicate email, 400 validation failure, 500 unexpected error.

```java
package com.training.userregistration.common.exception;

import com.training.userregistration.common.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException ex) {
        return buildError(HttpStatus.NOT_FOUND, "Resource not found", ex.getMessage(), null);
    }

    @ExceptionHandler(DuplicateEmailException.class)
    public ResponseEntity<ErrorResponse> handleDuplicate(DuplicateEmailException ex) {
        return buildError(HttpStatus.CONFLICT, "Duplicate resource", ex.getMessage(), null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> validationErrors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
                validationErrors.putIfAbsent(error.getField(), error.getDefaultMessage()));

        ErrorResponse body = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.BAD_REQUEST.value(),
                "Validation failed",
                "One or more fields contain invalid values",
                validationErrors
        );
        return ResponseEntity.badRequest().body(body);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception ex) {
        return buildError(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Internal server error",
                "An unexpected error occurred",
                null
        );
    }

    private ResponseEntity<ErrorResponse> buildError(
            HttpStatus status, String error, String message, Map<String, String> details) {
        ErrorResponse body = new ErrorResponse(
                LocalDateTime.now(), status.value(), error, message, details);
        return ResponseEntity.status(status).body(body);
    }
}
```
## Phase 10 – Business logic layer
`src/main/java/com/training/userregistration/service/UserService.java`

| Method | Purpose |
|---|---|
| `register()` | Normalize email, check duplicate, hash password, create user, add to ArrayList |
| `getAllUsers()` | Stream users and map to response DTOs |
| `getUserById()` | Find user or throw `ResourceNotFoundException` |
| `updateUser()` | Find user, check email uniqueness, update profile fields |
| `deleteUser()` | Find and remove the user |
| `toResponse()` | Build response data without the password |

```java
package com.training.userregistration.service;

import com.training.userregistration.dto.RegisterRequest;
import com.training.userregistration.dto.UpdateUserRequest;
import com.training.userregistration.dto.UserResponse;
import com.training.userregistration.common.exception.DuplicateEmailException;
import com.training.userregistration.common.exception.ResourceNotFoundException;
import com.training.userregistration.model.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class UserService {

    // Temporary in-memory storage. Data is lost when the application stops.
    private final List<User> users = new ArrayList<>();

    private final PasswordEncoder passwordEncoder;
    private int nextId = 1;

    public UserService(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    public UserResponse register(RegisterRequest request) {
        String email = normalizeEmail(request.getEmail());

        boolean emailExists = users.stream()
                .anyMatch(user -> user.getEmail().equalsIgnoreCase(email));

        if (emailExists) {
            throw new DuplicateEmailException("An account with this email already exists");
        }

        User user = new User(
                nextId++,
                request.getFirstName().trim(),
                request.getLastName().trim(),
                email,
                passwordEncoder.encode(request.getPassword()),
                request.getMobileNumber()
        );

        users.add(user);
        return toResponse(user);
    }

    public List<UserResponse> getAllUsers() {
        return users.stream()
                .map(this::toResponse)
                .toList();
    }

    public UserResponse getUserById(Integer id) {
        return toResponse(findUser(id));
    }

    public UserResponse updateUser(Integer id, UpdateUserRequest request) {
        User user = findUser(id);
        String email = normalizeEmail(request.getEmail());

        boolean emailUsedByAnotherUser = users.stream()
                .anyMatch(existing -> existing.getEmail().equalsIgnoreCase(email)
                        && !existing.getId().equals(id));

        if (emailUsedByAnotherUser) {
            throw new DuplicateEmailException("That email is already used by another user");
        }

        user.setFirstName(request.getFirstName().trim());
        user.setLastName(request.getLastName().trim());
        user.setEmail(email);
        user.setMobileNumber(request.getMobileNumber());

        return toResponse(user);
    }

    public void deleteUser(Integer id) {
        User user = findUser(id);
        users.remove(user);
    }

    private User findUser(Integer id) {
        return users.stream()
                .filter(user -> user.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private UserResponse toResponse(User user) {
        // Password is intentionally excluded from all API responses.
        return new UserResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getMobileNumber()
        );
    }
}
```
Java concepts to identify: `ArrayList`, `stream()` / `anyMatch()` / `filter()` / `findFirst()`, `orElseThrow()`, `this::toResponse`, constructor injection.

## Phase 11 – REST controller layer
`src/main/java/com/training/userregistration/controller/UserController.java`

```java
package com.training.userregistration.controller;

import com.training.userregistration.common.ApiResponse;
import com.training.userregistration.dto.RegisterRequest;
import com.training.userregistration.dto.UpdateUserRequest;
import com.training.userregistration.dto.UserResponse;
import com.training.userregistration.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Operation(summary = "Register a new user")
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserResponse>> register(
            @Valid @RequestBody RegisterRequest request) {
        UserResponse user = userService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("User registered successfully", user));
    }

    @Operation(summary = "Get all registered users")
    @GetMapping
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllUsers() {
        return ResponseEntity.ok(
                ApiResponse.success("Users retrieved successfully", userService.getAllUsers()));
    }

    @Operation(summary = "Get a user by ID")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(@PathVariable Integer id) {
        return ResponseEntity.ok(
                ApiResponse.success("User retrieved successfully", userService.getUserById(id)));
    }

    @Operation(summary = "Update user details")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> updateUser(
            @PathVariable Integer id,
            @Valid @RequestBody UpdateUserRequest request) {
        return ResponseEntity.ok(
                ApiResponse.success("User updated successfully", userService.updateUser(id, request)));
    }

    @Operation(summary = "Delete a user")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Integer id) {
        userService.deleteUser(id);
        return ResponseEntity.ok(ApiResponse.success("User deleted successfully", null));
    }
}
```
| Annotation | Meaning |
|---|---|
| `@RestController` | Declares a REST controller |
| `@RequestMapping` | Base route `/api/users` |
| `@RequestBody` | Binds JSON to a DTO |
| `@PathVariable` | Reads the ID from the URL |
| `@PostMapping` / `@GetMapping` | Maps HTTP methods to Java methods |
| `ResponseEntity` | Controls status code and body |

## Phase 12 – Compile, run and document
```bash
mvn clean install
mvn spring-boot:run
```
Expected: Tomcat starts on port 8080.

- Swagger UI: http://localhost:8080/swagger-ui/index.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs

## Phase 13 – API verification
Use Swagger UI or Postman, in this order.

**1. `POST /api/users/register` → 201 Created**
```json
{
  "firstName": "Arun",
  "lastName": "Kumar",
  "email": "arun@example.com",
  "password": "StrongPass123",
  "mobileNumber": "9876543210"
}
```
Response (ID generated, password not returned):
```json
{
  "id": 1,
  "firstName": "Arun",
  "lastName": "Kumar",
  "email": "arun@example.com",
  "mobileNumber": "9876543210"
}
```
**2. `POST /api/users/register`** – another user (e.g. `priya@example.com`) → 201, ID 2 in a fresh run.

**3. `GET /api/users`** → 200 OK, JSON array.

**4. `GET /api/users/1`** → 200 OK, or 404 if missing.

**5. `PUT /api/users/1`** → 200 OK (no password field):
```json
{
  "firstName": "Arun Raj",
  "lastName": "Kumar",
  "email": "arun@example.com",
  "mobileNumber": "9876543210"
}
```
**6. `DELETE /api/users/1`** → 204 No Content; `GET /api/users/1` afterwards → 404.

## Phase 14 – Negative testing
| Scenario | Expected |
|---|---|
| Register an email already in use | 409 Conflict |
| Invalid email format | 400 Bad Request |
| Missing first name | 400 Bad Request |
| Mobile number not exactly 10 digits | 400 Bad Request |
| Password shorter than 8 characters | 400 Bad Request |
| Get non-existing user ID | 404 Not Found |
| Update non-existing user ID | 404 Not Found |
| Delete non-existing user ID | 404 Not Found |

Restarting the app empties the ArrayList and IDs restart from 1.

## Request workflow recap
```
Postman / Swagger → JSON request → Controller → DTO validation → Service → User model → ArrayList
```
The response travels back through the service and controller as a `UserResponse` (without the password).
