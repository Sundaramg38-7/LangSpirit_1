# LangSpirit — Online Language Learning Platform

A Java 17 and Spring Boot web application for learning languages. It provides separate Admin, Instructor, and Learner experiences with lesson approval, quizzes, progress tracking, feedback, and a discussion board.

## Technology stack

- Java 17
- Spring Boot 3.2.5
- Spring MVC / REST APIs
- Spring Data JPA (Hibernate)
- Spring JDBC / JdbcTemplate
- H2 database (file-backed for local development)
- BCrypt password hashing
- HTML, CSS, and JavaScript frontend

> This repository is a Spring Boot application. It does not use a standalone Servlet 4 / Jetty deployment or a manually implemented JDBC DAO layer. A small servlet endpoint is included to demonstrate servlet registration and direct JDBC connectivity for academic evaluation.

## Features

### Authentication and roles
- Learner registration and login.
- Role checks for Admin, Instructor, and Learner API operations.
- BCrypt password hashing for new and changed passwords.
- Existing legacy plain-text passwords are upgraded to BCrypt after a successful login.
- Session tokens are generated from cryptographically secure random bytes. Only SHA-256 token hashes are stored in the database. Sessions expire after eight hours and are revoked on logout.

### Admin
- Manage users and roles.
- Review and approve/reject instructor lessons.
- Manage platform settings.
- View recent activity.

### Instructor
- Create lessons and quizzes.
- View own lessons.
- Track learner progress and provide feedback.

### Learner
- Browse approved lessons.
- Submit quiz answers and view progress.
- Read instructor feedback.
- Participate in the discussion board.

## Requirements

- JDK 17 or newer
- Maven 3.8+ (or use the included Maven Wrapper if added later)

## Run locally

1. Clone the repository:
   ```bash
   git clone https://github.com/Sundaramg38-7/LangSpirit_1.git
   cd LangSpirit_1
   ```

2. Start the application:
   ```bash
   mvn spring-boot:run
   ```

3. Open [http://localhost:8080](http://localhost:8080).

The application creates its local H2 database under `./data/` on first run. The directory is intentionally ignored by Git.

## Demo accounts

The first run seeds the following development accounts when the user table is empty:

| Role | Email | Password |
|---|---|---|
| Admin | admin@demo.com | admin123 |
| Instructor | instructor@demo.com | teach123 |
| Learner | learner@demo.com | learn123 |

These are public demo credentials. Change or remove them before deploying anywhere beyond a local classroom demonstration. The seeder does not overwrite an existing database.

## JDBC and Servlet demonstration

After starting the app, open:

`GET http://localhost:8080/technical/jdbc-check`

The servlet executes a read-only `SELECT 1` using Spring's `JdbcTemplate` and reports whether the configured database connection works.

## API overview

All API endpoints use the `/api` prefix. Authenticated endpoints accept the session token in the `X-Auth-Token` request header.

- `POST /api/auth/register`
- `POST /api/auth/login`
- `POST /api/auth/logout`
- `GET /api/settings/public`
- Admin routes: `/api/admin/**`
- Instructor routes: `/api/instructor/**`
- Learner routes: `/api/learner/**`
- Discussion routes: `/api/posts`

## Configuration

Default local database settings are in `src/main/resources/application.properties`. To use another database, configure the Spring datasource URL, username, password, and the matching JDBC driver in `pom.xml`.

Do not commit real database files, credentials, API keys, or production secrets. Keep local database files in the ignored `data/` directory.

## Build

Compile and package the project:

```bash
mvn clean verify
```

The generated build output is placed in `target/` and is not committed to Git.

## Project structure

```text
src/main/java/com/langlearn/
  controller/   REST controllers for authentication and user roles
  model/        JPA entities
  repository/   Spring Data JPA repositories
  service/      Authentication, password hashing, and activity services
  technical/    Servlet and JDBC demonstration
src/main/resources/
  static/       Frontend HTML, CSS, and JavaScript
  application.properties
```

## Security notes

This is an academic/demo application, not a production-ready identity system. This remains an academic baseline, not a complete production identity platform. It uses BCrypt password hashes and database-backed expiring/revocable sessions, storing only token hashes. Before public deployment, add a full Spring Security filter chain, HTTPS, rate limiting, account lockout, security monitoring, externalized secrets, and production database backups.
