# BRIEF.md

## Purpose & Scope

`philippine-location-api` is a read-only Spring Boot REST API serving structured Philippine geographic hierarchy data: **Regions -> Provinces -> Cities/Municipalities -> Barangays**. It does not support mutations (POST/PUT/PATCH/DELETE) and is designed as a lightweight, cacheable reference service.

## Core Flows & Endpoints

All endpoints are served under context path `/api/v2/pla` and use `GET` only:

- `/regions` (`RegionController`)
- `/regions/{regionId}/provinces` (`ProvinceController`)
- `/regions/{regionId}/provinces/{provinceId}/cities` (`CityController`)
- `/regions/{regionId}/provinces/{provinceId}/cities/{cityId}/baranggays` (`BaranggayController`)

Requests flow through Spring Web MVC (with virtual threads enabled) -> Service layer (with Redis caching, default TTL 30 minutes) -> Spring Data JDBC repositories backed by MySQL tables, functions, and stored procedures seeded via Flyway migrations (`V1__schema.sql` through `V5__insert_baranggays.sql` and repeatable `R__*.sql` scripts).

## Key Design Decisions

- **Spring Data JDBC over JPA:** Keeps persistence explicit and lightweight for read-heavy hierarchical queries and stored procedure calls.
- **Redis Caching:** Reduces repeated database reads for static geographic data (`spring.cache.redis.cache-null-values=false`).
- **Flyway-managed schema & routines:** Reproducible database initialization across dev and prod environments.
- **Strict null safety:** Enforced at compile time with Error Prone + NullAway in JSpecify mode.
- **Hardened production container:** Multi-stage Java 25 Alpine Docker build running non-root with a read-only filesystem, dropped capabilities, and memory/CPU limits.

## Operations Snapshot

- **Development (`8090`):** Start MySQL (`3307`) and Redis (`6380`) via `deployment/dev/docker-compose.yml`, copy `deployment/dev/.env.example` to `deployment/dev/.env`, and run `PhilippineLocationApiApplication` from your IDE. Swagger UI is enabled at `/api/v2/pla/swagger-ui/index.html`.
- **Production (`8091`):** Copy `deployment/prod/.env.example` to `deployment/prod/.env`, set strong DB credentials and `UID`/`GID`, and run `docker compose pull && docker compose up -d` inside `deployment/prod/`. Swagger UI is disabled by default.
- **Health check:** `GET /api/v2/pla/actuator/health` (returns `{"status":"UP"}`).
- **Known gotchas:**
  - `ALLOWED_ORIGINS` must have no spaces after commas.
  - `JAVA_HOME` must point to the JDK root, not its `bin/` directory.
  - `@EnableCaching` lives in `config/CacheConfig.java` so `@WebMvcTest` slices don't require a mocked `CacheManager` bean.
