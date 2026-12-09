# AI Asset Analyser

AI summaries of recent stock news: articles from news providers, summarized by an AI with grounding checks.

## Stack

- **Language and runtime:** Kotlin 2 on Java 25
- **Framework:** Spring Boot 4 (Spring Framework 7)
- **Web:** WebFlux on Reactor Netty; `WebClient` for outbound HTTP
- **Concurrency:** Kotlin coroutines (`suspend` controllers and ports, `awaitBody*` on `WebClient`)
- **Serialization:** Jackson 3
- **Build:** Gradle Kotlin DSL
- **Testing:** JUnit 5, `kotlin.test`, MockK, springmockk, `kotlinx-coroutines-test`
- **Packaging and CI:** Docker (multi-stage, layered jar), GitHub Actions

## Layout

Hexagonal, under `src/main/kotlin/com/mehdi/aiassetanalyser`:

- `domain/model`, `domain/port`, `domain/service`: no Spring imports; domain services are created as beans in `config`
- `adapter/<category>/<provider>` (e.g. `adapter/news/...`): one package per external service implementing a domain port
- `api`: REST controllers and response DTOs
- `config`: `@ConfigurationProperties` and bean wiring

Dependencies point inward: `domain` imports nothing from `adapter`, `api` or `config`; `adapter` and `api` may use `domain` and `config` but never each other.

## Conventions

### Style

- Tabs for indentation
- Minimal comments: only for non-obvious behaviour, never restating names

### Validation

- `@ConfigurationProperties` classes and domain value types validate themselves with `require` in `init`, so bad settings fail at startup and invalid values can't be constructed
- Error messages for settings name the property and its environment variable, e.g. `app.news.max-articles must be positive (env var MAX_ARTICLES)`

### Adapters

- Adapters are `@Component`s
- One `WebClient` bean per external API with its own qualifier annotation
- Adapter DTOs are `internal`, with nested classes for sub-objects

### Serialization

- Jackson imports come from `tools.jackson.*`, except annotations, which stay in `com.fasterxml.jackson.annotation`
- `@JsonNaming(SnakeCaseStrategy::class)` per class that needs it (it doesn't apply to nested classes)
- No `@JsonIgnoreProperties`, since Jackson 3 ignores unknown properties by default

### Coroutines

- Rethrow `CancellationException` before any catch-all `Exception` handler

## Tests

- Every behaviour change comes with tests covering it
- `kotlin.test` assertions
- Adapter unit tests stub HTTP with a MockK `ExchangeFunction` on `WebClient.builder()`
- Integration tests use `@SpringBootTest(webEnvironment = RANDOM_PORT)` with Reactor Netty stub servers and `@DynamicPropertySource`
- JSON fixtures live in `src/test/resources/fixtures/<provider>/`

## Configuration

- New settings go in `src/main/resources/application.yaml` under `app.*`, backed by an environment variable listed in `.env.example`
- Optional providers (no API key set) keep their beans and are left out at wiring time in `config`; the app must start without their keys

## Security

- External API keys never appear in logs or exception messages
- Never read, print or commit files containing real credentials; they stay excluded by `.gitignore` and `.dockerignore`

## Workflow

- Run `./gradlew build` (compiles and runs all tests) and make sure it passes before reporting work as done
- Commit messages: one imperative, sentence-case subject line with no prefix or trailing period, e.g. `Add the Alpha Vantage news adapter`
- Leave changes uncommitted until the owner has reviewed them and says to commit
- Never push unless asked
