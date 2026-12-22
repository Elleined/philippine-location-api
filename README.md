# Philippine Location API

A read-only REST API built with Java 25 and Spring Boot 4.2.0 that serves hierarchical Philippine geographic data (Regions, Provinces, Cities/Municipalities, and Barangays). Data is managed via Flyway migrations in MySQL and cached with Redis.

## Tech Stack

- **Runtime:** Java 25 (Virtual Threads enabled)
- **Framework:** Spring Boot 4.2.0 (Web MVC, Validation, Actuator, Data JDBC, Data Redis, Flyway)
- **Build Tool:** Gradle 9.9.4 (Groovy DSL, Wrapper included)
- **Database & Cache:** MySQL 8.4.6, Flyway Migrations, Redis 8.0.2
- **API Docs:** SpringDoc OpenAPI 3.3.0 (Swagger UI)
- **Static Analysis:** Error Prone 4.4.0, NullAway 0.14.4 (JSpecify mode)
- **Testing:** JUnit Platform, Spring Boot Test, Testcontainers (MySQL)

## Prerequisites

- **JDK 25** (ensure `JAVA_HOME` points to the JDK root directory, not `bin/`)
- **Docker & Docker Compose** (for MySQL/Redis in dev and full stack in prod)
- **Git** (Gradle Wrapper `gradlew` / `gradlew.bat` is included, so no global Gradle install is required)

## Project Structure

```text
philippine-location-api/
├── .github/
│   ├── dependabot.yml          # Weekly dependency updates (Gradle, Actions, Docker)
│   └── workflows/ci.yml        # Build, test, and Docker Hub push workflow
├── deployment/
│   ├── dev/
│   │   ├── .env.example        # Development environment template
│   │   └── docker-compose.yml  # Local MySQL & Redis services
│   └── prod/
│       ├── .env.example        # Production environment template
│       └── docker-compose.yml  # Hardened full-stack production compose
├── src/main/
│   ├── java/com/elleined/philippine_location_api/
│   │   ├── baranggay/
│   │   ├── city/
│   │   ├── config/             # CORSConfig
│   │   ├── exception/
│   │   ├── paging/
│   │   ├── province/
│   │   ├── region/
│   │   └── PhilippineLocationApiApplication.java
│   └── resources/
│       ├── db/migration/       # Flyway schema, seed data, functions, stored procedures
│       └── application.properties
├── build.gradle
├── Dockerfile
├── gradle.properties
├── settings.gradle
└── README.md
```

> Local `.env` files in `deployment/dev/` and `deployment/prod/` are **gitignored** and must be copied from their respective `.env.example` templates. Never commit real credentials or `.env` files.

## Configuration & Environment Variables

### Application Variables

| Variable | Dev Default | Prod Example | Description |
| :--- | :--- | :--- | :--- |
| `PORT` | `8090` | `8091` | HTTP server port |
| `LOG_LEVEL` | `DEBUG` | `INFO` | Logging level for app and JDBC packages |
| `ALLOWED_ORIGINS` | `http://localhost:3000,...` | `http://localhost:3000,...` | Comma-separated CORS origins (no spaces after commas) |
| `SPRING_OPENAPI_ENABLED` | `true` | `false` | Enables/disables Swagger UI and OpenAPI JSON |
| `MYSQL_HOST` | `localhost` | `prod-pla-mysql-server` | MySQL host |
| `MYSQL_PORT` | `3307` | `3306` | MySQL port |
| `MYSQL_DATABASE` | `philippine_location_api_db` | `philippine_location_api_db` | MySQL database name |
| `MYSQL_USER` | `root` | `root` | MySQL username |
| `MYSQL_PASSWORD` | `root` | *(required)* | MySQL password |
| `REDIS_HOST` | `localhost` | `prod-pla-redis-server` | Redis host |
| `REDIS_PORT` | `6380` | `6379` | Redis port |
| `REDIS_DATABASE` | `0` | `0` | Redis database index |
| `REDIS_PASSWORD` | *(empty)* | *(optional)* | Redis password |
| `REDIS_TTL` | `1800s` | `1800s` | Redis cache TTL (30 minutes) |

### Docker Compose Variables

| Variable | Example | Description |
| :--- | :--- | :--- |
| `CONTAINER_NAME` | `philippine-location-api` | Application container name |
| `IMAGE_TAG` | `latest` | Docker image tag to pull |
| `UID` / `GID` | `1000` / `1000` | Host user/group IDs for non-root container execution |
| `TZ` | `Asia/Manila` | Container timezone |
| `MYSQL_HOST_PORT` | `3307` | Host port mapped to MySQL |
| `MYSQL_IMAGE_TAG` | `8.4.6` | MySQL Docker image tag |
| `REDIS_HOST_PORT` | `6380` | Host port mapped to Redis |
| `REDIS_IMAGE_TAG` | `8.0.2-alpine` | Redis Docker image tag |
| `NETWORK_NAME` | `prod-pla-network` | Docker bridge network name |
| `VOLUME_NAME` | `prod-pla-volume` | Persistent MySQL volume name (prod) |

## Setup & Running in Development Mode

`application.properties` ships with zero-config `${VAR:default}` fallbacks pointing to port `8090`, local MySQL (`3307`), and local Redis (`6380`).

1. **Copy the development environment template:**
   - **macOS / Linux:**
     ```bash
     cp deployment/dev/.env.example deployment/dev/.env
     ```
   - **Windows (PowerShell):**
     ```powershell
     Copy-Item deployment/dev/.env.example deployment/dev/.env
     ```
   Update `MYSQL_PASSWORD` and other values in `deployment/dev/.env` as needed.

2. **Start MySQL and Redis:**
   ```bash
   cd deployment/dev
   docker compose up -d
   ```

3. **Run the application from your IDE:**
   Open the project in your IDE, load `deployment/dev/.env` into the Run Configuration for `PhilippineLocationApiApplication`, and run it.

4. **Verify health check:**
   Open `http://localhost:8090/api/v2/pla/actuator/health` and confirm it returns `{"status":"UP"}`.

## Setup & Running in Production Mode (Docker)

1. **Copy and configure the production environment file:**
   ```bash
   cp deployment/prod/.env.example deployment/prod/.env
   ```
   Review and set required values in `deployment/prod/.env`:
   - `PORT=8091`
   - `IMAGE_TAG=latest`
   - `SPRING_OPENAPI_ENABLED=false`
   - `ALLOWED_ORIGINS` (comma-separated, no spaces)
   - `MYSQL_USER`, `MYSQL_PASSWORD`, `MYSQL_DATABASE` (use strong credentials)
   - `UID` and `GID` (check with `id -u` and `id -g` on Linux hosts) — required for the non-root, `read_only: true` container

2. **Pull and start services:**
   ```bash
   cd deployment/prod
   docker compose pull
   docker compose up -d
   ```

3. **Verify deployment:**
   ```bash
   docker compose ps
   docker compose logs -f philippine-location-api
   ```
   Check `http://localhost:8091/api/v2/pla/actuator/health` and confirm it returns `{"status":"UP"}`.

4. **Day-2 operations:**
   - Stop stack: `docker compose down`
   - Update to latest image: `docker compose pull && docker compose up -d`

## Access API Endpoints Easily

- **Swagger UI (Dev):** [http://localhost:8090/api/v2/pla/swagger-ui/index.html](http://localhost:8090/api/v2/pla/swagger-ui/index.html)

---

## Code Quality

[![Quality Gate Status](https://sonarcloud.io/api/project_badges/quality_gate?project=Elleined_philippine-location-api)](https://sonarcloud.io/summary/overall?id=Elleined_philippine-location-api)
[![Reliability Rating](https://sonarcloud.io/api/project_badges/measure?project=Elleined_philippine-location-api&metric=reliability_rating)](https://sonarcloud.io/summary/overall?id=Elleined_philippine-location-api)
[![Maintainability Rating](https://sonarcloud.io/api/project_badges/measure?project=Elleined_philippine-location-api&metric=sqale_rating)](https://sonarcloud.io/summary/overall?id=Elleined_philippine-location-api)
[![Security Rating](https://sonarcloud.io/api/project_badges/measure?project=Elleined_philippine-location-api&metric=security_rating)](https://sonarcloud.io/summary/overall?id=Elleined_philippine-location-api)
