---
name: project-conventions
description: Shared coding conventions and project structure rules for theta-drift-api. Invoke at the start of any task in this repo.
---

# Project conventions

## Stack & build

- Kotlin 2.4 / Spring Boot 4.2 / Java 25 toolchain, Gradle Kotlin DSL.
- Starters: Data JPA, Web, Actuator (Prometheus metrics at `/actuator/prometheus`), Flyway, RestClient, Security, Validation, Spring AI MCP server (`spring-ai-starter-mcp-server-webmvc`), and `hibernate-vector` for pgvector.
- Upstream market data (quotes, ratios, instruments) comes from an external REST service via `clients/FinInfoClient`.
- Articles come from the `news-aggregator` library through `ArticleAggregator.getLatestArticles()`, resolved from GitHub Packages (`Theta-Drift/news-aggregator`, credentials from `gpr.user` / `gpr.key` in `~/.gradle/gradle.properties`); to take a change, publish a new version of the library by pushing a `v*` tag there and bump the dependency version here. `ArticleService.getLatestArticles` embeds and saves only unseen articles; an article whose embedding fails is not saved or returned, so it is retried on the next poll. `SourceArticle.id` is mapped to `externalId` in `ArticleMapper` and is never sent to the fin agent. Never use the word "news" in code names; use "article".
- JSON is Jackson 3 (`tools.jackson` + `jackson-module-kotlin`).

## Package layout

Root package `io.github.luchiancode.theta_drift_api`:

- `api/` — REST controllers (`api/rest`), MCP tools (`api/mcp`), request DTOs (`api/dtos`), and shared ticker helpers in `api/RequestValidation.kt`.
- `clients/` — outbound HTTP clients directly under `clients/` with response DTOs in `clients/dtos`.
- `config/` — Spring `@Configuration(proxyBeanMethods = false)` classes.
- `db/` — JPA `entities`, `repositories`, and entity mappers in `db/mappers` (`toEntity()` extensions).
- `jobs/` — `@Scheduled` background work, gated by `@ConditionalOnProperty`.
- `services/` — domain services directly under `services/` (plus `services/dataprep`), with service DTOs (`services/dtos`) and mappers (`services/dtos/mappers`).

## Persistence

- Entities are regular `class`es, never `data class`. DB-generated ids are `val id: Long? = null` annotated `@get:JsonIgnore`. Use `BigDecimal` for prices, ratios, and volumes, and `Instant` for timestamps.
- Enforce uniqueness in the Flyway migration and mirror it in `@Table(uniqueConstraints = ...)`; do not rely on application checks alone.
- Associations are `FetchType.LAZY`. Add `@EntityGraph` to repository methods to avoid N+1 (see `RatingRepository`).
- Schema is migration-driven. Migrations are named `V1.<n>__<info>.sql` (`V1.1`, `V1.2`, … `V1.10`, `V1.11`) in `src/main/resources/db/migration`. `V1.1__init.sql` holds the full baseline schema; add later changes as new `V1.<n>` files; `spring.jpa.hibernate.ddl-auto: none`.
- `Quote` and `Ratio` mirror the `FinInfoClient` response shapes as flat columns (upstream field names in camelCase, snake_case columns). Use explicit `@Column(name = ...)` where the camelCase → snake_case strategy would not split the name (`trailingPE`, `priceToSalesTrailing12Months`).
- `open-in-view: false` — map entities to DTOs inside the service transaction.
- pgvector: `Article.embedding` is a `FloatArray` with `@JdbcTypeCode(SqlTypes.VECTOR)` and `@Array(length = 768)`; the column is `vector(768)`.
- `Instrument.embedding` is the embedding of `description`, with the same mapping, loaded eagerly (no bytecode enhancement in this build, so `@Basic(fetch = LAZY)` would be ignored).
- `ArticleIngestionJob` picks decider candidates per article with `InstrumentService.findClosestTo` (pgvector `cosine_distance`, top 150), then `DecisionClient` asks in batches of 25 + `none`, using each instrument's description as the option text.

## Entities vs DTOs

- Use `data class` DTOs for request bodies (`api/dtos`, with `@field:` validation annotations) and composite responses (`services/dtos`); simple reads that serialize entities directly must hide internal fields (`id`, `embedding`) with `@get:JsonIgnore`.
- Transport models are `data class`es (`RatingDto`, `RatedArticleDto`); persistence models are entities.
- Upstream → entity mapping is an extension function (`toEntity()`) in `db/mappers`.

## Domain naming

- `ticker` is the canonical external identifier (DTO fields, entity fields, report map keys) and is unique on `Instrument`. `symbol` only appears in `clients/dtos` where it mirrors the `FinInfoClient` response.
- Articles use these field names (`SourceArticle.id` is mapped to `externalId`): `externalId`, `title`, `body`, `publisher`, `originalUrl`, `thumbnail`, `publishedAt`.

## Services & clients

- Services are `@Service` classes with constructor injection (use `@param:` on constructor `@Value` / `@Qualifier`); controllers stay thin and delegate.
- Each service owns and imports only its own repository — never inject another entity's repository into a service, job, or step; cross-domain reads and writes go through the owning service.
- Operations that combine domains live in a composition service that injects the owning services and no repository (e.g. `RatingArticleService` joins `ArticleService`, `InstrumentService`, and `RatingService`); this also avoids circular service dependencies.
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
- Provider settings (`FIN_INFO_BASE_URL`, `ARTICLE_SOURCE_*`, `EMBEDDING_*`, `DECISION_*`, `LLM_*`, `FIN_ANALYSIS_AGENT_BASE_URL`, `POLLING_ENABLED`) are not in `application.yaml`; they live in `.env` and are read directly as `@Value("\${ENV_NAME:default}")`.
- App binds `127.0.0.1:3060`; Postgres is `pgvector/pgvector:pg18` on `127.0.0.1:4060` (see `docker-compose.yaml`).

## Tests

- `@SpringBootTest` with in-memory H2 (`src/test/resources/application.yaml`). There is no Postgres/pgvector test profile yet.
