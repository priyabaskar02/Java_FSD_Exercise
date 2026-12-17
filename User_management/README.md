# User Management / User Registration REST API

This project contains the Java source files and Maven configuration embedded in the uploaded Spring Boot + MongoDB guide. The guide's original Maven artifact and Java package names are retained (`user-registration`, `com.training.userregistration`) so the source remains consistent with the guide.

## Stack
- Java 21
- Spring Boot 3.5.7
- Maven
- Spring Web, Spring Data MongoDB, Validation
- BCrypt password hashing (`spring-security-crypto`)
- Springdoc OpenAPI / Swagger UI

## Features
- Register a user
- List all users
- Get a user by ID
- Update user details and status
- Delete a user
- Request validation, duplicate-email handling, and consistent API response/error objects
- Passwords are BCrypt-hashed; response DTO does not expose the password

## Open in VS Code
1. Extract the ZIP.
2. In VS Code choose **File → Open Folder** and select the extracted `user-management-project` folder (the folder containing `pom.xml`).
3. Use JDK 21 and Maven.
4. Configure MongoDB as below.

## MongoDB configuration
The default configuration uses local MongoDB:

```properties
spring.data.mongodb.uri=${MONGODB_URI:mongodb://localhost:27017/user_registration_db}
```

For MongoDB Atlas, copy the connection string from Atlas → Cluster → Connect → Drivers. In the VS Code PowerShell terminal, set it for the current terminal session:

```powershell
$env:MONGODB_URI = "mongodb+srv://DB_USERNAME:URL_ENCODED_PASSWORD@YOUR_CLUSTER.mongodb.net/user_registration_db?retryWrites=true&w=majority"
```

Replace the placeholders with your own Atlas values. URL-encode special characters in the database password. Do not share credentials or commit them to Git. In Atlas, ensure your current IP is allowed under Network Access and the database user has the required permissions.

## Build and run
Run these commands from the folder containing `pom.xml`:

```powershell
mvn clean install
mvn spring-boot:run
```

Keep the terminal running. Open Swagger UI:

http://localhost:8080/swagger-ui/index.html

If that path does not open, try:

http://localhost:8080/swagger-ui.html

## API endpoints
Base path: `/api/users`

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/users/register` | Register a user |
| GET | `/api/users` | List users |
| GET | `/api/users/{id}` | Get one user |
| PUT | `/api/users/{id}` | Update user details/status |
| DELETE | `/api/users/{id}` | Delete a user |

## Notes
- MongoDB creates the database and `users` collection when the first document is saved.
- This is a learning CRUD/user-registration project, not a complete login/authentication system.
- The source files are taken from the uploaded guide; the README and `.gitignore` are supporting files added for easier setup.
