# Dockerize Library Management System Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Run the whole stack (Spring Boot app + MySQL) with `docker compose up --build`, with no local JDK/Maven/MySQL required.

**Architecture:** Multi-stage Dockerfile (Maven+JDK 21 build stage → slim JRE 21 runtime stage) inside `librarymanagement/`; `docker-compose.yml` at repo root orchestrating a MySQL 8.4 service (named volume, healthcheck) and the app service (waits for DB healthy). `application.properties` reads DB settings from env vars with local defaults, so local `./mvnw spring-boot:run` still works.

**Tech Stack:** Docker, Docker Compose, Maven (`maven:3.9-eclipse-temurin-21`), Eclipse Temurin JRE 21, MySQL 8.4.

## Global Constraints

- Java version is `21` (from `librarymanagement/pom.xml:30`). Do not change.
- Spring Boot parent version is `4.0.0`. Do not change.
- App package must be `librarymanagement-0.0.1-SNAPSHOT.jar` (from `artifactId` + `version`).
- DB name `library_mgmt_db`, credentials `root`/`root` must remain the defaults.
- `library_management_template/` must not be touched.
- No changes to controllers, services, models, repositories, or templates.
- `librarymanagement/src/main/resources/application.properties` must keep working for a local run (placeholders need localhost/root/root defaults).
- Login credentials after startup: `Admin` / `admin@123` (created by `config/DataIntializer.java`).
- Commits go to the `main` branch, matching existing style (`git log` shows short imperative-ish messages like "Dashboard implemented").

---

### Task 1: App image — Dockerfile + .dockerignore

**Files:**
- Create: `librarymanagement/Dockerfile`
- Create: `librarymanagement/.dockerignore`

**Interfaces:**
- Consumes: nothing.
- Produces: an image (buildable via `docker build`) that runs the app jar on port 8080; Task 2 references it as the compose `build.context`.

- [ ] **Step 1: Create `librarymanagement/Dockerfile`**

```dockerfile
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -B
COPY src ./src
RUN mvn -DskipTests package -B

FROM eclipse-temurin:21-jre AS runtime
WORKDIR /app
COPY --from=build /app/target/librarymanagement-0.0.1-SNAPSHOT.jar /app/librarymanagement.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/librarymanagement.jar"]
```

- [ ] **Step 2: Create `librarymanagement/.dockerignore`**

```
target/
.git/
.gitignore
.idea/
*.iml
.vscode/
.DS_Store
*.log
```

- [ ] **Step 3: Build the image and verify it runs**

Run (from repo root):
```bash
docker build -t librarymanagement:test ./librarymanagement
```
Expected: build succeeds; final line mentions the runtime stage. (First run downloads Maven deps and is slow.)

Run a smoke test:
```bash
docker run --rm -p 8080:8080 -e SPRING_DATASOURCE_URL="jdbc:mysql://localhost:3306/library_mgmt_db?createDatabaseIfNotExist=true&serverTimezone=UTC" librarymanagement:test
```
Expected: Spring Boot banner, "Started LibrarymanagementApplication" — the app failing to reach MySQL is acceptable here (no DB container yet); the JAR must boot and attempt a DB connection.

- [ ] **Step 4: Commit**

```bash
git add librarymanagement/Dockerfile librarymanagement/.dockerignore
git commit -m "Add multi-stage Dockerfile for the app"
```

---

### Task 2: Orchestration — docker-compose.yml + env-driven DB config

**Files:**
- Create: `docker-compose.yml` (repo root)
- Modify: `librarymanagement/src/main/resources/application.properties` (lines 4-6)

**Interfaces:**
- Consumes: the image from Task 1 as `build.context: ./librarymanagement`.
- Produces: a `db` service named `db` (hostname `db` on the compose network) and an `app` service on host port 8080; application.properties now accepts `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD` env vars.

- [ ] **Step 1: Create `docker-compose.yml`**

```yaml
services:
  db:
    image: mysql:8.4
    container_name: library_mgmt_db
    environment:
      MYSQL_DATABASE: library_mgmt_db
      MYSQL_ROOT_PASSWORD: root
    volumes:
      - mysql_data:/var/lib/mysql
    healthcheck:
      test: ["CMD-SHELL", "mysqladmin ping -h localhost -uroot -p$$MYSQL_ROOT_PASSWORD"]
      interval: 5s
      timeout: 5s
      retries: 10
      start_period: 30s

  app:
    build:
      context: ./librarymanagement
    container_name: library_management_app
    ports:
      - "8080:8080"
    environment:
      SPRING_DATASOURCE_URL: jdbc:mysql://db:3306/library_mgmt_db?createDatabaseIfNotExist=true&serverTimezone=UTC
      SPRING_DATASOURCE_USERNAME: root
      SPRING_DATASOURCE_PASSWORD: root
    depends_on:
      db:
        condition: service_healthy

volumes:
  mysql_data:
```

- [ ] **Step 2: Make DB config env-driven in `application.properties`**

Replace lines 4-6 (the three `spring.datasource.*` lines) with:

```properties
spring.datasource.url=${SPRING_DATASOURCE_URL:jdbc:mysql://localhost:3306/library_mgmt_db?createDatabaseIfNotExist=true&serverTimezone=UTC}
spring.datasource.username=${SPRING_DATASOURCE_USERNAME:root}
spring.datasource.password=${SPRING_DATASOURCE_PASSWORD:root}
```

- [ ] **Step 3: Validate the compose file**

Run: `docker compose config`
Expected: prints resolved compose config; the app service env shows the `db:3306` URL; no warnings.

- [ ] **Step 4: Bring up the full stack**

Run: `docker compose up --build -d`
Expected: both containers created; `library_mgmt_db` reaches "healthy" before the app starts.

- [ ] **Step 5: Verify end to end**

Run:
```bash
docker compose ps
curl -sI http://localhost:8080/login
```
Expected: both services `running`/`healthy`; `curl -I` returns `HTTP/1.1 200` with a `Set-Cookie` header (Spring Security redirects to the login page).

Then log in via the browser or:
```bash
docker compose logs app | grep -i "Started"
```
Expected: `Started LibrarymanagementApplication` in app logs, and the `Admin` user created (first boot only).

- [ ] **Step 6: Commit**

```bash
git add docker-compose.yml librarymanagement/src/main/resources/application.properties
git commit -m "Add docker-compose stack and env-driven datasource config"
```

---

### Task 3: Documentation — README "Run with Docker" section

**Files:**
- Modify: `README.md` (append after the existing Features section)

**Interfaces:**
- Consumes: the working stack from Task 2.
- Produces: user-facing instructions.

- [ ] **Step 1: Append the Docker section to `README.md`**

```markdown
## Run with Docker

Prerequisites: Docker and Docker Compose installed.

```bash
docker compose up --build
```

Then open http://localhost:8080/login and log in with `Admin` / `admin@123`.

To stop everything:

```bash
docker compose down
```

Add `-v` to `docker compose down -v` to also delete the MySQL data volume (all data lost).
```

- [ ] **Step 2: Verify the app still works after the README change**

Run: `curl -sI http://localhost:8080/login`
Expected: still `HTTP/1.1 200`.

- [ ] **Step 3: Tear down the stack**

Run: `docker compose down`
Expected: containers removed; named volume `member-management-system-springboot_mysql_data` retained.

- [ ] **Step 4: Commit**

```bash
git add README.md
git commit -m "Add Docker run instructions to README"
```

---

## Self-Review

- **Spec coverage:** Spec §1 (Dockerfile) → Task 1. §2 (dockerignore) → Task 1. §3 (compose) → Task 2. §4 (env placeholders) → Task 2. §5 (README) → Task 3. Verification section (compose config, compose up, curl, local run) → Tasks 2-3. ✓
- **Placeholder scan:** Every step has concrete content; no TBD/TODO. ✓
- **Type consistency:** Jar name `librarymanagement-0.0.1-SNAPSHOT.jar` matches `pom.xml` artifactId/version in all uses. Compose service name `db` matches `SPRING_DATASOURCE_URL` host in every place. ✓
