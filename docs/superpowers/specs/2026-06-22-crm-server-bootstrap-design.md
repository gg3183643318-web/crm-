# CRM Server Bootstrap Design

## Goal

Build the first runnable backend for the CRM MVP so frontend work can later switch from local demo data to HTTP APIs.

This task includes installing the Java backend toolchain and creating a Spring Boot server skeleton. It does not include database setup, MySQL connection, MyBatis XML, or persistent CRUD.

## Environment

- Install Java 21 and Maven on this Mac.
- Prefer Homebrew because it already exists on the machine.
- If the current Homebrew mirror blocks formula metadata downloads, repair or switch the Homebrew API/bottle source enough to install `openjdk@21` and `maven`.
- Verify with `java -version` and `mvn -version`.

## Architecture

Create a new backend module:

```text
crm-server
├─ pom.xml
├─ src/main/java/com/company/crm
│  ├─ CrmApplication.java
│  ├─ common
│  ├─ customer
│  ├─ contact
│  ├─ activity
│  ├─ opportunity
│  ├─ task
│  ├─ approval
│  └─ publicpool
└─ src/test/java/com/company/crm
```

Use Spring Boot as a single application, not Spring Cloud. The first backend behaves like a Spring Boot version of the current frontend `demoData.ts`: it exposes stable REST shapes and returns in-memory CRM data.

## API Scope

Implement read-only endpoints first:

```text
GET /api/health
GET /api/customers
GET /api/customers/tree
GET /api/customers/{id}
GET /api/customers/{id}/contacts
GET /api/customers/{id}/activities
GET /api/customers/{id}/opportunities
GET /api/customers/{id}/tasks
GET /api/customers/{id}/approvals
```

All responses use a simple wrapper:

```text
ApiResponse<T>
├─ code
├─ message
└─ data
```

Missing records should return a normal HTTP error response through a global exception handler.

## Data Flow

```text
Browser / frontend
  ↓ HTTP /api
Controller
  ↓
Service
  ↓
InMemory Repository
  ↓
Demo CRM data
```

Later, the repository layer can be replaced by:

```text
Mapper + MySQL
```

without forcing the frontend API contract to change.

## Testing

Use test-first implementation for backend behavior:

- A health endpoint test proves the app starts and returns `ok`.
- Customer API tests prove list, detail, and tree endpoints return expected CRM data.
- Related resource tests prove contacts, activities, opportunities, tasks, and approvals can be queried by customer id.
- A not-found test proves missing customers are handled consistently.

Verification commands:

```text
mvn test
mvn package
```

If feasible, also start the server and smoke-test `/api/health` with `curl`.

## Out Of Scope

- Database creation or migration.
- MySQL connection configuration.
- MyBatis mapper implementation.
- Authentication and authorization.
- Real create/update/delete workflows.
- Frontend API integration.
