# Approval Workflow JWT — React Frontend

Built for your local Spring Boot backend (`approval-workflow-JWT` running on `http://localhost:8080`).

## Setup & Run

```bash
npm install
npm run dev
```

Open `http://localhost:5173`. Vite proxies all `/api` requests to `http://localhost:8080` so HttpOnly JWT cookies and the `XSRF-TOKEN` / `X-XSRF-TOKEN` CSRF cookies work first-party without CORS issues.

## Backend Endpoints Wired

- **CSRF:** `GET /api/auth/csrf`
- **Auth:** `POST /api/auth/register`, `POST /api/auth/login`, `POST /api/auth/refresh`, `POST /api/auth/logout`
- **User:** `GET /api/users/profile`, `GET /api/users/dashboard`
- **Requests:** `GET /api/requests`, `POST /api/requests`, `PUT /api/requests/{id}/approve`
- **Admin:** `GET /api/admin/users`, `GET /api/admin/dashboard`, `POST /api/admin/users`, `PUT /api/admin/users/{id}/roles`

If any field name in your DTO differs (e.g., `title` vs `subject` on requests), check `src/api/endpoints.js` and `src/pages/RequestsPage.jsx`.
