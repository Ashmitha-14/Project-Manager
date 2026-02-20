# Full-Stack Task Manager Application

A robust, full-stack Task Management application featuring a Kanban-style board to track tasks seamlessly. The application leverages a **React (Vite)** frontend and a **Spring Boot 3 (Java 17)** backend with a **MySQL** database.

## 🚀 Live Repository Link

[GitHub - Project Manager](https://github.com/Ashmitha-14/Project-Manager)

## 🛠️ Technology Stack

### Frontend
* **Core:** React 19, JavaScript
* **Build Tool:** Vite (for fast local development and optimized production builds)
* **Styling:** Custom plain CSS with modern UI variables mapping cleanly to components.
* **HTTP Client:** Axios (for establishing REST API connections to the backend)

### Backend
* **Core:** Java 17, Spring Boot 3.1.5
* **Architecture:** Layered REST (Controller -> Service -> Repository -> Entity)
* **Persistence & ORM:** Spring Data JPA, Hibernate
* **Database:** MySQL (Production/Local Storage)
* **Validation:** Spring Boot Starter Validation
* **API Documentation:** Springdoc OpenAPI (Swagger UI)

### Testing
* **Frameworks/Tools:** JUnit 5, Mockito
* **In-Memory Database for Tests:** H2 Database
* **Test Coverage:** JaCoCo Plugin (Configured for >90% branch/line coverage)
* **API Testing Strategy:** WebMvcTest for Controllers, DataJpaTest for Repositories, Mockito Extension for Services.

---

## 🏗️ Architecture & Data Flow

The architecture follows a standard synchronous RESTful communication pattern:

1. **User Interface (React):** The user interacts with the Kanban UI (view tasks, create new, change status, etc.). React tracks local states and manages inputs.
2. **REST API Invocation (Axios):** On user action (e.g., creating a task), Axios triggers an HTTP `POST /api/tasks` call to the Backend endpoint.
3. **Controller Layer:** The Spring Boot API Controller receives the request, triggering payload validation (`@Valid`). If validation fails, `GlobalExceptionHandler` intercepts it and sends back a highly descriptive 400 Bad Request JSON.
4. **Service Layer:** If validation passes, the request is delegated to `TaskService`. Here, business logic rules are applied. For `PATCH` updates, the service verifies existing task constraints and alters states. It throws custom exceptions (e.g. `TaskNotFoundException`) if an invalid ID is requested.
5. **Repository Layer:** Abstracted by Spring Data JPA, simple queries (`save`, `findAll`, `deleteById`) and derived queries (`findByStatus`, `findByTitleContainingIgnoreCase`) dynamically generate SQL commands based on Hibernate Dialects mapping to executing rows.
6. **Database (MySQL):** The persistence layer manages task IDs mapped natively, statuses mapped as ENUMs (`TODO`, `IN_PROGRESS`, `DONE`), and timestamps dynamically attached tracking data consistency.

---

## 🌟 Key Features

* **Create Tasks:** Title is mandatory, description is optional. Freshly created tasks automatically default to `TODO` status.
* **Kanban Board Visibility:** Read tasks distinctly mapped visually across `To Do`, `In Progress`, and `Done` swimlanes.
* **Search Integration:** Real-time search processing queries hitting backend custom JPA derived methodologies (`ignoreCase` matching).
* **Dynamic Status Filter:** Fetch subset queries isolated heavily inside DB filtering dynamically mapping mapped endpoints.
* **Progress Arrow Action:** Effortless state machine handling pushing status arrays linearly mapping `TODO` -> `IN_PROGRESS` -> `DONE`.
* **Global Error Handling:** Friendly, human-readable error messages on bad requests spanning field constraints, missing database entities, or 500 triggers.
* **API Auto-Documentation:** Self-hosting `/swagger-ui.html` documenting models and payload properties directly exposing schemas.

---

## 🏃‍♂️ How to Run Locally

### Requirements
* **Java 17** installed (JDK 17)
* **Node.js** (v18 or higher)
* **MySQL Server** (Running on port 3306)

### 1. Database Configuration
Ensure your MySQL server is running. Log in and execute:
```sql
CREATE DATABASE task_manager_db;
```
*(By default, the backend aims to connect to `root` with password `Hfh7rbk0k6@`. You can adjust this directly inside `backend/src/main/resources/application.properties`)*

### 2. Start the Spring Boot Backend
Open a terminal, navigate inside the `backend` directory, and run:
```bash
cd backend
./mvnw spring-boot:run
```
*The backend server will boot up and listen on **http://localhost:8080**.*

### 3. Start the React Frontend
Open a separate terminal, navigate inside the `frontend` directory, and run:
```bash
cd frontend
npm install
npm run dev
```
*The frontend Vite server will be available on **http://localhost:5173**.*

---

## 🧪 Testing and Coverage

The project is integrated heavily mapping `JaCoCo` test coverage parsing. Running tests will spin up an isolated `H2` memory database executing mocked components verifying data layers safely!

To run tests and generate a code coverage report, run this in the `backend/` directory:
```bash
mvn clean test jacoco:report
```

* Tests evaluate Controllers leveraging `@WebMvcTest`.
* Tests evaluate Database queries locally using `@DataJpaTest`.
* Test Coverage output can then be found at `backend/target/site/jacoco/index.html`. 
