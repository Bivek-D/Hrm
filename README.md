# HRM System — Employee Leave & Task Management

A production-ready REST API backend for managing employees, tasks, and leave requests. Built with Spring Boot, secured with JWT authentication, and documented with Swagger UI.

---

## Tech stack

| Layer | Technology |
|-------|------------|
| Language | Java 21 |
| Framework | Spring Boot 4.1.0 |
| Security | Spring Security + JWT (JJWT 0.11.5) |
| Database | MySQL 8.0+ |
| ORM | Spring Data JPA + Hibernate |
| Documentation | SpringDoc OpenAPI (Swagger UI) |
| Utilities | Lombok, Spring Validation |
| Build tool | Maven |

---

## Project structure

```
src/main/java/com/Bivek/hrm/
├── HrmApplication.java
├── config/
│   └── SwaggerConfig.java
├── controller/
│   ├── AuthController.java
│   ├── EmployeeController.java
│   ├── TaskController.java
│   └── LeaveController.java
├── service/
│   ├── AuthService.java
│   ├── EmployeeService.java
│   ├── TaskService.java
│   └── LeaveService.java
├── repository/
│   ├── UserRepository.java
│   ├── EmployeeRepository.java
│   ├── TaskRepository.java
│   └── LeaveRepository.java
├── entity/
│   ├── User.java
│   ├── Employee.java
│   ├── Task.java
│   └── Leave.java
├── dto/
│   ├── request/
│   │   ├── LoginRequest.java
│   │   ├── RegisterRequest.java
│   │   ├── EmployeeRequest.java
│   │   ├── TaskRequest.java
│   │   └── LeaveRequest.java
│   └── response/
│       ├── AuthResponse.java
│       ├── EmployeeResponse.java
│       ├── TaskResponse.java
│       └── LeaveResponse.java
├── security/
│   ├── JwtUtil.java
│   ├── JwtFilter.java
│   ├── SecurityConfig.java
│   └── UserDetailsServiceImpl.java
└── exception/
    ├── ResourceNotFoundException.java
    ├── DuplicateResourceException.java
    └── GlobalExceptionHandler.java
```

---

## Database schema

```
users
├── user_id       INT PK AUTO_INCREMENT
├── email         VARCHAR(150) UNIQUE NOT NULL
├── password      VARCHAR(255) NOT NULL
└── role          VARCHAR(20) NOT NULL

employees
├── employee_id   INT PK AUTO_INCREMENT
├── name          VARCHAR(100) NOT NULL
├── email         VARCHAR(150) UNIQUE NOT NULL
├── department    VARCHAR(100) NOT NULL
├── designation   VARCHAR(100) NOT NULL
├── phone         VARCHAR(15)
├── joining_date  DATE NOT NULL
└── user_id       INT FK → users (UNIQUE)

tasks
├── task_id       INT PK AUTO_INCREMENT
├── title         VARCHAR(255) NOT NULL
├── description   TEXT
├── status        ENUM(PENDING, IN_PROGRESS, COMPLETED)
├── priority      ENUM(LOW, MEDIUM, HIGH)
├── due_date      DATE
└── employee_id   INT FK → employees (CASCADE DELETE)

leaves
├── leave_id      INT PK AUTO_INCREMENT
├── leave_type    ENUM(SICK, CASUAL, ANNUAL)
├── start_date    DATE NOT NULL
├── end_date      DATE NOT NULL
├── reason        TEXT
├── status        ENUM(PENDING, APPROVED, REJECTED)
└── employee_id   INT FK → employees (CASCADE DELETE)
```

---

## Prerequisites

- Java 21+
- MySQL 8.0+
- Maven 3.8+
- Postman or any REST client (optional)

---

## Setup instructions

### 1. Clone the repository

```bash
git clone https://github.com/Bivek/hrm-system.git
cd hrm-system
```

### 2. Create the database

Log into MySQL and run:

```sql
CREATE DATABASE HRM;
```

Then run the schema:

```bash
mysql -u your_username -p HRM < schema.sql
```

### 3. Configure application properties

Edit `src/main/resources/application.properties`:

```properties
# Database
spring.datasource.url=jdbc:mysql://localhost:3306/HRM
spring.datasource.username=your_mysql_username
spring.datasource.password=your_mysql_password

# JPA
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

# Server
server.port=8080

# JWT
jwt.secret=your_secret_key_must_be_at_least_32_characters_long
jwt.expiration=86400000

# HikariCP connection pool
spring.datasource.hikari.maximum-pool-size=10
spring.datasource.hikari.minimum-idle=5

# Swagger
springdoc.api-docs.enabled=true
springdoc.swagger-ui.enabled=true
springdoc.swagger-ui.path=/swagger-ui/index.html
```

### 4. Build and run

```bash
mvn clean install
mvn spring-boot:run
```

App starts at:
```
http://localhost:8080
```

---

## API documentation

Swagger UI is available at:

```
http://localhost:8080/swagger-ui/index.html
```

All endpoints are documented with request/response schemas. Use the Authorize button to add your JWT token and test protected endpoints directly from the browser.

---

## Authentication

### Register

```bash
POST /api/auth/register
Content-Type: application/json

{
    "email": "admin@hrm.com",
    "password": "password123",
    "role": "ADMIN"
}
```

### Login

```bash
POST /api/auth/login
Content-Type: application/json

{
    "email": "admin@hrm.com",
    "password": "password123"
}
```

Response:

```json
{
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "email": "admin@hrm.com",
    "role": "ADMIN"
}
```

Use the token in all subsequent requests:

```
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

Tokens expire after 24 hours. Login again to get a new token.

---

## API list

### Auth endpoints (public)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /api/auth/register | Register a new user |
| POST | /api/auth/login | Login and receive JWT token |

### Employee endpoints (JWT required)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /api/employees | List all employees (paginated) |
| GET | /api/employees/{id} | Get employee by ID |
| POST | /api/employees | Create new employee |
| PUT | /api/employees/{id} | Update employee |
| DELETE | /api/employees/{id} | Delete employee |
| GET | /api/employees/{id}/tasks | Get all tasks for an employee |
| GET | /api/employees/{id}/leaves | Get all leaves for an employee |
| GET | /api/employees/department/{dept} | Get employees by department |

### Task endpoints (JWT required)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /api/tasks | List all tasks (paginated) |
| GET | /api/tasks/{id} | Get task by ID |
| POST | /api/tasks | Create new task |
| PUT | /api/tasks/{id} | Update task |
| DELETE | /api/tasks/{id} | Delete task |
| PATCH | /api/tasks/{id}/status?status= | Update task status |
| GET | /api/tasks/employee/{id} | Get tasks by employee |
| GET | /api/tasks/status/{status} | Get tasks by status |

### Leave endpoints (JWT required)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /api/leaves | List all leaves (paginated) |
| GET | /api/leaves/{id} | Get leave by ID |
| POST | /api/leaves | Create leave request |
| PUT | /api/leaves/{id} | Update leave request |
| DELETE | /api/leaves/{id} | Delete leave request |
| PATCH | /api/leaves/{id}/status?status= | Approve or reject leave |
| GET | /api/leaves/employee/{id} | Get leaves by employee |
| GET | /api/leaves/status/{status} | Get leaves by status |

---

## Pagination

All list endpoints support pagination via query parameters:

```
GET /api/employees?page=0&size=10&sort=name,asc
GET /api/tasks?page=0&size=5&sort=dueDate,desc
GET /api/leaves?page=1&size=10
```

Response includes metadata:

```json
{
    "content": [...],
    "totalElements": 47,
    "totalPages": 5,
    "number": 0,
    "size": 10,
    "first": true,
    "last": false
}
```

---

## Enum values

### Task status
```
PENDING | IN_PROGRESS | COMPLETED
```

### Task priority
```
LOW | MEDIUM | HIGH
```

### Leave type
```
SICK | CASUAL | ANNUAL
```

### Leave status
```
PENDING | APPROVED | REJECTED
```

---

## Error responses

All errors return a consistent JSON format:

```json
{
    "timestamp": "2026-07-11T17:00:00",
    "status": 404,
    "error": "Employee not found with id: 5"
}
```

| Status | Meaning |
|--------|---------|
| 400 | Bad request — invalid input |
| 401 | Unauthorized — missing or invalid token |
| 404 | Not found — resource doesn't exist |
| 409 | Conflict — duplicate resource |
| 500 | Internal server error |

---

## Sample requests

### Create employee

```bash
curl -X POST http://localhost:8080/api/employees \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Anita Sharma",
    "email": "anita@hrm.com",
    "department": "Engineering",
    "designation": "Senior Developer",
    "phone": "9876543210",
    "joiningDate": "2024-01-15"
  }'
```

### Create task

```bash
curl -X POST http://localhost:8080/api/tasks \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Build REST API",
    "description": "Implement all CRUD endpoints",
    "priority": "HIGH",
    "dueDate": "2026-07-20",
    "employeeId": 1
  }'
```

### Approve leave

```bash
curl -X PATCH "http://localhost:8080/api/leaves/1/status?status=APPROVED" \
  -H "Authorization: Bearer <token>"
```

---

## Security

- Passwords are hashed using BCrypt before storage
- JWT tokens are signed with HS256 algorithm
- Tokens expire after 24 hours
- All endpoints except `/api/auth/**` require a valid token
- Invalid or expired tokens return 401 Unauthorized

---

## Developer

**Bivek**
Backend Developer
