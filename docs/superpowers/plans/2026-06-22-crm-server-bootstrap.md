# CRM Server Bootstrap Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Install the Java backend toolchain and build a runnable Spring Boot CRM server skeleton with read-only in-memory REST APIs.

**Architecture:** Create a new `crm-server` module beside `crm-web`. The backend is a Spring Boot single application with Controller, Service, and in-memory repository layers, mirroring the current frontend demo data without introducing a database.

**Tech Stack:** Java 21, Maven, Spring Boot 4.1.x, Spring Web MVC, Spring Boot Test, JUnit 5.

---

### Task 1: Backend Toolchain

**Files:**
- Environment: macOS Java and Maven installation

- [ ] **Step 1: Verify current toolchain is missing**

Run:

```bash
java -version
mvn -version
```

Expected before install: Java Runtime missing and `mvn` not found.

- [ ] **Step 2: Repair Homebrew metadata source if needed**

Run:

```bash
brew update
brew info openjdk@21
brew info maven
```

If Homebrew still fails on the USTC mirror, temporarily unset Homebrew mirror environment variables for the install shell:

```bash
unset HOMEBREW_BREW_GIT_REMOTE
unset HOMEBREW_CORE_GIT_REMOTE
unset HOMEBREW_BOTTLE_DOMAIN
unset HOMEBREW_API_DOMAIN
brew update
```

- [ ] **Step 3: Install Java 21 and Maven**

Run:

```bash
brew install openjdk@21 maven
```

- [ ] **Step 4: Expose Java 21 on PATH**

Run:

```bash
sudo ln -sfn /opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk /Library/Java/JavaVirtualMachines/openjdk-21.jdk
```

If `sudo` is unavailable, use shell environment variables for this session:

```bash
export JAVA_HOME=/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home
export PATH="$JAVA_HOME/bin:/opt/homebrew/bin:$PATH"
```

- [ ] **Step 5: Verify installed toolchain**

Run:

```bash
java -version
mvn -version
```

Expected: Java 21 and Maven 3.6.3 or newer.

### Task 2: Maven Project Skeleton

**Files:**
- Create: `/Users/lijiahao/Desktop/Customer Management/crm-server/pom.xml`
- Create: `/Users/lijiahao/Desktop/Customer Management/crm-server/src/main/java/com/company/crm/CrmApplication.java`
- Create: `/Users/lijiahao/Desktop/Customer Management/crm-server/src/main/resources/application.yml`
- Create: `/Users/lijiahao/Desktop/Customer Management/crm-server/src/test/java/com/company/crm/CrmApplicationTests.java`

- [ ] **Step 1: Write a failing context test**

Create `CrmApplicationTests.java`:

```java
package com.company.crm;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class CrmApplicationTests {

    @Test
    void contextLoads() {
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run:

```bash
cd "/Users/lijiahao/Desktop/Customer Management/crm-server"
mvn test
```

Expected: fail because `pom.xml` or `CrmApplication` does not exist yet.

- [ ] **Step 3: Create minimal Maven/Spring Boot application**

Create `pom.xml`, `CrmApplication.java`, and `application.yml` with Spring Boot Web and Test dependencies. Use Java 21.

- [ ] **Step 4: Run context test to verify it passes**

Run:

```bash
cd "/Users/lijiahao/Desktop/Customer Management/crm-server"
mvn test
```

Expected: `CrmApplicationTests` passes.

### Task 3: Common API Response and Health Endpoint

**Files:**
- Create: `/Users/lijiahao/Desktop/Customer Management/crm-server/src/main/java/com/company/crm/common/response/ApiResponse.java`
- Create: `/Users/lijiahao/Desktop/Customer Management/crm-server/src/main/java/com/company/crm/common/exception/ResourceNotFoundException.java`
- Create: `/Users/lijiahao/Desktop/Customer Management/crm-server/src/main/java/com/company/crm/common/exception/GlobalExceptionHandler.java`
- Create: `/Users/lijiahao/Desktop/Customer Management/crm-server/src/main/java/com/company/crm/health/HealthController.java`
- Create: `/Users/lijiahao/Desktop/Customer Management/crm-server/src/test/java/com/company/crm/health/HealthControllerTests.java`

- [ ] **Step 1: Write failing health endpoint test**

Test `GET /api/health` returns `code=0`, `message=success`, and `data.status=ok`.

- [ ] **Step 2: Run health test to verify it fails**

Run:

```bash
cd "/Users/lijiahao/Desktop/Customer Management/crm-server"
mvn test -Dtest=HealthControllerTests
```

Expected: fail because `HealthController` does not exist.

- [ ] **Step 3: Implement response wrapper and health controller**

Add `ApiResponse.success(data)` and `HealthController`.

- [ ] **Step 4: Run health test to verify it passes**

Run:

```bash
cd "/Users/lijiahao/Desktop/Customer Management/crm-server"
mvn test -Dtest=HealthControllerTests
```

Expected: test passes.

### Task 4: CRM Domain Models and Demo Repository

**Files:**
- Create: `/Users/lijiahao/Desktop/Customer Management/crm-server/src/main/java/com/company/crm/customer/Customer.java`
- Create: `/Users/lijiahao/Desktop/Customer Management/crm-server/src/main/java/com/company/crm/customer/CustomerTreeNode.java`
- Create: `/Users/lijiahao/Desktop/Customer Management/crm-server/src/main/java/com/company/crm/contact/Contact.java`
- Create: `/Users/lijiahao/Desktop/Customer Management/crm-server/src/main/java/com/company/crm/activity/ActivityRecord.java`
- Create: `/Users/lijiahao/Desktop/Customer Management/crm-server/src/main/java/com/company/crm/opportunity/Opportunity.java`
- Create: `/Users/lijiahao/Desktop/Customer Management/crm-server/src/main/java/com/company/crm/task/TaskItem.java`
- Create: `/Users/lijiahao/Desktop/Customer Management/crm-server/src/main/java/com/company/crm/approval/ApprovalRequest.java`
- Create: `/Users/lijiahao/Desktop/Customer Management/crm-server/src/main/java/com/company/crm/demo/DemoCrmRepository.java`
- Create: `/Users/lijiahao/Desktop/Customer Management/crm-server/src/test/java/com/company/crm/demo/DemoCrmRepositoryTests.java`

- [ ] **Step 1: Write failing repository tests**

Test that repository returns six customers, builds one root customer tree named `龙岗水务集团`, and returns three contacts for customer `3`.

- [ ] **Step 2: Run repository tests to verify they fail**

Run:

```bash
cd "/Users/lijiahao/Desktop/Customer Management/crm-server"
mvn test -Dtest=DemoCrmRepositoryTests
```

Expected: fail because repository/domain classes do not exist.

- [ ] **Step 3: Implement domain records and demo repository**

Use Java records for read-only DTO-like domain objects. Copy the current frontend demo values from `crm-web/src/domain/demoData.ts`.

- [ ] **Step 4: Run repository tests to verify they pass**

Run:

```bash
cd "/Users/lijiahao/Desktop/Customer Management/crm-server"
mvn test -Dtest=DemoCrmRepositoryTests
```

Expected: tests pass.

### Task 5: Customer REST API

**Files:**
- Create: `/Users/lijiahao/Desktop/Customer Management/crm-server/src/main/java/com/company/crm/customer/CustomerService.java`
- Create: `/Users/lijiahao/Desktop/Customer Management/crm-server/src/main/java/com/company/crm/customer/CustomerController.java`
- Create: `/Users/lijiahao/Desktop/Customer Management/crm-server/src/test/java/com/company/crm/customer/CustomerControllerTests.java`

- [ ] **Step 1: Write failing customer controller tests**

Test:

```text
GET /api/customers returns six customers
GET /api/customers/tree returns one root with nested children
GET /api/customers/3 returns 中心城水厂
GET /api/customers/999 returns HTTP 404 with code 404
```

- [ ] **Step 2: Run customer controller tests to verify they fail**

Run:

```bash
cd "/Users/lijiahao/Desktop/Customer Management/crm-server"
mvn test -Dtest=CustomerControllerTests
```

Expected: fail because `CustomerController` does not exist.

- [ ] **Step 3: Implement service and controller**

Add read-only endpoints:

```text
GET /api/customers
GET /api/customers/tree
GET /api/customers/{id}
```

- [ ] **Step 4: Run customer controller tests to verify they pass**

Run:

```bash
cd "/Users/lijiahao/Desktop/Customer Management/crm-server"
mvn test -Dtest=CustomerControllerTests
```

Expected: tests pass.

### Task 6: Related Resource REST APIs

**Files:**
- Create: `/Users/lijiahao/Desktop/Customer Management/crm-server/src/main/java/com/company/crm/contact/ContactController.java`
- Create: `/Users/lijiahao/Desktop/Customer Management/crm-server/src/main/java/com/company/crm/activity/ActivityController.java`
- Create: `/Users/lijiahao/Desktop/Customer Management/crm-server/src/main/java/com/company/crm/opportunity/OpportunityController.java`
- Create: `/Users/lijiahao/Desktop/Customer Management/crm-server/src/main/java/com/company/crm/task/TaskController.java`
- Create: `/Users/lijiahao/Desktop/Customer Management/crm-server/src/main/java/com/company/crm/approval/ApprovalController.java`
- Create: `/Users/lijiahao/Desktop/Customer Management/crm-server/src/test/java/com/company/crm/customer/CustomerRelatedResourceControllerTests.java`

- [ ] **Step 1: Write failing related resource controller tests**

Test:

```text
GET /api/customers/3/contacts returns three contacts
GET /api/customers/3/activities returns two records
GET /api/customers/3/opportunities returns one opportunity
GET /api/customers/3/tasks returns one task
GET /api/customers/5/approvals returns one approval
GET /api/customers/999/contacts returns HTTP 404
```

- [ ] **Step 2: Run related resource tests to verify they fail**

Run:

```bash
cd "/Users/lijiahao/Desktop/Customer Management/crm-server"
mvn test -Dtest=CustomerRelatedResourceControllerTests
```

Expected: fail because controllers do not exist.

- [ ] **Step 3: Implement related resource controllers**

Each controller checks that the customer exists through `CustomerService`, then returns the matching in-memory records.

- [ ] **Step 4: Run related resource tests to verify they pass**

Run:

```bash
cd "/Users/lijiahao/Desktop/Customer Management/crm-server"
mvn test -Dtest=CustomerRelatedResourceControllerTests
```

Expected: tests pass.

### Task 7: Documentation and Final Verification

**Files:**
- Create: `/Users/lijiahao/Desktop/Customer Management/README.md`

- [ ] **Step 1: Add README run instructions**

Document:

```text
crm-web:
npm install
npm run dev
npm test -- --run
npm run build

crm-server:
mvn test
mvn package
mvn spring-boot:run
curl http://localhost:8080/api/health
```

- [ ] **Step 2: Run full backend verification**

Run:

```bash
cd "/Users/lijiahao/Desktop/Customer Management/crm-server"
mvn test
mvn package
```

Expected: all tests pass and package builds.

- [ ] **Step 3: Start backend and smoke-test health endpoint**

Run:

```bash
cd "/Users/lijiahao/Desktop/Customer Management/crm-server"
mvn spring-boot:run
```

In another command:

```bash
curl http://localhost:8080/api/health
```

Expected JSON contains `"status":"ok"`.

- [ ] **Step 4: Report non-git status**

Because `/Users/lijiahao/Desktop/Customer Management` is not a Git repository, do not run `git commit`. Report created files and verification output instead.
