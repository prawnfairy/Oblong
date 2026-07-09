# Oblong (Expense Tracker) — Full-Stack Assessment Project

A personal finance application to track expenses. Users are able to register, log in, and manage income according to categories,
filtering, receipt image uploads, and view dashboard with charts.

## Tech Stack

**Backend**
- Java 17, Spring Boot 3.2
- Spring Security + JWT authentication
- Spring Data JPA
- PostgreSQL
- Maven

**Frontend**
- HTML/CSS/JavaScript
- Chart.js (via CDN) for dashboard visualizations

## Features

- User registration & login (JWT-based auth)
- Full CRUD on transactions and categories, including a category management UI
- Filter/search transactions by category, type, and date range
- Receipt image upload per transaction
- Dashboard with income/expense totals, balance, monthly trend chart,
  and expense-by-category breakdown
- Request logging via SLF4J
- Clean, responsive UI

## Project Structure

```
Oblong/
├── backend/     Spring Boot REST API
└── frontend/    Static HTML/CSS/JS client
```

## Getting Started

### 1. Database

Create a PostgreSQL database:

```sql
CREATE DATABASE oblong;
```

Update credentials in `backend/src/main/resources/application.properties` if needed
(defaults to `postgres` / `postgres` on `localhost:5432`).

### 2. Backend

```bash
cd backend
mvn spring-boot:run
```

The API starts on `http://localhost:8080`. Tables are auto-created via
`spring.jpa.hibernate.ddl-auto=update` on first run.

### 3. Frontend

The frontend is static — no build step required. Serve it with any static server,
for example the VS Code "Live Server" extension, or:

```bash
cd frontend
python3 -m http.server 5500
```

Then open `http://localhost:5500/index.html`.

If your frontend runs on a different port, update the allowed origins in `SecurityConfig.corsConfigurationSource()` on the backend.

## API Overview

| Method | Endpoint                  | Description                        |
|--------|----------------------------|-------------------------------------|
| POST   | `/api/auth/register`       | Create a new user                  |
| POST   | `/api/auth/login`          | Log in, returns JWT                |
| GET    | `/api/categories`          | List categories for current user   |
| POST   | `/api/categories`          | Create a category                  |
| PUT    | `/api/categories/{id}`     | Update a category                  |
| DELETE | `/api/categories/{id}`     | Delete a category                  |
| GET    | `/api/transactions`        | List/filter transactions           |
| POST   | `/api/transactions`        | Create a transaction               |
| PUT    | `/api/transactions/{id}`   | Update a transaction               |
| DELETE | `/api/transactions/{id}`   | Delete a transaction               |
| GET    | `/api/dashboard`           | Aggregated totals for dashboard    |
| POST   | `/api/files/receipts`      | Upload a receipt image             |

All endpoints except `/api/auth/**` require an `Authorization: Bearer <token>` header.

## Notes

This project was built as part of a technical assessment. Core logic, architecture,
and implementation decisions are original work.
sions are original work.
