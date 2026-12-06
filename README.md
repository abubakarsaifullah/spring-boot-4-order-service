# Migrating a Spring Boot 3 Application to Spring Boot 4.2 and Java 21

A small order service showing the migration target for a Spring Boot 3.5 application moved to Spring Boot 4.2 on Java 21: focused webmvc, validation, JPA, and Flyway starters, Jackson 3, ProblemDetail errors, health probes, and unit, slice, and Testcontainers tests.

Companion article: [Migrating a Spring Boot 3 Application to Spring Boot 4.2 and Java 21](https://www.abubakarsaifullah.com/blog/spring-boot-4-java-21-migration)

## Architecture and flow

1. OrderController validates create requests and returns 201 with a Location header, 404 for unknown ids, and RFC 9457 problem details for invalid input.
2. OrderService owns the business rules (trimmed reference, RECEIVED status, microsecond timestamps from an injected Clock).
3. Spring Data JPA persists orders in PostgreSQL; Hibernate validates the mapping against the schema.
4. Flyway (with flyway-database-postgresql) is the single owner of the database schema.
5. Focused Spring Boot 4 starters keep runtime and test dependencies explicit; Jackson 3 is customised through JsonMapperBuilderCustomizer.
6. Unit (Mockito), @WebMvcTest slice, and @SpringBootTest + Testcontainers tests protect the migration contract; the Testcontainers test is skipped when Docker is absent.

## Prerequisites

- JDK 21
- Maven 3.9 or newer
- PostgreSQL 18 (the bundled compose.yaml starts one with Docker)
- Optional: Docker, to run the Testcontainers integration test (skipped without Docker)

## Technology baseline

| Component | Version or choice |
| --- | --- |
| Java | 21 |
| Spring Boot | 4.2.0 |
| Spring Framework | 7.1.0 |
| Hibernate ORM | 7.4.15.Final |
| Flyway | 12.11.0 |
| PostgreSQL | 18 |
| Testcontainers | 2.0.5 |
| Build | Maven |

## Environment variables

Copy the example file and export the values in your shell. Spring Boot does not automatically load a repository-root `.env` file.

```bash
cp .env.example .env
set -a
. ./.env
set +a
```

| Variable | Local default | Purpose |
| --- | --- | --- |
| `DATABASE_URL` | `jdbc:postgresql://localhost:5432/orders` | PostgreSQL JDBC URL |
| `DATABASE_USERNAME` | `orders` | Database user |
| `DATABASE_PASSWORD` | `orders` | Local-only database password; use a secret store elsewhere |

Never commit a populated `.env` file or real credentials.

## Build, test, and run

```bash
docker compose up -d
mvn clean verify
java -jar target/order-service-0.0.1-SNAPSHOT.jar
```

## Usage example

```bash
ORDER_ID=$(curl --fail-with-body -s \
  -H 'Content-Type: application/json' \
  -d '{"customerReference":"customer-42","amount":19.95}' \
  http://localhost:8080/api/orders | sed -n 's/.*"id":"\([^"]*\)".*/\1/p')

curl --fail-with-body "http://localhost:8080/api/orders/${ORDER_ID}"

curl --fail http://localhost:8080/actuator/health
curl --fail http://localhost:8080/actuator/health/readiness
```

## Testing

Run the complete Maven verification lifecycle:

```bash
mvn clean verify
```

The included tests focus on the deterministic boundaries described in the article. Provider-backed behaviour still requires valid model access and environment-specific integration testing.

## Troubleshooting

- If startup fails with 'Unsupported Database: PostgreSQL', the flyway-database-postgresql module is missing.
- If Hibernate validation fails, verify Flyway ran and the datasource points to the expected database.
- Without Docker, the build logs one Testcontainers 'Could not find a valid Docker environment' line and reports the integration test as skipped; that is expected.
- If Boot 4 imports fail, compare focused starter dependencies before adding the classic compatibility starter.
- If JSON behaviour changes, review Jackson 3 customizers and the serialized API contract tests.

## Security and production notes

- Spring Boot 3.5 OSS support ended on 30 June 2026 and 4.0 OSS support ends on 31 December 2026; target 4.2 (OSS support until 31 December 2027).
- Record baseline behaviour, dependency trees, metrics, and rollback criteria before changing the parent version.
- Set spring.properties.migrator.fail=on-warning in CI while migrating, then remove the properties migrator.
- Replace RestTemplate and TestRestTemplate (deprecated for removal) in a separate change after the migration.
- Upgrade the JDK to Java 25 as its own change once the Boot 4.2 rollout is stable.
- Roll out gradually and compare error rate, latency, memory, and database behaviour against the baseline.

## Source synchronization

The Java, XML, YAML, SQL, JSON, and text source files in this folder are synchronized from the matching article code fences. The portfolio command `npm run sync:projects` regenerates them, and `npm run validate:projects` checks that article and repository source still match. Files such as this README, `.env.example`, and local Compose helpers are repository support files and are not presented as article snippets.
