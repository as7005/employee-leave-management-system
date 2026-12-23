# Employee & Leave Management System

A backend REST API built with Java 17, Spring Boot, Spring Data JPA, Spring Security, Bean Validation, and MySQL.

## Features

- Employee create, read, update, and soft-deactivate operations.
- Employee leave requests with date validation.
- Prevents overlapping pending/approved leave requests.
- Leave balance tracking (20 demo days per employee).
- Manager/admin approval and rejection with reviewer comments.
- HTTP Basic authentication and role-based endpoint access.
- Centralized validation and exception responses.
- JPA repositories and transactional service methods.

## Requirements

- JDK 17+
- Maven 3.8+
- MySQL 8+

## Run locally

1. Start MySQL.
2. Create a database (optional; the JDBC URL also creates it):
   ```sql
   CREATE DATABASE employee_leave_db;
   ```
3. Set your MySQL password. The default in `application.properties` is `root`.
   - Windows PowerShell: `$env:DB_PASSWORD="your_mysql_password"`
   - macOS/Linux: `export DB_PASSWORD="your_mysql_password"`
4. From the project folder run:
   ```bash
   mvn spring-boot:run
   ```
5. Health check: `GET http://localhost:8080/api/health`

Hibernate creates/updates the tables. The app seeds demo employee profiles and leave balances on startup.

## Demo accounts

| Role | Username | Password |
|---|---|---|
| Admin | admin@demo.com | Admin123! |
| Manager | manager@demo.com | Manager123! |
| Employee | anjali@demo.com | Employee123! |
| Employee | rahul@demo.com | Employee123! |

These are demo credentials only. Replace in-memory users with persistent user accounts and externalized secrets before production.

## API endpoints

All endpoints except `/api/health` require HTTP Basic authentication.

| Method | Endpoint | Role | Purpose |
|---|---|---|---|
| GET | `/api/health` | Public | Health check |
| GET | `/api/employees` | ADMIN, MANAGER | List employees |
| GET | `/api/employees/{id}` | ADMIN, MANAGER | Get employee |
| POST | `/api/employees` | ADMIN | Create employee |
| PUT | `/api/employees/{id}` | ADMIN | Update employee |
| DELETE | `/api/employees/{id}` | ADMIN | Deactivate employee |
| POST | `/api/leaves` | EMPLOYEE | Submit leave request |
| GET | `/api/leaves/my` | EMPLOYEE | View own requests |
| GET | `/api/leaves/balance` | EMPLOYEE | View own leave balance |
| GET | `/api/leaves/pending` | MANAGER, ADMIN | View pending requests |
| PUT | `/api/leaves/{id}/approve` | MANAGER, ADMIN | Approve request |
| PUT | `/api/leaves/{id}/reject` | MANAGER, ADMIN | Reject request |

## Test with curl

### Submit a leave request as Anjali

```bash
curl -u anjali@demo.com:Employee123! \
  -H "Content-Type: application/json" \
  -d '{"startDate":"2027-01-12","endDate":"2027-01-14","reason":"Personal work"}' \
  http://localhost:8080/api/leaves
```

Use a future date when testing. The example date may need changing.

### View your leave requests

```bash
curl -u anjali@demo.com:Employee123! http://localhost:8080/api/leaves/my
```

### View your leave balance

```bash
curl -u anjali@demo.com:Employee123! http://localhost:8080/api/leaves/balance
```

### Manager views pending requests

```bash
curl -u manager@demo.com:Manager123! http://localhost:8080/api/leaves/pending
```

### Approve request 1

```bash
curl -u manager@demo.com:Manager123! \
  -X PUT -H "Content-Type: application/json" \
  -d '{"comment":"Approved"}' \
  http://localhost:8080/api/leaves/1/approve
```

### Reject request 2

```bash
curl -u manager@demo.com:Manager123! \
  -X PUT -H "Content-Type: application/json" \
  -d '{"comment":"Please resubmit with revised dates"}' \
  http://localhost:8080/api/leaves/2/reject
```

## Important design notes

- Leave duration is inclusive of both start and end dates and currently counts calendar days, including weekends.
- Authentication users are configured in memory for a simple interview/demo setup. Employee profiles and leave records are stored in MySQL.
- The demo seed data maps employee login emails to employee profiles. If you add a new employee through the admin API, also add a corresponding login to `SecurityConfig` before that employee can authenticate.
- For a production system, add persistent user/role tables, password reset, audit history, pagination, concurrency-safe balance reservation, business-day/holiday rules, and integration tests using Testcontainers.
- Do not list this project as completed on your resume until you have run it, tested the endpoints, and understand the implementation.
