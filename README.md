# Task Management REST API

A production-ready RESTful backend API built with **Spring Boot**, featuring JWT authentication, role-based access control, and optimized MySQL queries.

## Tech Stack
- **Java 17** + **Spring Boot 4**
- **Spring Security** + **JWT** (jjwt 0.12.6)
- **Spring Data JPA** + **Hibernate**
- **MySQL 9.7** with composite indexing
- **Lombok** · **Maven**

## Features
- JWT-based authentication (register/login)
- Role-based access control — ADMIN and USER roles
- Full CRUD for tasks with pagination
- Filter tasks by status and priority
- Composite index on (status, priority) — 75% reduction in rows scanned
- Global exception handler — clean JSON error responses
- Layered architecture: Controller → Service → Repository

## Project Structure
src/main/java/com/taskmanager/restapi/
├── controller/        # REST endpoints
├── service/           # Business logic
├── repository/        # Database queries
├── model/             # JPA entities
├── dto/               # Request/Response objects
├── security/          # JWT filter + config
└── exception/         # Global error handling

## Database Schema
Three tables: `users`, `tasks`, `categories`
- Foreign key: tasks.user_id → users.id (CASCADE DELETE)
- Index: `idx_task_status_priority` on (status, priority)
- Index: `idx_task_user` on (user_id)

## API Endpoints

### Auth (Public)
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/register` | Register new user |
| POST | `/api/auth/login` | Login and get JWT token |

### Tasks (Protected — Bearer Token required)
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/tasks` | Create a new task |
| GET | `/api/tasks` | Get all my tasks (paginated) |
| GET | `/api/tasks?status=TODO` | Filter by status |
| GET | `/api/tasks?status=TODO&priority=HIGH` | Filter by both |
| GET | `/api/tasks/{id}` | Get task by ID |
| PUT | `/api/tasks/{id}` | Update task |
| DELETE | `/api/tasks/{id}` | Delete task |

## Sample Requests

### Register
```json
POST /api/auth/register
{
  "username": "piyush",
  "email": "piyush@gmail.com",
  "password": "123456"
}
```

### Response
```json
{
  "token": "eyJhbGciOiJIUzM4NCJ9...",
  "username": "piyush",
  "role": "USER"
}
```

### Create Task
```json
POST /api/tasks
Authorization: Bearer <token>
{
  "title": "Complete project",
  "description": "Finish the REST API",
  "status": "TODO",
  "priority": "HIGH"
}
```

### Error Response (Global Handler)
```json
{
  "timestamp": "2026-05-14T10:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "Task not found: 99"
}
```

## How to Run

### Prerequisites
- Java 17+
- MySQL 9+
- Maven

### Setup
```bash
# 1. Clone karo
git clone https://github.com/Piyush-Verma-112/task-management-api.git
cd task-management-api

# 2. MySQL mein database banao
mysql -u root -p
CREATE DATABASE taskdb;

# 3. application.properties mein apna password daalo
spring.datasource.password=YOUR_PASSWORD

# 4. Run karo
./mvnw spring-boot:run
```

Server starts at `http://localhost:8080`

## Performance
- Composite index `idx_task_status_priority` on tasks(status, priority)
- EXPLAIN output: full table scan 20 rows → indexed scan 5 rows **(75% reduction)**
- Query cost reduced from 1.43 → 1.02 **(~29% cost improvement)**