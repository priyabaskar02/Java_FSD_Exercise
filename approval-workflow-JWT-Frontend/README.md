# Approval Workflow JWT — Frontend

A role-based React + Vite frontend dashboard for the **Approval Workflow JWT** system, built with React and Vite, integrated with the Spring Boot REST API using **HttpOnly JWT Cookies** and **CSRF protection**.

- **Backend Repository:** `approval-workflow-JWT` (running locally on `http://localhost:8080`)
- **Frontend Folder:** `Approval-workflow-jwt-Frontend` (running locally on `http://localhost:5173'
- 

## Approval-workflow-jwt-frontend-url 

FRONTEND URL:https://github.com/priyabaskar02/Java_FSD_Exercise

FRONTEND LIVE-URL:https://approval-workflow-jwt-frontend.vercel.app


## 1. Features
- Login and registration screens
- HttpOnly JWT cookie authentication with automatic token refresh
- CSRF protection (`XSRF-TOKEN` / `X-XSRF-TOKEN` header handling)
- Role-aware User and Admin dashboards
- Request creation, listing, and approval workflows
- Admin user management (list users, create users, update roles)
- Shared layout, modal, spinner, field, and toast UI components
- Responsive workspace layout

## 2. Application Architecture
- `src/api/` — Centralized API client and backend endpoint definitions (`client.js`, `endpoints.js`).
- `src/auth/AuthContext.jsx` — Persistent authentication state and login/logout/refresh actions.
- `src/auth/RequireAuth.jsx` — Route guard enforcing authenticated and role-based navigation.
- `src/components/` — Shared reusable UI components (`Layout.jsx`, `Field.jsx`, `Modal.jsx`, `Spinner.jsx`, `Toast.jsx`).
- `src/pages/` — Role-scoped views for Auth (`LoginPage.jsx`, `RegisterPage.jsx`), User (`DashboardPage.jsx`, `RequestsPage.jsx`), and Admin (`AdminUsersPage.jsx`) workflows.
- `src/utils/` — Helper utilities (e.g., `roles.js`).

## 3. Role Permissions

### ADMIN Permissions
- Sign in as an `ADMIN`
- Access the Admin dashboard and user management views
- List all users, create new users, and update user roles
- View and approve workflow requests

### USER Permissions
- Sign in as a standard `USER`
- View user profile and dashboard
- Create and view approval requests
- Restricted from admin user-management routes

## 4. Requirements
- Node.js 18+ (20+ recommended)
- Running Spring Boot backend (`approval-workflow-JWT`) on `http://localhost:8080`
- Vite dev proxy configured in `vite.config.js` to forward `/api` requests to the backend

## 5. Run Locally
1. Open the project folder in VS Code (`Approval-workflow-jwt-Frontend`).
2. Open a terminal in that folder.
3. Run `npm install`.
4. Ensure your `.env` file is configured (and `vite.config.js` proxies `/api` to `http://localhost:8080`).
5. Run `npm run dev`.
6. Open `http://localhost:5173` in your browser.

For production, run `npm run build` and deploy the generated `dist` folder to a static hosting provider.

## 6. Backend API Integration
All endpoints match the Spring Boot backend (`approval-workflow-JWT`):

| Method | Endpoint | Category | Purpose |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/auth/csrf` | CSRF | Fetch CSRF token cookie |
| `POST` | `/api/auth/register` | Auth | Register a new user account |
| `POST` | `/api/auth/login` | Auth | Authenticate user & set HttpOnly JWT cookies |
| `POST` | `/api/auth/refresh` | Auth | Refresh the JWT access token |
| `POST` | `/api/auth/logout` | Auth | Log out & clear auth cookies |
| `GET` | `/api/users/profile` | User | Get the logged-in user's profile |
| `GET` | `/api/users/dashboard` | User | Get user dashboard data |
| `GET` | `/api/requests` | Requests | List approval requests |
| `POST` | `/api/requests` | Requests | Create a new approval request |
| `PUT` | `/api/requests/{id}/approve` | Requests | Approve a request by ID |
| `GET` | `/api/admin/users` | Admin | List all registered users |
| `GET` | `/api/admin/dashboard` | Admin | Get admin dashboard stats |
| `POST` | `/api/admin/users` | Admin | Create a new user as admin |
| `PUT` | `/api/admin/users/{id}/roles` | Admin | Update a user's roles by ID |

**API Adapter Note:** If any field name in your backend DTO differs (for example, `title` vs `subject` on requests), check `src/api/endpoints.js` and `src/pages/RequestsPage.jsx`. The backend enforces authorization; frontend route guards are only for navigation.

## 7. Authentication Mechanism
- The Spring Boot backend uses **HttpOnly JWT cookies** along with **CSRF protection** (`XSRF-TOKEN` cookie / `X-XSRF-TOKEN` header).
- Vite proxies all `/api` requests from `http://localhost:5173` to `http://localhost:8080`, so cookies work first-party without CORS issues.
- The backend enforces authorization on all protected endpoints; frontend route guards (`RequireAuth.jsx`) control UI navigation.

## 8. Project Folder Structure
```text
Approval-workflow-jwt-Frontend/
├── .env
├── .gitignore
├── index.html
├── package.json
├── package-lock.json
├── vite.config.js
├── README.md
└── src/
    ├── App.jsx
    ├── main.jsx
    ├── styles.css
    ├── api/
    │   ├── client.js
    │   └── endpoints.js
    ├── auth/
    │   ├── AuthContext.jsx
    │   └── RequireAuth.jsx
    ├── components/
    │   ├── Field.jsx
    │   ├── Layout.jsx
    │   ├── Modal.jsx
    │   ├── Spinner.jsx
    │   └── Toast.jsx
    ├── pages/
    │   ├── AdminUsersPage.jsx
    │   ├── DashboardPage.jsx
    │   ├── LoginPage.jsx
    │   ├── RegisterPage.jsx
    │   └── RequestsPage.jsx
    └── utils/
        └── roles.js
```
