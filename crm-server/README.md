# CRM Server

Minimal Spring Boot backend skeleton for the CRM project.

## What It Provides

- `CrmApplication`
- `GET /api/health`
- `GET /api/customers/tree`
- `GET /api/customers/{id}`
- `ApiResponse<T>` for CRM business APIs
- Global not-found exception handling
- In-memory demo customer repository
- `HealthControllerTest`
- `CustomerControllerTest`
- Docker-based build and runtime path
- Maven mirror config under `.mvn/`

No MySQL integration is included in this backend skeleton yet.

## Local Maven Commands

Use these after Java 21 and Maven are available on the host:

```bash
cd crm-server
mvn test
mvn package
mvn spring-boot:run
curl http://localhost:8080/api/health
```

## Docker Maven Verification

Use this when the host does not have Java or Maven:

```bash
docker run --rm \
  -v "$PWD/crm-server":/workspace \
  -v "$HOME/.m2":/root/.m2 \
  -w /workspace \
  maven:3.9.9-eclipse-temurin-21 \
  mvn test
```

Package with Docker Maven:

```bash
docker run --rm \
  -v "$PWD/crm-server":/workspace \
  -v "$HOME/.m2":/root/.m2 \
  -w /workspace \
  maven:3.9.9-eclipse-temurin-21 \
  mvn package
```

## Docker Runtime

Build the backend image:

```bash
docker build -t crm-server:dev crm-server
```

Run it:

```bash
docker run --rm -p 8080:8080 --name crm-server-dev crm-server:dev
```

Smoke test:

```bash
curl http://localhost:8080/api/health
curl http://localhost:8080/api/customers/tree
curl http://localhost:8080/api/customers/3
curl -i http://localhost:8080/api/customers/999
```

Expected response:

```json
{
  "status": "ok",
  "service": "crm-server",
  "timestamp": "2026-06-22T00:00:00Z"
}
```
