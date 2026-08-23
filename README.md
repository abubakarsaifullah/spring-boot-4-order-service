# Migrating a Spring Boot 3 Application to Spring Boot 4.1 and Java 21

A small order service showing a controlled migration target for Spring Boot 4.1 and Java 21, including focused web, validation, JPA, Flyway, Jackson 3, Testcontainers, health probes, and rollback-aware verification.

Companion article: [Migrating a Spring Boot 3 Application to Spring Boot 4.1 and Java 21](https://www.abubakarsaifullah.com/blog/spring-boot-4-java-21-migration)

## Architecture and flow

1. A REST controller validates order creation and lookup requests.
2. Spring Data JPA persists orders in PostgreSQL.
3. Flyway owns the database schema baseline.
4. Focused Spring Boot 4 starters keep runtime and test dependencies explicit.
5. Web-slice and Testcontainers tests protect the migration contract.

## Prerequisites

- JDK 21
- Maven 3.9 or newer
- Docker for PostgreSQL and Testcontainers

## Technology baseline

| Component | Version or choice |
| --- | --- |
| Java | 21 |
| Spring Boot | 4.1.1 |
| Spring Framework | 7.x |
| PostgreSQL | 17 |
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
| `DATABASE_PASSWORD` | `orders` | Local-only database password |

Never commit a populated `.env` file or real credentials.

## Build, test, and run

```bash
docker compose up -d
mvn clean verify
mvn spring-boot:run
```

## Usage example

```bash
curl --fail-with-body \
  -H 'Content-Type: application/json' \
  -d '{"customerReference":"customer-42","amount":19.95}' \
  http://localhost:8080/api/orders

curl --fail http://localhost:8080/actuator/health
```

## Testing

Run the complete Maven verification lifecycle:

```bash
mvn clean verify
```

The included tests focus on the deterministic boundaries described in the article. Provider-backed behaviour still requires valid model access and environment-specific integration testing.

## Troubleshooting

- If Hibernate validation fails, verify Flyway ran and the datasource points to the expected database.
- If Boot 4 imports fail, compare focused starter dependencies before adding the classic compatibility starter.
- If JSON behaviour changes, review Jackson 3 customizers and serialized API contract tests.

## Security and production notes

- Upgrade to the latest compatible Spring Boot 3.5 patch before beginning the major migration.
- Record baseline behaviour, dependency trees, metrics, and rollback criteria before changing the parent version.
- Remove the properties migrator after all configuration warnings are resolved.
- Roll out gradually and compare error rate, latency, memory, and database behaviour against the baseline.

## Source synchronization

The Java, XML, YAML, SQL, JSON, and text source files in this folder are synchronized from the matching article code fences. The portfolio command `npm run sync:projects` regenerates them, and `npm run validate:projects` checks that article and repository source still match. Files such as this README, `.env.example`, and local Compose helpers are repository support files and are not presented as article snippets.
