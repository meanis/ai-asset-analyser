# AI Asset Analyser

Summarizes recent news for a stock ticker: articles come from news providers and are summarized by an LLM with grounding checks.

## Commands

Settings come from environment variables: copy `.env.example` to `.env` and fill in the keys.

| Task | Command |
| --- | --- |
| Build and run all tests | `./gradlew build` |
| Run one test class or method | `./gradlew test --tests '<fully qualified class name>[.<method>]'` |
| Run locally | `./gradlew bootRun` |
| Build the Docker image | `docker build -t ai-asset-analyser .` |
| Run the Docker image | `docker run --rm -p 8080:8080 --env-file .env ai-asset-analyser` |

Once it is running:

- `GET http://localhost:8080/api/summary/{ticker}`: news summary for a ticker
- `GET http://localhost:8080/actuator/health`: health check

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
- `adapter/newsaggregator/<strategy>` (e.g. `adapter/newsaggregator/fallback`): implementations of the `NewsProviderAggregator` port, which combine several news providers into one
- `api`: REST controllers and response DTOs
- `config`: `@ConfigurationProperties` and bean wiring

Dependencies point inward: `domain` imports nothing from `adapter`, `api` or `config`; `adapter` and `api` may use `domain` and `config` but never each other.

## Conventions

### Style

- Minimal comments: only for non-obvious behaviour, never restating names

### Validation

- `@ConfigurationProperties` classes and domain value types validate themselves with `require` in `init`, so bad settings fail at startup and invalid values can't be constructed

### Adapters

- One `WebClient` bean per external API with its own qualifier annotation
- Adapter DTOs are `internal`, with nested classes for sub-objects

### Adding a provider

1. Implement the domain port in `adapter/<category>/<provider>`
2. Add a qualifier annotation and a `WebClient` bean for its API
3. Add its settings to `application.yaml` and `.env.example`, validated in its `@ConfigurationProperties` class
4. Wire it in `config`. If its API key is optional, leave the provider out when the key is unset, so the app still starts
5. Add a fixture under `src/test/resources/fixtures/<provider>/` and adapter unit tests

### Serialization

- Jackson imports come from `tools.jackson.*`, except annotations, which stay in `com.fasterxml.jackson.annotation`
- `@JsonNaming(SnakeCaseStrategy::class)` per class that needs it (it doesn't apply to nested classes)
- No `@JsonIgnoreProperties`, since Jackson 3 ignores unknown properties by default

### Coroutines

- Keep a `suspend` call end to end
- Do not block I/O or use `.block()`, `runBlocking` in production code
- Bridge Reactor types with `awaitSingle`/`awaitBody*`
- Rethrow `CancellationException` before any catch-all `Exception` handler

### Tests

- Every behaviour change comes with tests covering it
- `kotlin.test` assertions
- Prefer parameterised tests over single-case tests where possible: cases of the same behaviour that differ only in their input go in one `@ParameterizedTest`, not in separate tests or several assertions in one test
- Adapter unit tests stub HTTP with a MockK `ExchangeFunction` on `WebClient.builder()`
- Integration tests use `@SpringBootTest(webEnvironment = RANDOM_PORT)` with Reactor Netty stub servers and `@DynamicPropertySource`
- JSON fixtures live in `src/test/resources/fixtures/<provider>/`

### Configuration

- New settings go in `src/main/resources/application.yaml` under `app.*`, backed by an environment variable listed in `.env.example`
- Error messages for settings name the property and its environment variable, e.g. `app.news.max-articles must be positive (env var MAX_ARTICLES)`
- API keys of optional providers may be unset, and the app must still start: an unset key leaves the provider out at wiring time in `config`, while its bean is still created

### Security

- External API keys never appear in logs or exception messages

## Workflow

- Run `./gradlew build` (compiles and runs all tests) and make sure it passes before reporting work as done
- Commit messages: one imperative, sentence-case subject line with no prefix or trailing period, e.g. `Add the Alpha Vantage news adapter`
- Leave changes uncommitted until the owner has reviewed them and says to commit
- Never push unless asked
- Never read, print or commit files containing real credentials; they stay excluded by `.gitignore` and `.dockerignore`
