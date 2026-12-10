# IT Help Desk Ticket System (Spring Boot REST API)

A layered **Spring Boot 4 / Java 21 REST API** for an IT Help Desk Ticket System, refactored from the original 5-file console OOP application into a persistent, secured, MySQL-backed web service.

---

## Architecture Overview

```
src/main/java/com/helpdesk/
├── HelpDeskApplication.java          # Spring Boot entry point
├── config/
│   └── DataSeeder.java               # Seeds default Employee (E101) & Admin (A101)
├── model/
│   ├── User.java                     # Abstract @Entity (JOINED inheritance)
│   ├── Employee.java                 # Extends User; raises and tracks tickets
│   ├── Admin.java                    # Extends User; triages and resolves tickets
│   ├── Ticket.java                   # Support ticket entity linked to Employee & Admin
│   ├── Role.java                     # EMPLOYEE, ADMIN
│   ├── TicketStatus.java             # OPEN -> IN_PROGRESS -> RESOLVED -> CLOSED
│   └── TicketPriority.java           # LOW, MEDIUM, HIGH, CRITICAL
├── repository/                       # Spring Data JPA repositories
├── dto/                              # Java record Request/Response DTOs with Bean Validation
├── mapper/                           # Entity-to-DTO mapper
├── exception/                        # Domain exceptions + @RestControllerAdvice handler
├── security/                         # Stateless JWT authentication + RBAC SecurityConfig
├── service/                          # Transactional business logic & ownership checks
└── controller/                       # REST controllers (/api/auth, /api/users, /api/tickets)
```

### OOP-to-JPA Migration Highlights
- **Inheritance & Polymorphism (`User` -> `Employee`, `Admin`)**: `User` remains an `abstract` class mapped with `@Inheritance(strategy = InheritanceType.JOINED)` and `@DiscriminatorColumn(name = "user_type")`. `Employee` and `Admin` map to `employees` and `admins` tables joined on `users.id` and implement `getAccessScope()`.
- **Entity Relationships (`Ticket`)**:
  - `@ManyToOne` `raisedBy` -> `Employee` (`employees` / `users`)
  - `@ManyToOne` `assignedTo` -> `Admin` (optional)
  - `@ManyToOne` `resolvedBy` -> `Admin` (set when resolved)
- **Stateless Security & RBAC**:
  - Passwords hashed with **BCrypt** (`BCryptPasswordEncoder`).
  - **JWT Bearer** authentication via `/api/auth/login`.
  - Public `/api/auth/register` always creates an `EMPLOYEE` account; creating `ADMIN` accounts requires `ROLE_ADMIN`.
  - Ownership checks enforce that employees can only view/edit/delete their own tickets (prevents IDOR).
- **Global Exception Handling**:
  - `@RestControllerAdvice` (`GlobalExceptionHandler`) returns structured `ApiErrorResponse` JSON for `400` validation/type errors, `401` auth failures, `403` access denied, `404` not found, `409` duplicate/state conflicts, and `500` unexpected errors.

---

## API Endpoints

### Public Endpoints
| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/health` | Service health check |
| `POST` | `/api/auth/login` | Authenticate with `userCode` + `password` and receive JWT |
| `POST` | `/api/auth/register` | Register a new `Employee` account |

### Authenticated User Endpoints
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `GET` | `/api/auth/me` | Any authenticated | Get current logged-in user profile |
| `GET` | `/api/users` | `ADMIN` | List all users (paginated) |
| `GET` | `/api/users/{id}` | `ADMIN` or self | Get user by ID |
| `GET` | `/api/users/code/{userCode}` | `ADMIN` or self | Get user by user code |
| `GET` | `/api/users/employees` | `ADMIN` | List employees (optional `?department=`) |
| `POST` | `/api/users/employees` | `ADMIN` | Create an employee |
| `GET` | `/api/users/admins` | `ADMIN` | List admins |
| `POST` | `/api/users/admins` | `ADMIN` | Create an admin |
| `PATCH` | `/api/users/{id}/status` | `ADMIN` | Activate or deactivate a user |

### Ticket Endpoints
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `POST` | `/api/tickets` | `EMPLOYEE` | Raise a new ticket |
| `GET` | `/api/tickets/my` | `EMPLOYEE` | List my tickets (optional `?status=`) |
| `PUT` | `/api/tickets/{id}` | `EMPLOYEE` (owner, `OPEN` only) | Update ticket title, description, or priority |
| `GET` | `/api/tickets` | `ADMIN` | Search/list all tickets (`?status=&priority=&raisedByCode=`) |
| `GET` | `/api/tickets/summary` | `ADMIN` | Ticket counts grouped by status |
| `GET` | `/api/tickets/{id}` | `ADMIN` or owning `EMPLOYEE` | Get ticket details |
| `PATCH` | `/api/tickets/{id}/assign` | `ADMIN` | Assign ticket to an admin |
| `PATCH` | `/api/tickets/{id}/resolve` | `ADMIN` | Resolve a ticket with optional resolution notes |
| `PATCH` | `/api/tickets/{id}/status` | `ADMIN` | Transition ticket status (`OPEN` -> `IN_PROGRESS` -> `RESOLVED` -> `CLOSED`) |
| `DELETE` | `/api/tickets/{id}` | `ADMIN` or owning `EMPLOYEE` (`OPEN` only) | Delete a ticket |

---

## Default Seeded Credentials (Local Dev)
On first startup (outside the `test` profile), `DataSeeder` seeds the original console accounts:

| Role | User Code | Name | Password |
|---|---|---|---|
| `EMPLOYEE` | `E101` | Shiva | `1234` |
| `ADMIN` | `A101` | Ramesh | `admin123` |

---

## Running Locally with MySQL

1. Start MySQL (or use the included Docker Compose file):
   ```bash
   docker compose up -d
   ```
2. Configure environment variables if needed (`DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`). Defaults point to `jdbc:mysql://localhost:3306/helpdesk_db`.
3. Run the application:
   ```bash
   ./mvnw spring-boot:run
   ```
   (On Windows PowerShell: `.\mvnw.cmd spring-boot:run`)

## Running Tests
Tests run against an in-memory H2 database configured in **MySQL compatibility mode** (`application-test.properties`):
```bash
./mvnw test
```
(On Windows PowerShell: `.\mvnw.cmd test`)

---

## Simple React Frontend (`frontend/`)

A lightweight React + Vite frontend lives under `frontend/`:

```
frontend/
├── index.html
├── package.json
├── vite.config.js               # Proxies /api requests to http://localhost:8080
└── src/
    ├── App.jsx                  # Auth session restore + role-based routing
    ├── App.css
    ├── main.jsx
    ├── api/client.js            # Fetch wrapper with JWT Bearer token handling
    └── components/
        ├── LoginPage.jsx        # Login & Employee registration
        ├── EmployeeDashboard.jsx# Raise ticket, filter & delete OPEN tickets
        └── AdminDashboard.jsx   # Ticket summary, status filter & resolve actions
```

### Running the Frontend
Start the Spring Boot backend on port `8080`, then run:
```bash
cd frontend
npm install
npm run dev
```
Open `http://localhost:5173`.
