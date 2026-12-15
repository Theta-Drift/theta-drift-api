---
name: project-conventions
description: Shared coding conventions and project structure rules for theta-drift-api. Invoke at the start of any task in this repo.
---

# Project conventions

## Stack & build

- Kotlin 2.4 / Spring Boot 4.2 / Java 25 toolchain, Gradle Kotlin DSL.
- Starters: Data JPA, Web, Flyway, RestClient, Security, Validation, Spring AI MCP server (`spring-ai-starter-mcp-server-webmvc`), and `hibernate-vector` for pgvector.
- Upstream market data comes from the sibling `io.github.luchiancode:eulerpool-adapter` library.
- JSON is Jackson 3 (`tools.jackson` + `jackson-module-kotlin`).

## Package layout

Root package `io.github.luchiancode.theta_drift_api`:

- `api/` — REST controllers (`api/rest`), MCP tools (`api/mcp`), request DTOs (`api/dtos`), and shared ticker helpers in `api/RequestValidation.kt`.
- `clients/` — outbound HTTP clients grouped by provider with response DTOs in `clients/dtos`.
- `config/` — Spring `@Configuration(proxyBeanMethods = false)` classes.
- `db/` — JPA `entities`, `repositories`, and entity mappers in `db/mappers` (`toEntity()` extensions).
- `jobs/` — `@Scheduled` background work, gated by `@ConditionalOnProperty`.
- `services/` — domain services grouped by feature, with service DTOs (`services/dtos`) and mappers (`services/mappers`).

## Persistence

- Entities are regular `class`es, never `data class`. DB-generated ids are `val id: Long? = null` annotated `@get:JsonIgnore`. Use `BigDecimal` for prices, ratios, and volumes, and `Instant` for timestamps.
- Enforce uniqueness in the Flyway migration and mirror it in `@Table(uniqueConstraints = ...)`; do not rely on application checks alone.
- Associations are `FetchType.LAZY`. Add `@EntityGraph` to repository methods to avoid N+1 (see `RatingRepository`).
- Schema is migration-driven. Add `src/main/resources/db/migration/V<n>__<name>.sql`; `spring.jpa.hibernate.ddl-auto: none`.
- `open-in-view: false` — map entities to DTOs inside the service transaction.
- pgvector: `Article.embedding` is a `FloatArray` with `@JdbcTypeCode(SqlTypes.VECTOR)` and `@Array(length = 768)`; the column is `vector(768)`.

## Entities vs DTOs

- Use `data class` DTOs for request bodies (`api/dtos`, with `@field:` validation annotations) and composite responses (`services/dtos`); simple reads that serialize entities directly must hide internal fields (`id`, `embedding`) with `@get:JsonIgnore`.
- Transport models are `data class`es (`RatingDto`, `RatedArticleDto`); persistence models are entities.
- Upstream → entity mapping is an extension function (`toEntity()`) in `db/mappers`.

## Domain naming

- `ticker` is the canonical external identifier (DTO fields, entity fields, report map keys). `identifier`/`isin`/`wkn` stay internal to `Instrument`.

## Services & clients

- Services are `@Service` classes with constructor injection (use `@param:` on constructor `@Value` / `@Qualifier`); controllers stay thin and delegate.
- Outbound HTTP uses `RestClient` built from `RestClient.Builder` with `.baseUrl(...)` from config; `setBearerAuth(...)` when an API key is configured.
- Connect/read timeouts are global (`spring.http.clients` in `application.yaml`).
- Logging via `LoggerFactory.getLogger(javaClass)`.

## Web layer

- Controllers validate inputs with jakarta annotations (`@Pattern`, `@Size`, `@Min`, `@Max`, `@NotBlank`, `@Valid`) and delegate.
- Normalize tickers through `api/RequestValidation.kt`: `normalizeTicker` (trim + uppercase), `normalizeQuoteTickers` (normalize + distinct), `TICKER_PATTERN`.
- Throw `ResponseStatusException` for errors; problem details are enabled (`spring.mvc.problemdetails`).
- MCP tools are `@McpTool` / `@McpToolParam` methods in `api/mcp/MarketDataTools.kt`, returning JSON strings via `JsonMapper`.

## Configuration

- `application.yaml` uses `${ENV:default}` placeholders and optionally imports `.env` (`optional:file:.env[.properties]`).
- Provider config keys: `eulerpool`, `embedding`, `decision`, `fin-analysis-agent`, `articles`.
- App binds `127.0.0.1:3060`; Postgres is `pgvector/pgvector:pg18` on `127.0.0.1:3061` (see `docker-compose.yaml`).

## Tests

- `@SpringBootTest` with in-memory H2 (`src/test/resources/application.yaml`). There is no Postgres/pgvector test profile yet — see the open testing decision in `preferences`.
