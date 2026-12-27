# Spring Boot Testing Lab

A learning project for comparing different ways to test a Spring Boot application: from domain rules without Spring to an HTTP request that flows through the application and persists data in PostgreSQL. The lab also uses a simulated stock provider and runs tests automatically with GitHub Actions.

The use case is deliberately small: **register an order with a positive quantity if the provider reports that stock is available**. The application checks availability, but **does not reserve or deduct stock**; it therefore does not solve the concurrency problems involved in selling the same units.

## Technologies

| Tool | Purpose in the lab |
|---|---|
| Java 25, Spring Boot 4.2.1 and Maven Wrapper | Language, application framework and project build. |
| JUnit 5 and AssertJ | Test execution and assertions. |
| Mockito | Simulating Java dependencies in isolated tests. |
| Spring MVC, MockMvc and RestTestClient | HTTP endpoint and tests of the web layer and complete application. |
| Spring Data JPA and PostgreSQL 18 | Order persistence. |
| Flyway | Database schema creation and versioning. |
| Testcontainers | A real, temporary PostgreSQL database for tests. |
| WireMock 3.13.1 | A simulated HTTP server for the stock provider. |
| GitHub Actions | Automatic build and test execution. |

## Flow and structure

```mermaid
flowchart LR
    Client -->|"POST /orders"| Controller
    Controller -->|"CreateOrderCommand"| Service["OrderService"]
    Service -->|creates and validates| Order["Order: domain"]
    Service -->|"StockProvider: port"| StockClient["Stock HTTP adapter"]
    StockClient -->|GET /stock| Provider["External provider"]
    Service -->|"OrderRepository: port"| Adapter["JPA adapter and mapper"]
    Adapter --> PostgreSQL
```

The controller converts the request into a command, and the service coordinates the use case. `Order` enforces the positive quantity rule. The `StockProvider` and `OrderRepository` ports allow the service to remain independent of HTTP and JPA details; their implementations live in the infrastructure layer.

`Order` is the domain model; `OrderEntity` is its JPA representation. `OrderMapper` converts between them, including the identifier and quantity. The Spring Data repository works with the entity; the adapter implements the domain port.

The Maven project lives in `orden-testing-lab/`:

```text
orden-testing-lab/
├── src/main/java/.../
│   ├── domain/             # Order and ports
│   ├── application/        # Command and service
│   └── infraestructure/    # REST, stock client and JPA persistence
├── src/main/resources/
│   ├── application.properties
│   ├── application-test.properties
│   └── db/migration/       # Flyway migration for orders
└── src/test/java/...       # Tests at each level
```

## API and stock provider

The application exposes `POST /orders`:

```json
{"quantity": 5}
```

The service creates the `Order` and queries the provider using `GET /stock?quantity=5`. An example provider response is:

```json
{"available": true}
```

If stock is available, the order is saved and returned with **201 Created**. If the quantity is invalid or stock is unavailable, the service throws an exception and does not save the order. The controller currently converts any `IllegalArgumentException` into a **400** with the message `Quantity must be positive`; that message is misleading when the actual reason is insufficient stock.

The HTTP client sets limits of **2 seconds to connect** and **2 seconds to read**. An HTTP error, timeout or response without an `available` field raises an exception; it is not interpreted as a valid «out of stock» response.

## Testing strategy

The testing pyramid is a **guide**, not a rule about the exact number of tests: more isolated tests are usually fast and help locate errors, while tests that integrate more components build confidence in their connections but require more infrastructure.

```text
                  /\
                 /  \       Full integration
                /____\      HTTP + Spring + PostgreSQL + WireMock
               /      \
              /________\    Layer and HTTP client tests
             /          \   WebMvcTest, DataJpaTest and WireMock
            /____________\
           /              \ Pure unit tests
          /________________\ Domain and service with Mockito
```

`@WebMvcTest` and `@DataJpaTest` are **not pure unit tests**: they load part of the Spring context. The latter also integrates a real test database. WireMock starts a simulated HTTP server, but the client under test makes a real HTTP request to that server.

| Test | What it checks | Spring and dependencies |
|---|---|---|
| `OrderTest` | A positive quantity is accepted; zero, negative values and `null` are rejected. | No Spring context or external dependencies. |
| `OrderServiceTest` | Creation with stock, rejection of invalid quantities and rejection without saving when stock is unavailable. | No Spring context; repository and provider mocked with Mockito. |
| `OrderControllerMockMvcTest` | Input JSON, `201` response, `400` response for a simulated exception and a request without a body. | `@WebMvcTest` loads the web layer; `OrderService` is a mock. No database. |
| `JpaOrderRespositoryAdapterTest` | Saving, the generated identifier and retrieving the quantity. | `@DataJpaTest`, JPA adapter, Flyway and temporary PostgreSQL with Testcontainers. |
| `StockProviderTest` | Available and unavailable stock, HTTP 500, timeout, empty body and missing `available` field. | Real HTTP client and WireMock server; no Spring context. |
| `OrderItTest` | An HTTP request creates an order, checks stock and saves the quantity in PostgreSQL. | `@SpringBootTest` with a server on a random port, temporary PostgreSQL and WireMock. |

### TDD: red, green, refactor

The project uses the TDD cycle as a learning approach:

1. **Red:** write a test describing the desired behavior and verify that it fails.
2. **Green:** implement the minimum necessary to make it pass.
3. **Refactor:** improve the design while preserving behavior, then run the tests again.

For example, first express that a quantity of zero must be rejected; then add validation to `Order`. When introducing stock, service tests check that an order is not saved if the provider returns `false`.

### Mockito versus real PostgreSQL

With Mockito, you decide what a dependency returns and verify interactions such as `never().save(...)`. This tests the service's decision quickly and in isolation, but **does not demonstrate** that JPA, the mapper or the database works.

With PostgreSQL and Testcontainers, the test exercises the entities, migrations, mapper and actual persistence operations. It can detect, for example, a column or schema error that a mock would miss. In exchange, it requires Docker and takes longer. The two tests answer different questions and complement each other.

### What each Spring test loads

- **`@WebMvcTest`:** loads Spring's web slice. `MockMvc` sends requests through the MVC infrastructure without starting a real HTTP server. `@MockitoBean` replaces the service: the test verifies the controller's response, not the service's actual logic.
- **`@DataJpaTest`:** loads the persistence slice. `@Import` includes the adapter, and `@AutoConfigureTestDatabase(replace = NONE)` retains the datasource configured for Testcontainers. After saving, `flush()` sends changes to the database and `clear()` clears the persistence context before retrieving the entity.
- **`@SpringBootTest(webEnvironment = RANDOM_PORT)`:** loads the application and starts an HTTP server on an available port. `RestTestClient` makes a request to the endpoint; both the response and the database state are checked.

### Testcontainers, Flyway and WireMock

In the `test` profile, the URL `jdbc:tc:postgresql:18:///order` causes Testcontainers to create a temporary PostgreSQL database; it does not use the development database. Flyway applies the same `V1__create_orders.sql` migration to the container, and `ddl-auto=validate` makes Hibernate validate the schema rather than create it. The migration creates the `orders` table, a generated ID and the positive quantity constraint.

WireMock simulates the **external server**, not the HTTP client. In `StockProviderTest`, a JUnit extension starts and stops WireMock. In `OrderItTest`, the server starts before the Spring context is created, and `@DynamicPropertySource` supplies its dynamic URL to Spring. Tests configure responses with `stubFor`; the full integration test also verifies that the expected request arrived.

In the timeout test, WireMock delays its response by four seconds. The client stops waiting earlier because of its read timeout: Spring throws `ResourceAccessException`, whose most specific cause is `SocketTimeoutException`.

## Requirements

- JDK 25 and a running Docker installation; Testcontainers needs access to the Docker daemon.
- Access to the Maven repositories and required container images on first use.
- Maven does not need to be installed separately: `./mvnw` downloads the version configured by the project.

The repository includes a devcontainer with Java and a Docker Compose configuration. The Compose credentials are **demo data** and must not be reused in real environments.

## Running the tests

From the repository root:

```bash
cd orden-testing-lab
./mvnw clean verify
```

This command compiles, runs the tests and verifies the build. Tests using `jdbc:tc:` require Docker, but do not require the development PostgreSQL database or an external stock provider to be running.

To run an individual class:

```bash
./mvnw -Dtest=OrderTest test
./mvnw -Dtest=OrderServiceTest test
./mvnw -Dtest=OrderControllerMockMvcTest test
./mvnw -Dtest=JpaOrderRespositoryAdapterTest test
./mvnw -Dtest=StockProviderTest test
./mvnw -Dtest=OrderItTest test
```

`OrderItTest` ends in `Test`, so Maven Surefire includes it in the regular test run. Reports are written to `orden-testing-lab/target/surefire-reports/`.

**Isolation:** the test profile overrides the development URL, but higher-priority external properties can override it in turn. Check the effective configuration and Testcontainers logs before running tests in a shared environment. The full integration test deletes orders from its test database before running: **never point it at a database containing real data**.

## Running the application

Compose provides the development PostgreSQL database; from the repository root, start it with:

```bash
docker compose -f .devcontainer/compose.yaml up -d postgresql
```

PostgreSQL initializes the `order` database when its volume is first created; Flyway applies the migration inside that database when the application starts. The current configuration uses the `postgresql` host, which is accessible from the Compose network. If you run Java directly on your machine, override the URL to use `localhost`.

The application also requires `stock.base-url`, an accessible URL for a service compatible with the contract above. **The repository does not include a running stock provider for development**: WireMock starts only in tests. For example, from the `orden-testing-lab` directory, with a test provider accessible on the specified port:

```bash
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/order \
STOCK_BASE_URL=http://localhost:8082 \
./mvnw spring-boot:run
```

The provider URL and port are examples: they must point to a service that is actually available. The application cannot create orders successfully without it.

## Continuous integration

The [`.github/workflows/ci.yaml`](.github/workflows/ci.yaml) workflow runs in GitHub Actions **on every push**, regardless of branch. It does not configure a separate `pull_request` event.

The job uses `ubuntu-latest`, checks out the code, sets up Java 25 with Corretto, restores a Maven cache and runs `./mvnw clean verify` from `orden-testing-lab`. If a test fails, Maven and the job fail. Finally, it attempts to upload `surefire-reports` as a `test-results` artifact, even if an earlier step failed. Testcontainers tests require a runner with Docker available.

## Limitations and possible extensions

- The stock provider is simulated in tests; no external provider service is included for normal application execution.
- Checking availability does not reserve stock or guarantee consistency under concurrent requests.
- `@Valid` and `@RestControllerAdvice` are not used; the controller applies simple exception handling and does not correctly distinguish every error.
- Development credentials are disposable and included in the lab configuration. For real environments, credentials must be managed outside the repository; tests must not receive real credentials.
- WireMock tests cover client failures; the current full integration test covers the happy path, not every possible provider failure.
- Sonar, JaCoCo, PIT and ArchUnit are not configured. They are options for exploring quality, coverage, mutation testing or architecture rules, but a coverage number does not replace behavioral tests.
