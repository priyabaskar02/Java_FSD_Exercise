<<<<<<< HEAD
# Spring Boot Employee Management – Student Build Guide

Step-by-step workflow to build the project from scratch, with the complete code for every file.

## What you are going to build
A REST API for employee CRUD operations. Data is stored in a Java `ArrayList` (no database).

| Feature | Details |
|---|---|
| Operations | Create, list (with department filter), fetch by ID, update, delete |
| Validation | Required fields, email format, 10-digit mobile, positive salary, past joining date |
| Errors | 400 validation, 404 not found, 409 duplicate email |
| API docs | Swagger UI via OpenAPI |

> **Limitation:** `ArrayList` data is lost when the app restarts.
=======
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
>>>>>>> 2d09753 (Complete user registration CRUD with MongoDB Atlas)

---

## Phase 1 – Project initialization
<<<<<<< HEAD
Use [Spring Initializr](https://start.spring.io): Maven, Java 21, Spring Boot 3.5.7, Group `com.training`, Artifact `employee-management`, package `com.training.employeemanagement`, dependencies **Spring Web** and **Validation**.

## Phase 2 – Build configuration
Replace `pom.xml`:
=======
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
>>>>>>> 2d09753 (Complete user registration CRUD with MongoDB Atlas)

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
<<<<<<< HEAD
    <artifactId>employee-management</artifactId>
    <version>0.0.1-SNAPSHOT</version>
    <name>employee-management</name>
    <description>Spring Boot Employee Management API using ArrayList</description>
=======
    <artifactId>user-registration</artifactId>
    <version>0.0.1-SNAPSHOT</version>
    <name>user-registration</name>
    <description>Spring Boot User Registration API using ArrayList</description>
>>>>>>> 2d09753 (Complete user registration CRUD with MongoDB Atlas)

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
<<<<<<< HEAD
=======
            <groupId>org.springframework.security</groupId>
            <artifactId>spring-security-crypto</artifactId>
        </dependency>
        <dependency>
>>>>>>> 2d09753 (Complete user registration CRUD with MongoDB Atlas)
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
<<<<<<< HEAD

Also set `src/main/resources/application.properties`:

```properties
spring.application.name=employee-management
```

## Phase 3 – Package structure
Create packages under `com.training.employeemanagement`: `model`, `dto`, `service`, `controller`, `config`, `common`, `common.exception`.

## Phase 4 – Application entry point
### `EmployeeManagementApplication.java`
```java
package com.training.employeemanagement;
=======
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
>>>>>>> 2d09753 (Complete user registration CRUD with MongoDB Atlas)

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
<<<<<<< HEAD
public class EmployeeManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(EmployeeManagementApplication.class, args);
    }
}
```

## Phase 5 – Model layer
### `model/Employee.java`
```java
package com.training.employeemanagement.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Employee {
=======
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
>>>>>>> 2d09753 (Complete user registration CRUD with MongoDB Atlas)

    private Integer id;
    private String firstName;
    private String lastName;
    private String email;
<<<<<<< HEAD
    private String mobileNumber;
    private String department;
    private String designation;
    private BigDecimal salary;
    private LocalDate joiningDate;

    public Employee() {
    }

    public Employee(Integer id, String firstName, String lastName, String email,
                    String mobileNumber, String department, String designation,
                    BigDecimal salary, LocalDate joiningDate) {
=======

    // Store a BCrypt hash, never the original password.
    private String password;

    private String mobileNumber;

    public User() {
    }

    public User(Integer id, String firstName, String lastName,
                String email, String password, String mobileNumber) {
>>>>>>> 2d09753 (Complete user registration CRUD with MongoDB Atlas)
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
<<<<<<< HEAD
        this.mobileNumber = mobileNumber;
        this.department = department;
        this.designation = designation;
        this.salary = salary;
        this.joiningDate = joiningDate;
=======
        this.password = password;
        this.mobileNumber = mobileNumber;
>>>>>>> 2d09753 (Complete user registration CRUD with MongoDB Atlas)
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

<<<<<<< HEAD
    public String getMobileNumber() { return mobileNumber; }
    public void setMobileNumber(String mobileNumber) { this.mobileNumber = mobileNumber; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }

    public BigDecimal getSalary() { return salary; }
    public void setSalary(BigDecimal salary) { this.salary = salary; }

    public LocalDate getJoiningDate() { return joiningDate; }
    public void setJoiningDate(LocalDate joiningDate) { this.joiningDate = joiningDate; }
}
```

## Phase 6 – DTO layer
### `dto/CreateEmployeeRequest.java`
```java
package com.training.employeemanagement.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public class CreateEmployeeRequest {
=======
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
>>>>>>> 2d09753 (Complete user registration CRUD with MongoDB Atlas)

    @NotBlank(message = "First name is required")
    @Size(max = 50, message = "First name cannot exceed 50 characters")
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(max = 50, message = "Last name cannot exceed 50 characters")
    private String lastName;

    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid email address")
    private String email;

<<<<<<< HEAD
=======
    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 72, message = "Password must be between 8 and 72 characters")
    private String password;

>>>>>>> 2d09753 (Complete user registration CRUD with MongoDB Atlas)
    @NotBlank(message = "Mobile number is required")
    @Pattern(regexp = "^[0-9]{10}$", message = "Mobile number must contain exactly 10 digits")
    private String mobileNumber;

<<<<<<< HEAD
    @NotBlank(message = "Department is required")
    @Size(max = 50, message = "Department cannot exceed 50 characters")
    private String department;

    @NotBlank(message = "Designation is required")
    @Size(max = 50, message = "Designation cannot exceed 50 characters")
    private String designation;

    @NotNull(message = "Salary is required")
    @DecimalMin(value = "0.01", message = "Salary must be greater than 0")
    private BigDecimal salary;

    @NotNull(message = "Joining date is required")
    @PastOrPresent(message = "Joining date cannot be in the future")
    private LocalDate joiningDate;

=======
>>>>>>> 2d09753 (Complete user registration CRUD with MongoDB Atlas)
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

<<<<<<< HEAD
    public String getMobileNumber() { return mobileNumber; }
    public void setMobileNumber(String mobileNumber) { this.mobileNumber = mobileNumber; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }

    public BigDecimal getSalary() { return salary; }
    public void setSalary(BigDecimal salary) { this.salary = salary; }

    public LocalDate getJoiningDate() { return joiningDate; }
    public void setJoiningDate(LocalDate joiningDate) { this.joiningDate = joiningDate; }
}
```

### `dto/UpdateEmployeeRequest.java`
```java
package com.training.employeemanagement.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public class UpdateEmployeeRequest {

    @NotBlank(message = "First name is required")
    @Size(max = 50, message = "First name cannot exceed 50 characters")
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(max = 50, message = "Last name cannot exceed 50 characters")
=======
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
>>>>>>> 2d09753 (Complete user registration CRUD with MongoDB Atlas)
    private String lastName;

    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid email address")
    private String email;

    @NotBlank(message = "Mobile number is required")
    @Pattern(regexp = "^[0-9]{10}$", message = "Mobile number must contain exactly 10 digits")
    private String mobileNumber;

<<<<<<< HEAD
    @NotBlank(message = "Department is required")
    @Size(max = 50, message = "Department cannot exceed 50 characters")
    private String department;

    @NotBlank(message = "Designation is required")
    @Size(max = 50, message = "Designation cannot exceed 50 characters")
    private String designation;

    @NotNull(message = "Salary is required")
    @DecimalMin(value = "0.01", message = "Salary must be greater than 0")
    private BigDecimal salary;

    @NotNull(message = "Joining date is required")
    @PastOrPresent(message = "Joining date cannot be in the future")
    private LocalDate joiningDate;

=======
>>>>>>> 2d09753 (Complete user registration CRUD with MongoDB Atlas)
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getMobileNumber() { return mobileNumber; }
    public void setMobileNumber(String mobileNumber) { this.mobileNumber = mobileNumber; }
<<<<<<< HEAD

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }

    public BigDecimal getSalary() { return salary; }
    public void setSalary(BigDecimal salary) { this.salary = salary; }

    public LocalDate getJoiningDate() { return joiningDate; }
    public void setJoiningDate(LocalDate joiningDate) { this.joiningDate = joiningDate; }
}
```

### `dto/EmployeeResponse.java`
```java
package com.training.employeemanagement.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record EmployeeResponse(
=======
}
```
### 3. UserResponse
`src/main/java/com/training/userregistration/dto/UserResponse.java` – a Java record with no password component.

```java
package com.training.userregistration.dto;

public record UserResponse(
>>>>>>> 2d09753 (Complete user registration CRUD with MongoDB Atlas)
        Integer id,
        String firstName,
        String lastName,
        String email,
<<<<<<< HEAD
        String mobileNumber,
        String department,
        String designation,
        BigDecimal salary,
        LocalDate joiningDate
) {
}
```

## Phase 7 – Configuration layer
### `config/OpenApiConfig.java`
```java
package com.training.employeemanagement.config;
=======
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
>>>>>>> 2d09753 (Complete user registration CRUD with MongoDB Atlas)

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(info = @Info(
<<<<<<< HEAD
        title = "Employee Management API",
        version = "1.0",
        description = "Beginner Spring Boot employee management CRUD API"
=======
        title = "User Registration API",
        version = "1.0",
        description = "Beginner Spring Boot user registration and CRUD API"
>>>>>>> 2d09753 (Complete user registration CRUD with MongoDB Atlas)
))
public class OpenApiConfig {
}
```
<<<<<<< HEAD

## Phase 8 – Common response layer
### `common/ApiResponse.java`
```java
package com.training.employeemanagement.common;
=======
## Phase 8 – Common response layer
Create the `common` package directly under `com.training.userregistration`.

### 1. ApiResponse
`src/main/java/com/training/userregistration/common/ApiResponse.java` – generic wrapper for successful responses.

```java
package com.training.userregistration.common;
>>>>>>> 2d09753 (Complete user registration CRUD with MongoDB Atlas)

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
<<<<<<< HEAD

### `common/ErrorResponse.java`
```java
package com.training.employeemanagement.common;
=======
### 2. ErrorResponse
`src/main/java/com/training/userregistration/common/ErrorResponse.java` – time, status, error category, message and optional field errors.

```java
package com.training.userregistration.common;
>>>>>>> 2d09753 (Complete user registration CRUD with MongoDB Atlas)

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
<<<<<<< HEAD

## Phase 9 – Common exception layer
### `common/exception/ResourceNotFoundException.java`
```java
package com.training.employeemanagement.common.exception;
=======
## Phase 9 – Common exception layer
All three files belong to package `com.training.userregistration.common.exception`.

### 1. ResourceNotFoundException (→ HTTP 404)
`src/main/java/com/training/userregistration/common/exception/ResourceNotFoundException.java`

```java
package com.training.userregistration.common.exception;
>>>>>>> 2d09753 (Complete user registration CRUD with MongoDB Atlas)

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
```
<<<<<<< HEAD

### `common/exception/DuplicateEmailException.java`
```java
package com.training.employeemanagement.common.exception;
=======
### 2. DuplicateEmailException (→ HTTP 409)
`src/main/java/com/training/userregistration/common/exception/DuplicateEmailException.java`

```java
package com.training.userregistration.common.exception;
>>>>>>> 2d09753 (Complete user registration CRUD with MongoDB Atlas)

public class DuplicateEmailException extends RuntimeException {
    public DuplicateEmailException(String message) {
        super(message);
    }
}
```
<<<<<<< HEAD

### `common/exception/GlobalExceptionHandler.java`
```java
package com.training.employeemanagement.common.exception;

import com.training.employeemanagement.common.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
=======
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
>>>>>>> 2d09753 (Complete user registration CRUD with MongoDB Atlas)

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

<<<<<<< HEAD
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadableBody(HttpMessageNotReadableException ex) {
        return buildError(
                HttpStatus.BAD_REQUEST,
                "Malformed request",
                "Request body is missing or has an invalid format (check dates as yyyy-MM-dd and numbers)",
                null
        );
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return buildError(
                HttpStatus.BAD_REQUEST,
                "Invalid parameter",
                "Parameter '" + ex.getName() + "' has an invalid value",
                null
        );
    }

=======
>>>>>>> 2d09753 (Complete user registration CRUD with MongoDB Atlas)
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
<<<<<<< HEAD

## Phase 10 – Business logic layer
### `service/EmployeeService.java`
```java
package com.training.employeemanagement.service;

import com.training.employeemanagement.common.exception.DuplicateEmailException;
import com.training.employeemanagement.common.exception.ResourceNotFoundException;
import com.training.employeemanagement.dto.CreateEmployeeRequest;
import com.training.employeemanagement.dto.EmployeeResponse;
import com.training.employeemanagement.dto.UpdateEmployeeRequest;
import com.training.employeemanagement.model.Employee;
=======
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
>>>>>>> 2d09753 (Complete user registration CRUD with MongoDB Atlas)
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
<<<<<<< HEAD
public class EmployeeService {

    // Temporary in-memory storage. Data is lost when the application stops.
    private final List<Employee> employees = new ArrayList<>();

    private int nextId = 1;

    public EmployeeResponse createEmployee(CreateEmployeeRequest request) {
        String email = normalizeEmail(request.getEmail());

        if (emailExists(email, null)) {
            throw new DuplicateEmailException("An employee with this email already exists");
        }

        Employee employee = new Employee(
=======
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
>>>>>>> 2d09753 (Complete user registration CRUD with MongoDB Atlas)
                nextId++,
                request.getFirstName().trim(),
                request.getLastName().trim(),
                email,
<<<<<<< HEAD
                request.getMobileNumber(),
                request.getDepartment().trim(),
                request.getDesignation().trim(),
                request.getSalary(),
                request.getJoiningDate()
        );

        employees.add(employee);
        return toResponse(employee);
    }

    public List<EmployeeResponse> getAllEmployees() {
        return employees.stream()
=======
                passwordEncoder.encode(request.getPassword()),
                request.getMobileNumber()
        );

        users.add(user);
        return toResponse(user);
    }

    public List<UserResponse> getAllUsers() {
        return users.stream()
>>>>>>> 2d09753 (Complete user registration CRUD with MongoDB Atlas)
                .map(this::toResponse)
                .toList();
    }

<<<<<<< HEAD
    public List<EmployeeResponse> getEmployeesByDepartment(String department) {
        return employees.stream()
                .filter(employee -> employee.getDepartment().equalsIgnoreCase(department.trim()))
                .map(this::toResponse)
                .toList();
    }

    public EmployeeResponse getEmployeeById(Integer id) {
        return toResponse(findEmployee(id));
    }

    public EmployeeResponse updateEmployee(Integer id, UpdateEmployeeRequest request) {
        Employee employee = findEmployee(id);
        String email = normalizeEmail(request.getEmail());

        if (emailExists(email, id)) {
            throw new DuplicateEmailException("That email is already used by another employee");
        }

        employee.setFirstName(request.getFirstName().trim());
        employee.setLastName(request.getLastName().trim());
        employee.setEmail(email);
        employee.setMobileNumber(request.getMobileNumber());
        employee.setDepartment(request.getDepartment().trim());
        employee.setDesignation(request.getDesignation().trim());
        employee.setSalary(request.getSalary());
        employee.setJoiningDate(request.getJoiningDate());

        return toResponse(employee);
    }

    public void deleteEmployee(Integer id) {
        Employee employee = findEmployee(id);
        employees.remove(employee);
    }

    private Employee findEmployee(Integer id) {
        return employees.stream()
                .filter(employee -> employee.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
    }

    // excludeId is null while creating; on update it skips the employee being edited.
    private boolean emailExists(String email, Integer excludeId) {
        return employees.stream()
                .anyMatch(employee -> employee.getEmail().equalsIgnoreCase(email)
                        && (excludeId == null || !employee.getId().equals(excludeId)));
=======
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
>>>>>>> 2d09753 (Complete user registration CRUD with MongoDB Atlas)
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

<<<<<<< HEAD
    private EmployeeResponse toResponse(Employee employee) {
        return new EmployeeResponse(
                employee.getId(),
                employee.getFirstName(),
                employee.getLastName(),
                employee.getEmail(),
                employee.getMobileNumber(),
                employee.getDepartment(),
                employee.getDesignation(),
                employee.getSalary(),
                employee.getJoiningDate()
=======
    private UserResponse toResponse(User user) {
        // Password is intentionally excluded from all API responses.
        return new UserResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getMobileNumber()
>>>>>>> 2d09753 (Complete user registration CRUD with MongoDB Atlas)
        );
    }
}
```
<<<<<<< HEAD

## Phase 11 – REST controller layer
### `controller/EmployeeController.java`
```java
package com.training.employeemanagement.controller;

import com.training.employeemanagement.common.ApiResponse;
import com.training.employeemanagement.dto.CreateEmployeeRequest;
import com.training.employeemanagement.dto.EmployeeResponse;
import com.training.employeemanagement.dto.UpdateEmployeeRequest;
import com.training.employeemanagement.service.EmployeeService;
=======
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
>>>>>>> 2d09753 (Complete user registration CRUD with MongoDB Atlas)
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
<<<<<<< HEAD
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @Operation(summary = "Create a new employee")
    @PostMapping
    public ResponseEntity<ApiResponse<EmployeeResponse>> createEmployee(
            @Valid @RequestBody CreateEmployeeRequest request) {
        EmployeeResponse employee = employeeService.createEmployee(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Employee created successfully", employee));
    }

    @Operation(summary = "Get all employees (optionally filter by department)")
    @GetMapping
    public ResponseEntity<ApiResponse<List<EmployeeResponse>>> getAllEmployees(
            @RequestParam(required = false) String department) {
        List<EmployeeResponse> employees = (department == null || department.isBlank())
                ? employeeService.getAllEmployees()
                : employeeService.getEmployeesByDepartment(department);
        return ResponseEntity.ok(
                ApiResponse.success("Employees retrieved successfully", employees));
    }

    @Operation(summary = "Get an employee by ID")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<EmployeeResponse>> getEmployeeById(@PathVariable Integer id) {
        return ResponseEntity.ok(
                ApiResponse.success("Employee retrieved successfully", employeeService.getEmployeeById(id)));
    }

    @Operation(summary = "Update employee details")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<EmployeeResponse>> updateEmployee(
            @PathVariable Integer id,
            @Valid @RequestBody UpdateEmployeeRequest request) {
        return ResponseEntity.ok(
                ApiResponse.success("Employee updated successfully", employeeService.updateEmployee(id, request)));
    }

    @Operation(summary = "Delete an employee")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteEmployee(@PathVariable Integer id) {
        employeeService.deleteEmployee(id);
        return ResponseEntity.ok(ApiResponse.success("Employee deleted successfully", null));
    }
}
```

## Phase 12 – Compile and run
=======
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
>>>>>>> 2d09753 (Complete user registration CRUD with MongoDB Atlas)
```bash
mvn clean install
mvn spring-boot:run
```
<<<<<<< HEAD
Open http://localhost:8080/swagger-ui/index.html

## Phase 13 – API verification
```bash
# Create
curl -i -X POST http://localhost:8080/api/employees -H "Content-Type: application/json" -d '{"firstName":"Priya","lastName":"Sharma","email":"priya.sharma@company.com","mobileNumber":"9876543210","department":"IT","designation":"Software Engineer","salary":55000,"joiningDate":"2024-06-15"}'
# List / filter / get
curl http://localhost:8080/api/employees
curl "http://localhost:8080/api/employees?department=IT"
curl http://localhost:8080/api/employees/1
# Update
curl -i -X PUT http://localhost:8080/api/employees/1 -H "Content-Type: application/json" -d '{"firstName":"Priya","lastName":"Sharma","email":"priya.sharma@company.com","mobileNumber":"9876543210","department":"IT","designation":"Senior Engineer","salary":70000,"joiningDate":"2024-06-15"}'
# Delete
curl -i -X DELETE http://localhost:8080/api/employees/1
```

## Phase 14 – Negative testing
| Test | Expected |
|---|---|
| Create with blank firstName | 400 with validationErrors |
| Mobile number `12345` | 400 |
| Salary `0` or negative | 400 |
| Joining date in the future | 400 |
| Joining date `15-06-2024` (wrong format) | 400 Malformed request |
| Same email twice | 409 |
| GET `/api/employees/99` | 404 |
| PUT with another employee's email | 409 |
| DELETE `/api/employees/99` | 404 |
=======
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
>>>>>>> 2d09753 (Complete user registration CRUD with MongoDB Atlas)
