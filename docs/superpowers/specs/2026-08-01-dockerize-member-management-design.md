# Dockerize Library Management System — Design

Date: 2026-08-01
Status: Approved by user

## Goal

Scaffold Docker infrastructure so the entire stack (Spring Boot app + MySQL) can be built and run on any machine with a single command, with no local JDK/Maven/MySQL required.

## Non-goals

- No changes to application logic, controllers, services, or templates.
- No changes to the `library_management_template/` folder.
- No CI pipeline.

## Tech decisions

- **Build approach:** Multi-stage Dockerfile (Approach A). Stage 1 builds the jar with a Maven + JDK 21 image; stage 2 runs it on a slim `eclipse-temurin:21-jre` image.
- **MySQL version:** `mysql:8.4` (current LTS line).
- **Compose location:** `docker-compose.yml` at repo root; Dockerfile + `.dockerignore` inside `librarymanagement/`.
- **Config:** `application.properties` keeps working unchanged for local dev, but DB settings read from env vars with localhost/root/root defaults. Compose overrides them to point at the `db` service.

## Files

### 1. `librarymanagement/Dockerfile`

- Stage `build`: `maven:3.9-eclipse-temurin-21`
  - Copy `pom.xml`, run dependency resolution to leverage layer caching.
  - Copy `src`, run `mvn -DskipTests package` (the image's Maven is used; the `mvnw` wrapper is redundant there).
- Stage `runtime`: `eclipse-temurin:21-jre`
  - Copy the built jar from the build stage.
  - `EXPOSE 8080`, `ENTRYPOINT ["java", "-jar", "/app/librarymanagement.jar"]`.

### 2. `librarymanagement/.dockerignore`

Exclude `target/`, `.git`, `.idea/`, `*.iml`, `.vscode/`, etc. so the build context stays small and cache-stable.

### 3. `docker-compose.yml` (repo root)

Two services:

- `db`
  - Image: `mysql:8.4`
  - Env: `MYSQL_DATABASE=library_mgmt_db`, `MYSQL_ROOT_PASSWORD=root`
  - Named volume `mysql_data` at `/var/lib/mysql`
  - Healthcheck: `mysqladmin ping -h localhost -uroot -p$$MYSQL_ROOT_PASSWORD` with start/interval/retries
- `app`
  - Build: `./librarymanagement`
  - Ports: `8080:8080`
  - Env: `SPRING_DATASOURCE_URL=jdbc:mysql://db:3306/library_mgmt_db?createDatabaseIfNotExist=true&serverTimezone=UTC`, `SPRING_DATASOURCE_USERNAME=root`, `SPRING_DATASOURCE_PASSWORD=root`
  - `depends_on: db: condition: service_healthy`

### 4. `librarymanagement/src/main/resources/application.properties`

Replace hardcoded DB settings with env-var placeholders that keep local defaults:

```
spring.datasource.url=${SPRING_DATASOURCE_URL:jdbc:mysql://localhost:3306/library_mgmt_db?createDatabaseIfNotExist=true&serverTimezone=UTC}
spring.datasource.username=${SPRING_DATASOURCE_USERNAME:root}
spring.datasource.password=${SPRING_DATASOURCE_PASSWORD:root}
```

### 5. `README.md`

Add a "Run with Docker" section:

- Prereq: Docker + Docker Compose installed.
- `docker compose up --build` from repo root.
- Open http://localhost:8080/login, log in with `Admin` / `admin@123`.
- Tear down with `docker compose down` (add `-v` to also drop the MySQL volume).

## Behavior after change

- Local `./mvnw spring-boot:run` still works unchanged (defaults preserved).
- `docker compose up --build` starts MySQL (data persisted in a named volume) then the app once the DB is healthy; the app auto-creates its schema (`ddl-auto=update`) and the `Admin` user on first boot.

## Verification

- `docker compose config` validates the compose file.
- `docker compose up --build` brings both containers up healthy.
- `curl -I http://localhost:8080/login` returns 200.
- Local run (`./mvnw spring-boot:run`) still starts against local MySQL.
