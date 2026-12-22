# AGENTS.md

Instructions for AI coding agents working in `philippine-location-api`.

## Stack & Commands

- **Java:** 25 (Virtual Threads enabled)
- **Framework:** Spring Boot 4.2.0 (`spring-boot-starter-webmvc`, `springdoc-openapi-starter-webmvc-ui:3.3.0`, Jackson 3)
- **Build tool:** Gradle 9.9.4 (Groovy DSL, wrapper included)
- **Build & test:**
  - macOS / Linux: `./gradlew build --no-daemon`
  - Windows: `.\gradlew.bat build --no-daemon`
- **Static analysis:** Error Prone 4.4.0 + NullAway 0.14.4 (`NullAway:AnnotatedPackages=com.elleined`, `NullAway:JSpecifyMode=true`, severity `ERROR`). NullAway is disabled on test compilation tasks.
- **Note on `JAVA_HOME`:** Ensure `JAVA_HOME` points to the JDK 25 root directory, not its `bin/` subdirectory.

## Architecture & Conventions

- **Package-by-feature layout** under `com.elleined.philippine_location_api`:
  - `region/`, `province/`, `city/`, `baranggay/` — each contains entity, DTO, Repository, Service, ServiceImpl, and Controller
  - `config/` — `CORSConfig`, `CacheConfig`
  - `exception/` — `ExceptionController`, `PhilippineLocationAPIException`
  - `paging/` — `Pageable`, `PageRequest`
- **Dependency injection:** Use constructor injection.
- **Persistence & caching:** Spring Data JDBC + Flyway (`src/main/resources/db/migration/`) against MySQL; Redis caching via `@EnableCaching`.
- **Nullability:** Code under `com.elleined` is checked by NullAway in JSpecify mode (`org.jspecify:jspecify`). Annotate nullable parameters/returns explicitly and avoid suppressing NullAway errors without cause.
- **Read-only API:** All controllers expose `@GetMapping` endpoints only. Keep `CORSConfig` `.allowedMethods(...)` in sync if new HTTP methods are ever introduced.
- **No Lombok:** This repository does not use Lombok; do not introduce it.

## Critical Invariants & Security

- **Environment files:** Never commit `.env` or `.env.*` files (only `.env.example` templates).
- **CORS origins:** Keep `ALLOWED_ORIGINS` comma-separated with **no spaces after commas** (`@Value("#{'${allowed-origins}'.split(',')}")` does not trim whitespace).
- **Context path:** Fixed at `/api/v2/pla` in `src/main/resources/application.properties`.
- **Production Docker hardening:** Non-root user (`UID:GID`), `read_only: true`, `cap_drop: [ALL]`, `no-new-privileges:true`, `/tmp` tmpfs, resource limits, and `127.0.0.1` wget healthcheck.

## Testing & Installed Skills

- Test dependencies include JUnit Platform, `spring-boot-starter-test`, modular `*-test` starters (`webmvc`, `validation`, `actuator`), and Testcontainers (`testcontainers-junit-jupiter`, `testcontainers-mysql`).
- Companion project skills are installed under `.agents/skills/`:
  - `java-springboot`
  - `spring-boot-testing`
  - `java-junit`
  - `springboot-security`
  - `spring-boot-openapi-documentation`
