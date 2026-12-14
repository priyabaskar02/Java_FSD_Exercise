# JWT Cookie Authentication API

A Spring Boot REST API for account registration, login, refresh, logout, and role-based access control. Authentication uses short-lived JWT access tokens and refresh tokens stored in **HttpOnly cookies**. CSRF protection is enabled for state-changing requests.

## Technology

- Java 17+
- Spring Boot 3.4.5 and Spring Security
- Spring Data MongoDB
- JWT (JJWT 0.12.6)
- Springdoc OpenAPI / Swagger UI
- Maven

## What the application does

- Registers new accounts with the `USER` role.
- Hashes passwords with BCrypt; password hashes are never returned by API responses.
- Logs users in and sets access/refresh cookies.
- Refreshes the access cookie using the refresh cookie.
- Clears authentication cookies on logout.
- Exposes authenticated user profile/dashboard endpoints.
- Restricts admin endpoints to accounts with the `ADMIN` role.
- Creates the first administrator at startup when the database has no admin account.
- Uses a consistent success/error response structure.

## Project structure

```text
src/main/java/com/example/jwtauth/
├── JwtAuthenticationApplication.java
├── config/       # Initial admin and OpenAPI configuration
├── controller/   # REST endpoints
├── dto/          # Request and response contracts
├── exception/    # Centralized API error handling
├── mapper/       # Model-to-response mapping
├── model/        # MongoDB document and enums
├── repository/   # MongoDB access
├── security/     # JWT, cookies, CSRF and Spring Security
└── service/      # Authentication and user business logic
```

## Requirements

1. JDK 17 or newer.
2. Maven 3.8+ (or use the Maven wrapper if you add one in your environment).
3. A MongoDB database. MongoDB Atlas is supported; a local MongoDB instance also works.

## Configure the application

The application intentionally does not contain a real MongoDB password, administrator password, or reusable JWT signing key. Set these environment variables before starting it.

| Variable | Purpose |
|---|---|
| `MONGODB_URI` | MongoDB connection string, including database name |
| `JWT_SECRET` | Private Base64-encoded key of at least 256 bits |
| `ADMIN_NAME` | Name for the first administrator |
| `ADMIN_EMAIL` | Email for the first administrator |
| `ADMIN_PASSWORD` | Password for the first administrator |
| `JWT_ACCESS_EXPIRATION_MS` | Access-token lifetime; default 900000 ms |
| `JWT_REFRESH_EXPIRATION_MS` | Refresh-token lifetime; default 604800000 ms |
| `COOKIE_SECURE` | `false` for local HTTP; `true` behind HTTPS |
| `COOKIE_SAME_SITE` | Cookie SameSite policy; default `Lax` |
| `FRONTEND_ORIGIN` | Exact allowed frontend origin; default `http://localhost:5173` |

Copy `.env.example` as a reference. Spring Boot does not automatically load a `.env` file; export the variables in your terminal or configure them in your IDE run configuration.

### Windows PowerShell example

```powershell
$env:MONGODB_URI = "mongodb+srv://<db-user>:<db-password>@<cluster-host>/jwt_cookie_auth_db?retryWrites=true&w=majority"
$env:JWT_SECRET = "<your-private-base64-encoded-256-bit-secret>"
$env:ADMIN_NAME = "Project Administrator"
$env:ADMIN_EMAIL = "admin@example.com"
$env:ADMIN_PASSWORD = "<choose-a-strong-unique-password>"
$env:COOKIE_SECURE = "false"
$env:FRONTEND_ORIGIN = "http://localhost:5173"
```

Keep the real Atlas URI and passwords private. Do not commit them to GitHub or paste them into screenshots.

## Run

From the folder containing `pom.xml`:

```bash
mvn clean package
mvn spring-boot:run
```

The API starts at `http://localhost:8080`.

## Swagger UI

Open `http://localhost:8080/swagger-ui.html`.

For cookie-based testing, use the same browser session throughout:

1. Call `GET /api/auth/csrf` first.
2. Call `POST /api/auth/register` or `POST /api/auth/login`.
3. The server sets `ACCESS_TOKEN` and `REFRESH_TOKEN` cookies. JavaScript cannot read these HttpOnly cookies.
4. Call protected endpoints; the browser sends the cookies automatically.
5. For `POST`, `PUT`, `PATCH`, and `DELETE`, send the CSRF token in the `X-XSRF-TOKEN` header as described by the CSRF endpoint/Swagger UI.
6. Call `POST /api/auth/refresh` to refresh and `POST /api/auth/logout` to clear the cookies.

## API endpoints

| Method | Endpoint | Access |
|---|---|---|
| GET | `/api/auth/csrf` | Public; obtain CSRF token |
| POST | `/api/auth/register` | Public |
| POST | `/api/auth/login` | Public |
| POST | `/api/auth/refresh` | Refresh cookie + CSRF |
| POST | `/api/auth/logout` | CSRF |
| GET | `/api/users/profile` | Authenticated |
| GET | `/api/users/dashboard` | USER or ADMIN |
| GET | `/api/admin/dashboard` | ADMIN |
| GET | `/api/admin/users` | ADMIN |
| POST | `/api/admin/users` | ADMIN |
| PUT | `/api/admin/users/{id}/roles` | ADMIN |

## Example request bodies

Register:

```json
{
  "name": "Alex Morgan",
  "email": "alex@example.com",
  "password": "Use-A-Strong-Password"
}
```

Login:

```json
{
  "email": "alex@example.com",
  "password": "Use-A-Strong-Password"
}
```

Create a user as an administrator:

```json
{
  "name": "Taylor Lee",
  "email": "taylor@example.com",
  "password": "Use-A-Different-Strong-Password",
  "roles": ["USER"]
}
```

## MongoDB collections

The application stores user documents in the `users` collection in the configured database. The unique index on `email` is created automatically because `spring.data.mongodb.auto-index-creation=true` is enabled. No manual collection creation is required; MongoDB creates the collection when the first document is saved.

## Security and deployment notes

- Use HTTPS and set `COOKIE_SECURE=true` outside local development.
- Generate a private signing key and keep it in a secret manager/environment variable.
- Configure the exact production frontend origin; do not use wildcard CORS with credentialed requests.
- This sample uses stateless refresh JWTs. For production, persist hashed refresh-token identifiers, rotate them, detect reuse, and support server-side revocation.
- Add rate limiting, audit logging, monitoring, backups, and account recovery controls before production use.

## Source guide

The Java source files in this repository are organized from the uploaded project guide. The supporting setup notes and environment template are included to make the project easier to run and hand over safely.
