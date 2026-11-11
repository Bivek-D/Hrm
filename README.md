# HRM System
 
A REST API for managing employees, tasks and leave requests, built with Spring Boot and secured with JWT.
 
I built this to practise a layered Spring Boot backend end to end: authentication, DTO mapping, pagination, consistent error responses and API documentation.
 
![ER diagram](DB%20_Schema_ER/er.png)
 
## Features
 
- **JWT authentication.** Register and log in to receive a signed token; every other endpoint requires it. Sessions are stateless and passwords are hashed with BCrypt.
- **Employees, tasks and leaves.** Full CRUD for each, plus lookups by department, employee and status.
- **Status workflows.** Tasks move through `PENDING → IN_PROGRESS → COMPLETED`; leave requests are `PENDING`, then `APPROVED` or `REJECTED`.
- **Pagination and sorting** on every list endpoint.
- **Consistent errors.** A global exception handler returns the same JSON shape for every failure.
- **Swagger UI** for exploring and testing the API in the browser.
## Tech stack
 
| Layer | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4.1.0 |
| Security | Spring Security, JWT (JJWT 0.11.5) |
| Database | MySQL 8, Spring Data JPA, Hibernate |
| Docs | SpringDoc OpenAPI (Swagger UI) |
| Build | Maven |
 
## Architecture
 
The code follows a standard layered structure under `src/main/java/com/Bivek/hrm/`:
 
| Package | Responsibility |
|---|---|
| `controller` | REST endpoints for auth, employees, tasks and leaves |
| `service` | Business logic |
| `repository` | Spring Data JPA repositories |
| `entity` | `User`, `Employee`, `Task`, `Leave` |
| `dto` | Separate request and response objects, so entities are never exposed directly |
| `security` | JWT filter, token utility, security configuration |
| `exception` | Custom exceptions and the global handler |
 
The full schema is in [`DB _Schema_ER/schema.sql`](DB%20_Schema_ER/schema.sql).
 
## Run it locally
 
**You need:** Java 21, MySQL 8 and Maven (or use the included `./mvnw`).
 
1. Clone the repository.
```bash
   git clone https://github.com/Bivek-D/Hrm.git
   cd Hrm
```
 
2. Create the database. Hibernate creates the tables on first start.
```sql
   CREATE DATABASE HRM;
```
 
3. Set your own values in `src/main/resources/application.properties`.
```properties
   spring.datasource.username=your_mysql_username
   spring.datasource.password=your_mysql_password
   jwt.secret=a_random_secret_of_at_least_32_characters
```
 
4. Start the app.
```bash
   ./mvnw spring-boot:run
```
 
The API runs at `http://localhost:8080`, and Swagger UI is at `http://localhost:8080/swagger-ui/index.html`.
 
## Using the API
 
Register a user, then log in to get a token.
 
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email": "admin@hrm.com", "password": "password123", "role": "ADMIN"}'
 
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email": "admin@hrm.com", "password": "password123"}'
```
 
The login response contains the token, which is valid for 24 hours:
 
```json
{ "token": "eyJhbGciOiJIUzI1NiJ9...", "email": "admin@hrm.com", "role": "ADMIN" }
```
 
Send it on every other request:
 
```bash
curl "http://localhost:8080/api/employees?page=0&size=10&sort=name,asc" \
  -H "Authorization: Bearer <token>"
```
 
## Endpoints
 
**Auth (public)**
 
| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Register a user |
| POST | `/api/auth/login` | Log in and receive a JWT |
 
**Employees**
 
| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/employees` | List employees (paginated) |
| GET | `/api/employees/{id}` | Get one employee |
| POST | `/api/employees` | Create an employee |
| PUT | `/api/employees/{id}` | Update an employee |
| DELETE | `/api/employees/{id}` | Delete an employee |
| GET | `/api/employees/department/{department}` | List employees in a department |
 
**Tasks**
 
| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/tasks` | List tasks (paginated) |
| GET | `/api/tasks/{id}` | Get one task |
| POST | `/api/tasks` | Create a task |
| PUT | `/api/tasks/{id}` | Update a task |
| DELETE | `/api/tasks/{id}` | Delete a task |
| PATCH | `/api/tasks/{id}/status?status=` | Change a task's status |
| GET | `/api/tasks/employee/{employeeId}` | List an employee's tasks |
| GET | `/api/tasks/status/{status}` | List tasks by status |
 
**Leaves**
 
| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/leaves` | List leave requests (paginated) |
| GET | `/api/leaves/{id}` | Get one leave request |
| POST | `/api/leaves` | Create a leave request |
| PUT | `/api/leaves/{id}` | Update a leave request |
| DELETE | `/api/leaves/{id}` | Delete a leave request |
| PATCH | `/api/leaves/{id}/status?status=` | Approve or reject a leave request |
| GET | `/api/leaves/employee/{employeeId}` | List an employee's leave requests |
| GET | `/api/leaves/status/{status}` | List leave requests by status |
 
Allowed values: task priority is `LOW`, `MEDIUM` or `HIGH`; leave type is `SICK`, `CASUAL` or `ANNUAL`.
 
## Error format
 
Every error has the same shape:
 
```json
{ "timestamp": "2026-07-11T17:00:00", "status": 404, "error": "Employee not found with id: 5" }
```
 
| Status | Meaning |
|---|---|
| 401 | Missing, invalid or expired token |
| 404 | Resource not found |
| 409 | Duplicate resource |
| 500 | Unexpected server error |
 
## Limitations and next steps
 
This was a learning project, and these are the gaps I know about:
 
- **Roles are stored but not enforced.** Any authenticated user can call any endpoint, and a user picks their own role at registration. Next: restrict endpoints by role and stop accepting the role from the client.
- **No automated tests** beyond the application context check. Next: service-layer unit tests and Testcontainers integration tests.
- **No request validation yet**, so malformed input is not rejected with a 400.
- **No Docker setup or CI.**
My later project, [JFJ](https://github.com/Bivek-D/JFJ), covers most of these: Flyway migrations, Testcontainers tests, Docker and CI/CD.
