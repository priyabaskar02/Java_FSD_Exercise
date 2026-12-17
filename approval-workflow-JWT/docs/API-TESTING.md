# API testing notes

Use Swagger UI at `http://localhost:8080/swagger-ui.html`. Keep the browser session consistent so cookies remain available.

## Recommended order

1. `GET /api/auth/csrf` — initialize/read the CSRF token.
2. `POST /api/auth/register` — create a normal USER account.
3. `POST /api/auth/login` — authenticate and receive HttpOnly cookies.
4. `GET /api/users/profile` — verify authentication.
5. `GET /api/users/dashboard` — verify USER access.
6. `POST /api/auth/refresh` — verify refresh flow.
7. `POST /api/auth/logout` — clear the cookies.
8. Log in with the configured administrator to test `/api/admin/dashboard`, `/api/admin/users`, and role updates.

## Important cookie behavior

The access and refresh JWT values are intentionally not included in JSON responses and cannot be read by browser JavaScript because the cookies are HttpOnly. Do not expect to copy a JWT from the login response body. The browser sends cookies automatically when requests include credentials and the server's CORS/cookie settings match the frontend origin.

Unsafe HTTP methods require the CSRF header. Obtain the token from `/api/auth/csrf` and send it using the returned header name (normally `X-XSRF-TOKEN`). Swagger UI is configured to copy the XSRF cookie into that header.

## Expected authorization checks

- A USER can access `/api/users/profile` and `/api/users/dashboard`.
- A USER should receive `403 Forbidden` from `/api/admin/**`.
- An ADMIN can access the admin endpoints.
- Public registration always assigns `USER`; it does not accept an admin role from the client.
