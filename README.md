# Daily Activity & Calorie Tracker API

Enterprise-structured RESTful backend service for tracking daily meals, workouts, net calorie balance, and 7-day fitness goal progress. Built with **Spring Boot**, **Spring Data JPA**, **PostgreSQL**, **OpenAPI (Swagger UI)**, and **JUnit 5 + Mockito**.

---

## Key Engineering Highlights

- **Relational 1-N Data Model:** Three normalized PostgreSQL tables (`users`, `meal_logs`, `workout_logs`) with foreign keys, composite query indexes `(user_id, log_date)`, and `LAZY` loading.
- **Clean Layered Architecture:** Strict separation across `controller`, `service`, `mapper`, `dto`, `repository`, `entity`, and `exception` layers — zero business logic in controllers.
- **Domain Business Rules:**
  - Real-time daily net calorie (`totalIntake - totalBurned`) and step goal evaluation.
  - 7-day progress analytics using parameterized JPQL aggregate queries (`COALESCE(SUM(...), 0)`).
  - Future log date prevention (`InvalidLogDateException`) and case-insensitive unique email enforcement (`DuplicateEmailException`).
- **Global Error Handling (`@RestControllerAdvice`):** Consistent, structured JSON error responses for `400`, `404`, `409`, and `500` without leaking stack traces or internal SQL details.
- **Pagination & Filtering:** Spring Data `Pageable` support on meal and workout history endpoints.
- **Security-First Configuration:** Externalized credentials via environment variables and gitignored `application-local.properties`, `spring.jpa.open-in-view=false`, and Jakarta Bean Validation (`@Valid`) on all request DTOs.
- **Containerized Deployment (Docker):** Multi-stage Alpine `Dockerfile` running as a non-root user + `docker-compose.yml` orchestrating PostgreSQL (with healthcheck) and the Spring Boot API.

---

## Architecture Flow

```mermaid
flowchart LR
    Client["Client (Swagger / Postman)"] --> Controller["REST Controllers (@Valid)"]
    Controller --> Service["Service Layer (Business Rules & @Transactional)"]
    Service --> Mapper["Mapper Layer (Entity <-> Record DTO)"]
    Service --> Repo["Spring Data JPA Repositories (JPQL + Pageable)"]
    Repo --> DB[("PostgreSQL (users, meal_logs, workout_logs)")]
    Controller -. Exceptions .-> Advice["GlobalExceptionHandler (@RestControllerAdvice)"]
```

---

## Database Schema (1-N Relations)

- **`users`**: User profile and daily targets (`daily_calorie_goal`, `daily_step_goal`, unique `email`, `created_at`).
- **`meal_logs`**: `@ManyToOne` → `users` (`meal_type`, `food_name`, `calories`, `protein_grams`, `log_date`).
- **`workout_logs`**: `@ManyToOne` → `users` (`activity_type`, `duration_minutes`, `steps_count`, `calories_burned`, `log_date`).

![Database ER Diagram](docs/ER_Diagram.png)

---

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/users` | Create a new user profile and daily goals |
| `GET` | `/api/users/{id}` | Retrieve user profile by ID |
| `PATCH` | `/api/users/{id}/goals` | Update daily calorie and step goals |
| `POST` | `/api/users/{userId}/meals` | Log a meal entry (rejects future dates) |
| `GET` | `/api/users/{userId}/meals?date=YYYY-MM-DD&page=0&size=10` | Paginated meal logs (optional date filter) |
| `POST` | `/api/users/{userId}/workouts` | Log a workout entry (rejects future dates) |
| `GET` | `/api/users/{userId}/workouts?date=YYYY-MM-DD&page=0&size=10` | Paginated workout logs (optional date filter) |
| `DELETE` | `/api/workouts/{workoutId}` | Delete a workout log |
| `GET` | `/api/users/{userId}/daily-summary?date=YYYY-MM-DD` | Daily net calorie & step goal analysis |
| `GET` | `/api/users/{userId}/weekly-report?startDate=YYYY-MM-DD` | 7-day averages, totals & goal achievement rates |

### Swagger UI

Interactive OpenAPI documentation is available at `http://localhost:8080/swagger-ui.html`.

![Swagger UI](docs/Swagger.png)

---

## Sample Requests & Responses

### 1. Create User (`POST /api/users`)
```json
{
  "fullName": "Ahmet Yilmaz",
  "email": "ahmet@example.com",
  "dailyCalorieGoal": 2200,
  "dailyStepGoal": 10000
}
```

### 2. Daily Summary (`GET /api/users/1/daily-summary?date=2026-12-06`)
```json
{
  "userId": 1,
  "date": "2026-12-06",
  "dailyCalorieGoal": 2200,
  "dailyStepGoal": 10000,
  "totalIntake": 2450,
  "totalBurned": 400,
  "netCalories": 2050,
  "remainingCalorieGoal": 150,
  "totalSteps": 11200,
  "stepGoalCompleted": true,
  "statusMessage": "Hedefin 150 kcal altındasın"
}
```

### 3. Validation Error Response (`400 Bad Request`)
```json
{
  "timestamp": "2026-12-06T14:55:10.123",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed for one or more fields",
  "path": "/api/users",
  "validationErrors": {
    "email": "Email must be valid",
    "dailyCalorieGoal": "Daily calorie goal must be at least 500"
  }
}
```

---

## Tech Stack

- **Java 17** & **Spring Boot 4.2.0**
- **Spring Web MVC**, **Spring Data JPA (Hibernate)**, **Jakarta Bean Validation**
- **PostgreSQL**
- **Lombok**
- **springdoc-openapi (Swagger UI)**
- **JUnit 5**, **Mockito**, **AssertJ**
- **Docker** (Multi-stage Alpine build) & **Docker Compose**

---

## Getting Started

### Option A: Run with Docker (One Command — Recommended)

Requires only [Docker Desktop](https://www.docker.com/products/docker-desktop/) (no local Java or PostgreSQL setup needed):

```bash
docker compose up --build
```

- API & Swagger UI: `http://localhost:8080/swagger-ui.html`
- PostgreSQL container exposed on host port `5433` (to avoid conflicting with local PostgreSQL on `5432`).
- Optional: copy `.env.example` to `.env` to customize database credentials.
- Stop and clean up containers:
  ```bash
  docker compose down
  ```

### Option B: Run Locally with Maven & PostgreSQL

#### Prerequisites
- JDK 17+
- PostgreSQL 14+

#### 1. Create PostgreSQL Database
```sql
CREATE DATABASE activity_tracker;
```

### 2. Configure Local Credentials
Copy the example properties file and enter your local PostgreSQL password (this file is gitignored):
```bash
cp src/main/resources/application-local.properties.example src/main/resources/application-local.properties
```

### 3. Run the Application
```bash
./mvnw spring-boot:run
```
*(On Windows: `.\mvnw.cmd spring-boot:run`)*

### 4. Run Unit & Context Tests
```bash
./mvnw test
```
*(On Windows: `.\mvnw.cmd test`)*
