# Test Plan – Migrated Java Project  


## 1. Unit Test Inventory  

| Module / Package | Class / Function | Test Objective | Key Assertions |
|------------------|------------------|----------------|----------------|
| `com.example.jsf` | **HelloBean** <br/>`sayHello()` | Verify greeting generation | `message` equals `"Hello " + name + "!"` |
| `com.example.jsf` | **HelloBean** <br/>`getName()/setName()` | Property accessor integrity | `setName("Bob")` → `getName()` returns `"Bob"` |
| `com.example.jsf` | **HelloBean** <br/>`getMessage()/setMessage()` | Message mutability | `setMessage("test")` → `getMessage()` returns `"test"` |
| `com.example.service` | **UserService** <br/>`createUser(User)` | Business rule: email format, password hash | Throws `InvalidEmailException` for bad email; stored password is hashed |
| `com.example.dao` | **UserDao** <br/>`findById(Long)` | Persistence mapping correctness | Returns non‑null `User` with expected fields; `null` when ID absent |
| `com.example.util` | **DateUtils** <br/>`format(LocalDate)` | Date formatting across locales | Output matches `DateTimeFormatter.ofPattern("yyyy-MM-dd")` |
| `com.example.rest` | **UserResource** <br/>`GET /users/{id}` | REST response mapping | HTTP 200 + JSON body with correct fields; 404 for missing ID |
| `com.example.rest` | **UserResource** <br/>`POST /users` | Input validation & creation | Returns 201 + Location header; rejects duplicate email (409) |

*All unit tests should be written with JUnit 5 + AssertJ (or Hamcrest) and run on the target JDK version.*  


## 2. Automated Test Plan  

### 2.1 Integration / API Checks  

| Test Suite | Scope | Tools | Critical Checks |
|------------|-------|-------|-----------------|
| **Spring / CDI Integration** | Verify bean discovery, injection, and request scope | Arquillian + Weld‑SE (or Jakarta CDI Test) | `HelloBean` is injectable in a mock `FacesContext`; `@RequestScoped` lifecycle works |
| **Persistence Layer** | End‑to‑end DB interaction | Testcontainers (PostgreSQL/MySQL) + JPA/Hibernate | Entity mappings, transaction roll‑back, cascade delete |
| **REST API** | Endpoints, serialization, security | RestAssured + WireMock (for external services) | Status codes, JSON schema validation, JWT auth flow |
| **JSF Navigation** | Page rendering & navigation rules | Selenium WebDriver (headless Chrome) | `welcome.xhtml` loads, `sayHello` updates UI, navigation outcomes correct |
| **Messaging / Async** (if present) | JMS / Kafka pipelines | Testcontainers + Awaitility | Message produced/consumed, ordering, idempotency |

### 2.2 Regression Suite  

*Run on every CI build (GitHub Actions / Jenkins)*  

1. **Full unit test run** – all modules.  
2. **Integration smoke** – CDI boot, one DAO operation, one REST call.  
3. **UI sanity** – login → welcome page → logout (Selenium).  
4. **Performance guard** – simple JMH micro‑benchmark for `UserService.createUser` (ensure no regression > 5%).  

All suites must be **parallelizable** and **fail fast**; generate JUnit XML for CI reporting.


## 3. Manual Test Cases – Top User Flows  

| # | Flow | Steps | Expected Result |
|---|------|-------|-----------------|
| **M1** | **User Registration** | 1. Open `/register.xhtml` <br/>2. Fill valid name, email, password <br/>3. Click **Submit** | Success toast, redirected to login, user persisted in DB |
| **M2** | **Login + Greeting** | 1. Open `/login.xhtml` <br/>2. Enter credentials <br/>3. Submit <br/>4. Navigate to `welcome.xhtml` <br/>5. Enter name “Alice” in HelloBean form <br/>6. Click **Say Hello** | Home page shows “Hello Alice!”; session holds authenticated principal |
| **M3** | **Invalid Email Handling** | 1. Open `/register.xhtml` <br/>2. Enter malformed email <br/>3. Submit | Inline validation error “Invalid email address”; no DB insert |
| **M4** | **Session Timeout** | 1. Login <br/>2. Wait > configured idle timeout (e.g., 15 min) <br/>3. Click any protected link | Redirect to login page with “Session expired” message |
| **M5** | **Logout** | 1. Click **Logout** button from any page | Session invalidated, redirected to public landing page, subsequent protected URLs redirect to login |

*Testers should record screenshots and any console errors.*  


## 4. Version‑Migration Focus – Likely Breakage Areas  

| Area | Reason for Potential Breakage | Targeted Tests |
|------|------------------------------|----------------|
| **CDI / Jakarta EE namespace** | `javax.*` → `jakarta.*` package rename; bean annotations may still reference old packages | CDI integration tests, `HelloBean` injection, JSF page rendering |
| **Servlet API** | `javax.servlet.*` → `jakarta.servlet.*` – filter/servlet registration may fail | Integration test that boots embedded server, UI navigation tests |
| **JPA / Hibernate** | `javax.persistence.*` → `jakarta.persistence.*`; column/DDL generation differences | DAO unit tests, persistence integration tests |
| **JSF / Facelets** | `javax.faces.*` → `jakarta.faces.*`; tag libraries may need update | Selenium flow **M2** (welcome page) |
| **Dependency versions** (e.g., Spring, Lombok, Jackson) | Binary incompatibilities, changed default serializers | REST API tests (`UserResource`) |
| **Java language level** (e.g., migrating from JDK 8 → JDK 17) | Removed APIs (`java.util.Date` usage, `javax.xml.bind`), module system restrictions | All unit tests that compile; especially `DateUtils` |
| **Logging framework** (SLF4J/Log4j2 version bump) | Configuration file format changes | No functional test, but add a smoke test that starts the app and checks log output for errors |
| **Build tool plugins** (Maven/Gradle) | Plugin goals renamed (`maven-compiler-plugin` version) | CI build verification; ensure `mvn verify` passes |

**Mitigation:**  
- Run the **Version‑Migration Test Matrix** (unit + integration) on a clean checkout before merging.  
- Flag any failing test as **migration blocker** and add a ticket to update code or dependencies.  


*End of Test Plan.*