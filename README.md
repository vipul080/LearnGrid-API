# LearnGrid API - Spring Boot

**[Live API Docs (Swagger UI)](https://learngrid.129-225-64-168.sslip.io/swagger-ui/index.html)** · [OpenAPI spec](https://learngrid.129-225-64-168.sslip.io/v3/api-docs) · Demo login: `student@learngrid.dev` / `demo1234`

A backend Learning Management System built using Java and Spring Boot.

LearnGrid provides secure JWT authentication, role-based authorization, course management, student enrollment, API documentation, automated enrollment notifications, integration testing, and containerized deployment.

---

# Live Demo

The API is deployed on an Oracle Cloud VM, served over HTTPS behind Caddy, with interactive Swagger documentation:

**Swagger UI:** [learngrid.129-225-64-168.sslip.io/swagger-ui](https://learngrid.129-225-64-168.sslip.io/swagger-ui/index.html)

**OpenAPI spec:** [learngrid.129-225-64-168.sslip.io/v3/api-docs](https://learngrid.129-225-64-168.sslip.io/v3/api-docs)

Demo accounts:

| Role    | Email                   | Password   |
| ------- | ----------------------- | ---------- |
| TEACHER | `teacher@learngrid.dev` | `demo1234` |
| STUDENT | `student@learngrid.dev` | `demo1234` |

1. Call `POST /api/auth/login` with a demo account
2. Copy the returned token and click **Authorize**
3. Try the course and enrollment endpoints

You can also register your own `STUDENT` or `TEACHER` account. `ADMIN` accounts cannot be self-registered.

---

# Features

## Authentication & Authorization

- User registration and login
- JWT-based authentication
- Role-based access control:
  - ADMIN
  - TEACHER
  - STUDENT
- Password encryption using BCrypt
- Method-level authorization using Spring Security `@PreAuthorize`
- JWT authentication support in Swagger

## User Management

- View authenticated user profile
- View all users (Admin)
- Update user roles (Admin)
- Secure user responses using DTOs

## Course Management

- Create courses
- Update courses
- Delete courses
- View course details
- View all courses
- Pagination and sorting support
- Automatic teacher assignment using the authenticated user
- Teachers can only modify their own courses
- Teachers can view students enrolled in their own courses

## Enrollment System

- Students can enroll in courses
- Prevent duplicate enrollments
- Students can view their own enrollments
- Students can cancel enrollments
- Teachers can view students enrolled in their courses
- Admins can view all enrollments

## Email Notifications

- Asynchronous enrollment confirmation emails
- Enrollment email processing using Spring's `@Async`
- Gmail SMTP integration

## API Features

- Request/Response DTO pattern
- Input validation
- Global exception handling using `@RestControllerAdvice`
- Custom exceptions
- Appropriate HTTP status codes
- Swagger/OpenAPI documentation
- Pagination and sorting

## Docker

- Dockerized Spring Boot application
- PostgreSQL running in a Docker container
- Docker Compose for multi-container setup
- Persistent PostgreSQL volume
- Environment-based configuration for database credentials and JWT secret

## Testing

- 69 automated tests
- Service-layer unit tests with Mockito
- Repository integration tests with PostgreSQL
- Controller integration tests using MockMvc
- Authentication and JWT testing
- Role-based access control testing
- Course ownership/authorization testing
- JWT expiration testing
- JWT signature/tampering testing

---

# Tech Stack

## Backend

- Java 21
- Spring Boot 4.1
- Spring Security
- Spring Data JPA
- Hibernate
- Maven

## Database

- PostgreSQL 18

## Security

- JWT
- BCrypt Password Encoder

## Testing

- JUnit 5
- Mockito
- Spring Boot Test
- MockMvc

## Documentation

- Swagger / OpenAPI

## DevOps

- Docker
- Docker Compose

---

# Project Architecture

```text
                    HTTP Request
                         |
                         v
              +---------------------+
              |   JWT Security      |
              |       Filter        |
              +---------------------+
                         |
                         v
              +---------------------+
              |     Controller      |
              +---------------------+
                         |
                         v
              +---------------------+
              |       Service       |
              +---------------------+
                         |
                         v
              +---------------------+
              |     Repository      |
              +---------------------+
                         |
                         v
                    PostgreSQL
````

The application follows a layered architecture:

* **Security layer** validates JWT tokens and establishes the authenticated user
* **Controller layer** handles HTTP requests and API responses
* **Service layer** contains business logic
* **Repository layer** handles database operations
* **DTOs** handle API request and response objects
* **Exception layer** provides centralized error handling

---

# Database Entities

## User

Stores application users.

Fields:

* id
* name
* email
* password
* role

Roles:

* ADMIN
* TEACHER
* STUDENT

## Course

Stores available courses.

Fields:

* id
* title
* description
* createdAt
* instructor

## Enrollment

Connects students and courses.

Fields:

* id
* student
* course
* enrolledAt

---

# API Documentation

Live Swagger UI: [learngrid.129-225-64-168.sslip.io/swagger-ui](https://learngrid.129-225-64-168.sslip.io/swagger-ui/index.html)

When running locally, Swagger UI is available at:

```text
http://localhost:8081/swagger-ui/index.html
```

After logging in, JWT tokens can be supplied using the Swagger **Authorize** button.

---

# API Endpoints

## Authentication

| Method | Endpoint             | Access |
| ------ | -------------------- | ------ |
| POST   | `/api/auth/register` | Public |
| POST   | `/api/auth/login`    | Public |

## Users

| Method | Endpoint               | Access        |
| ------ | ---------------------- | ------------- |
| GET    | `/api/users/me`        | Authenticated |
| GET    | `/api/users`           | ADMIN         |
| GET    | `/api/users/admin`     | ADMIN         |
| PUT    | `/api/users/{id}/role` | ADMIN         |

## Courses

| Method | Endpoint                           | Access         |
| ------ | ---------------------------------- | -------------- |
| POST   | `/api/courses`                     | ADMIN, TEACHER |
| GET    | `/api/courses`                     | Authenticated  |
| GET    | `/api/courses/{id}`                | Authenticated  |
| GET    | `/api/courses/my`                  | TEACHER        |
| PUT    | `/api/courses/{id}`                | ADMIN, TEACHER |
| DELETE | `/api/courses/{id}`                | ADMIN, TEACHER |
| GET    | `/api/courses/{courseId}/students` | ADMIN, TEACHER |

## Enrollments

| Method | Endpoint                          | Access  |
| ------ | --------------------------------- | ------- |
| GET    | `/api/enrollments`                | ADMIN   |
| POST   | `/api/enrollments/{courseId}`     | STUDENT |
| GET    | `/api/enrollments/my`             | STUDENT |
| DELETE | `/api/enrollments/{enrollmentId}` | STUDENT |

---

# Authentication

Register a user:

```text
POST /api/auth/register
```

Login:

```text
POST /api/auth/login
```

The login endpoint returns a JWT.

Authenticated requests use:

```text
Authorization: Bearer <JWT>
```

The JWT contains the user's email and role.

Spring Security validates the token before allowing access to protected endpoints.

---

# Running the Project

## Option 1: Run Locally

### 1. Clone the repository

```bash
git clone https://github.com/vipul080/LearnGrid-API.git
cd LearnGrid-API
```

### 2. Configure PostgreSQL

Create a PostgreSQL database:

```text
lms
```

Configure the required environment variables:

```text
DB_URL=jdbc:postgresql://localhost:5432/lms
DB_PASSWORD=your_database_password
JWT_SECRET=your_jwt_secret
```

Do not commit your `.env` file or expose your JWT secret.

### 3. Build the project

Windows:

```powershell
.\mvnw.cmd clean package
```

Linux/macOS:

```bash
./mvnw clean package
```

### 4. Run the application

```powershell
.\mvnw.cmd spring-boot:run
```

The application runs on:

```text
http://localhost:8081
```

Swagger UI:

```text
http://localhost:8081/swagger-ui/index.html
```

---

# Running with Docker

Make sure Docker Desktop is installed and running.

### 1. Configure environment variables

Create a `.env` file in the project root:

```env
DB_PASSWORD=your_database_password
JWT_SECRET=your_jwt_secret
```

The `.env` file should not be committed to GitHub.

### 2. Build and start the application

```bash
docker compose up --build
```

This starts:

```text
Spring Boot application
        |
        v
PostgreSQL container
```

The application will be available at:

```text
http://localhost:8081
```

Swagger UI:

```text
http://localhost:8081/swagger-ui/index.html
```

### 3. Stop the application

```bash
docker compose down
```

PostgreSQL data is stored in a persistent Docker volume, so normal container shutdowns do not remove the database data.

---

# Deploying to Oracle Cloud

The `deploy/` folder contains a production Docker Compose stack and a deploy script for a Linux VM (running on an Oracle Cloud compute instance).

```bash
# Publish the API on port 8081 of the VM
deploy/deploy.sh ubuntu@<vm-ip> ~/.ssh/<key>

# Or put it behind an existing reverse proxy by joining its Docker network
deploy/deploy.sh ubuntu@<vm-ip> ~/.ssh/<key> <proxy-network>
```

The script:

* Builds the jar locally and uploads only the jar and compose files (small VMs cannot run a Maven build)
* Installs Docker on the server if it is missing
* Generates `.env` on the server with random database, JWT and admin secrets on the first run, and keeps it on later runs
* Keeps PostgreSQL private to the Docker network
* Applies memory limits sized for a 1 GB VM shared with other services
* Seeds demo accounts and sample courses

With a reverse proxy such as Caddy, the app is reachable from the proxy as `learngrid-app:8081`:

```text
learngrid.example.com {
	reverse_proxy learngrid-app:8081
}
```

Without a proxy, allow TCP 8081 in the instance's VCN security list.

---

# Running Tests

Run the complete test suite using Maven.

### Windows

```powershell
.\mvnw.cmd test
```

### Linux/macOS

```bash
./mvnw test
```

Current test result:

```text
69 tests
0 failures
0 errors
0 skipped
```

The test suite includes:

* 14 service-layer unit tests
* Repository integration tests
* Controller integration tests
* Authentication integration tests
* JWT security tests
* Role-based authorization tests
* Ownership/authorization tests

---

# Example Workflow

## Teacher

1. Register as a teacher
2. Login and receive a JWT token
3. Create a course
4. Manage their own courses
5. View students enrolled in their courses

## Student

1. Register as a student
2. Login and receive a JWT token
3. Browse available courses
4. Enroll in a course
5. Receive an enrollment confirmation email
6. View enrolled courses
7. Cancel an enrollment

## Admin

1. Login and receive a JWT token
2. View registered users
3. Manage user roles
4. Manage courses
5. View all enrollments

---

# Future Improvements

* Frontend application
* Custom domain
* Course categories
* File uploads for course materials
* Additional API features

---

# Author

Vipul Shukla