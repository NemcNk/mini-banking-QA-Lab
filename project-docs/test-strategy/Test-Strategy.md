# Test Strategy

**Mini Banking QA Lab**

| **Field**          | **Value**                                                    |
|--------------------|--------------------------------------------------------------|
| Version            | 1.0                                                          |
| Date               | 2026-12-28                                                   |
| Status             | Approved                                                     |
| Product            | Mini Banking QA Lab (mobile banking MVP with a REST backend) |
| Upstream documents | BRD, URD, SRS, ADR-001 – ADR-004                             |
| Related documents  | Test Plan                                                    |

## 1. Introduction

### 1.1 Purpose

A test strategy answers the question «how do we test this product in general»: which levels and kinds of tests we use, which tools, how we manage data and environments, how we handle defects and when we consider the quality sufficient. It does not depend on a schedule and changes rarely. The schedule, the volumes and the concrete scenarios are in the Test Plan.

This strategy describes the approach to testing the Mini Banking product defined by the SRS. It is also the description of the quality process of the project that the BRD (BR-06, BR-10, BR-11) requires.

### 1.2 Scope

**In scope:** all functional and non-functional requirements of the SRS (REQ-001 – REQ-078); the backend, the mobile clients (Android first, iOS as far as time allows), the integration with the core banking mock, the event stream, the test control interface; the project documentation as far as it concerns traceability.

**Out of scope:** testing of real banking systems and real money; penetration testing and load testing at a production scale; certification-level security audits; testing of third-party products themselves (the database, the message broker, the container runtime).

### 1.3 Definitions

| **Term**              | **Definition**                                                                                                                                     |
|-----------------------|----------------------------------------------------------------------------------------------------------------------------------------------------|
| Test level            | A group of tests that check the system at one scale: a class, a service with its dependencies, the whole system through its interface              |
| Test type             | A group of tests defined by what they check: function, security, performance, resilience and so on                                                 |
| Test pyramid          | A model in which there are many fast tests at the bottom (unit), fewer in the middle (API, integration) and few slow tests at the top (end-to-end) |
| Unit test             | A test of one class or function in isolation from databases and networks                                                                           |
| API test              | A test that sends HTTP requests to the running backend and checks the responses                                                                    |
| Integration test      | A test of the backend with real dependencies (database, event stream) started in containers                                                        |
| Contract test         | A test of an abstraction (port) that runs the same checks against every implementation of it                                                       |
| End-to-end (E2E) test | A test that works through the interface of the mobile application against the whole system                                                         |
| Manual test           | A test performed by a person following written steps or a charter                                                                                  |
| Exploratory testing   | Simultaneous learning, test design and execution, guided by a short mission (charter)                                                              |
| Charter               | A one-sentence mission and a time box for an exploratory session                                                                                   |
| Smoke test            | A short check of the most important functions that shows whether further testing makes sense                                                       |
| Regression test       | A repeated check that earlier working behaviour has not been broken by a change                                                                    |
| Flaky test            | A test that gives different results without a change of the code or the data                                                                       |
| Test double           | A substitute for a real component in a test (a mock, a fake, a stub)                                                                               |
| Fake                  | A simple working substitute, for example an in-memory implementation of a port                                                                     |
| TMS                   | Test management system (for example TestRail, Allure TestOps, Xray)                                                                                |
| Traceability          | The ability to follow the link between a requirement, its tests and the defects found                                                              |
| Severity              | How badly a defect harms the product                                                                                                               |
| Priority              | How soon a defect has to be fixed                                                                                                                  |

### 1.4 References

- BRD version 1.0 (BR-03, BR-05, BR-06, BR-09, BR-10, BR-11; the quality objectives in section 5).
- URD version 1.0.
- SRS version 1.0 (requirements REQ-001 – REQ-078, invariants INV-1 – INV-4, parameters P-01 – P-15).
- ADR-001 – ADR-004.
- Test Plan version 1.0.

## 2. Objectives and Principles

### 2.1 Objectives

| **ID**   | **Objective**                                                                                                                                | **Source**   |
|----------|----------------------------------------------------------------------------------------------------------------------------------------------|--------------|
| TO-01    | Show that the banking rules are enforced by the backend and not by the client                                                                | BR-02        |
| TO-02    | Show that the financial invariants INV-1 – INV-4 hold after every test run, including concurrent and repeated requests                       | BR-03        |
| TO-03    | Show that failures (repeat, double tap, backend failure, network loss, timeout, core banking failure) are reproducible and handled correctly | BR-09        |
| TO-04    | Show that every High-priority requirement has a source, acceptance criteria and at least one automated test                                  | BR-10        |
| TO-05    | Show that tests of every level run automatically in CI and the results are published                                                         | BR-06, BR-11 |
| TO-06    | Show a complete quality process: design, automation, manual and exploratory testing, defect management, reports                              | BG-01, BG-03 |

### 2.2 Principles

| **ID**  | **Principle**                    | **What it means in practice**                                                                                                                                                 |
|---------|----------------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| TS-01   | Shift-left                       | Tests are designed from the requirements and their acceptance criteria before or together with the code. Requirements are reviewed for testability first                      |
| TS-02   | Risk-based                       | The depth of testing follows the risk: money, concurrency, idempotency and failure handling get the deepest testing (section 3)                                               |
| TS-03   | The lowest effective level       | A rule is checked at the lowest level at which it can be checked reliably. A business rule is not checked through the mobile interface when it can be checked through the API |
| TS-04   | Thin end-to-end layer            | E2E tests check that the screens, the client logic and the backend work together. They do not repeat the business checks of the API level                                     |
| TS-05   | Backend as the judge             | Expected results of business checks come from the SRS and are verified in the API response and in the data, not only on the screen                                            |
| TS-06   | Deterministic data and isolation | Every test prepares its own data through the test control interface and does not depend on other tests                                                                        |
| TS-07   | Failures on demand               | Every failure that matters (delay, crash, timeout, network cut, core banking error) can be switched on by a test                                                              |
| TS-08   | Invariants after every run       | The consistency check (REQ-036) runs after every test run and a violation fails the run                                                                                       |
| TS-09   | Unknown is not failed            | A test of an unclear result (timeout, connection cut) expects the status to be verified and never a second operation                                                          |
| TS-10   | Tests are code                   | Tests are reviewed, named by one convention, free of fixed waits, and kept as stable as the product code                                                                      |
| TS-11   | Traceability                     | Every test refers to the requirement and the acceptance criterion it checks; every defect refers to the requirement it violates                                               |

## 3. Risk-Based Approach

Risk is judged by the likelihood of a defect and by the harm it would cause. The rating H (high), M (medium) or L (low) is the judgement of the author and is reviewed at each checkpoint of the Test Plan.

| **ID**  | **Area**               | **Risk**                                                                                       | **L**   | **Impact**  | **Depth of testing**                                                | **Requirements**           |
|---------|------------------------|------------------------------------------------------------------------------------------------|---------|-------------|---------------------------------------------------------------------|----------------------------|
| RSK-01  | Money movement         | Money is lost, duplicated or invented; the ledger and the balance diverge                      | M       | H           | Unit, API, database invariants after every run, seeded defects      | REQ-022, REQ-029 – REQ-036 |
| RSK-02  | Concurrency            | Two transfers spend the same money; lost update; deadlock                                      | H       | H           | Parallel API tests, repeated runs, database checks                  | REQ-019, REQ-035, REQ-043  |
| RSK-03  | Idempotency            | A repeated or concurrent request creates a second transfer                                     | M       | H           | Parallel API tests, replay tests, Redis-off tests                   | REQ-037 – REQ-042          |
| RSK-04  | Pending and recovery   | A transfer remains stuck or is processed twice after a crash                                   | M       | H           | Failure injection, restart tests, two executors in parallel         | REQ-021, REQ-026, REQ-034  |
| RSK-05  | PIN and access control | A wrong PIN is accepted; the limit is bypassed; a customer sees another customer's data        | M       | H           | Boundary tests, parallel wrong entries, authorization tests         | REQ-004 – REQ-007, REQ-020 |
| RSK-06  | Events                 | An event is lost or processed twice; a failure of the core banking system affects the transfer | M       | M           | Messaging tests, duplicate events, mock failure modes               | REQ-048 – REQ-055          |
| RSK-07  | Mobile client          | The client decides rules, creates a duplicate on a retry, or hides an unknown result           | M       | H           | E2E, manual exploratory, network faults                             | REQ-057 – REQ-060          |
| RSK-08  | Data and history       | History disagrees with the ledger; pages duplicate or skip items                               | L       | M           | API, data consistency checks                                        | REQ-044 – REQ-047          |
| RSK-09  | Test environment       | Flaky tests, slow environment, unstable devices                                                | H       | M           | Isolation, no fixed waits, quarantine rule, one-command environment | REQ-064 – REQ-069, REQ-078 |
| RSK-10  | Architecture drift     | The domain starts to depend on frameworks or on a specific core banking system                 | M       | M           | Architecture tests, contract tests of the port                      | REQ-052, REQ-076, REQ-077  |

## 4. Test Levels

The strategy follows the test pyramid: most checks are fast and low-level; the top is thin.

| **Level**                    | **What is checked**                                                                                     | **Tools**                                             | **Where it runs**                            | **Share of tests**       |
|------------------------------|---------------------------------------------------------------------------------------------------------|-------------------------------------------------------|----------------------------------------------|--------------------------|
| L1 Unit                      | Domain rules, the state machine, validation, limits, money arithmetic, PIN and lock logic               | JUnit 5, AssertJ, Mockito                             | Every build                                  | About 40%                |
| L2 API                       | Endpoints, status codes, the error format, authorization, the rules from the SRS through HTTP           | RestAssured, JUnit 5                                  | Backend started with its database            | About 30%                |
| L3 Integration and data      | The backend with a real database and event stream; migrations; ledger invariants; concurrency; recovery | Testcontainers, JUnit 5, SQL checks                   | CI and local                                 | About 15%                |
| L4 Messaging                 | Outbox, publication, duplicates, ordering, dead-letter, core banking posting                            | Kafka client in tests, WireMock, Toxiproxy            | CI and local                                 | About 5%                 |
| L5 Contract and architecture | The core banking port against every adapter; the layer rules                                            | JUnit 5, ArchUnit                                     | Every build                                  | About 3%                 |
| L6 End-to-end                | The main scenario and the key failure scenarios on Android; the main scenario on iOS                    | Appium (Android: UiAutomator2, iOS: XCUITest), Allure | Emulator or device with the full environment | About 5%                 |
| L7 Manual                    | Exploratory sessions, usability, real devices, checks that are not worth automating                     | Written cases and charters                            | Real devices and emulators                   | Not counted in the share |

The shares are an orientation of the author; they are compared with the real numbers at each checkpoint.

### 4.1 Unit level

Unit tests cover the domain and application layers without a database, a network or a framework. Time is controlled by a replaceable clock (REQ-077). For money, tests use boundary values: 0, 1, the balance, the balance plus one, the limits, the largest 64-bit value.

### 4.2 API level

API tests are the main tool for business verification (TS-03). They start from a known state prepared by the test control interface, send requests as a real client would, and check: the status code, the body, the error code, and the effect in the data (balance, history, ledger) where the effect is part of the requirement. Every error code of the catalog (SRS Appendix B) has at least one test.

### 4.3 Integration and data level

These tests start the backend with PostgreSQL and Kafka in containers. They check what mocks cannot show: transactions, locks, unique constraints, the behaviour on a failure in the middle of processing (REQ-034, REQ-067), the recovery after a stop (REQ-026), parallel requests (REQ-040, REQ-041, REQ-043) and the database invariants INV-1 – INV-4 as SQL queries (ADR-002, ADR-004). Migrations are checked by starting from an empty database.

### 4.4 Messaging level

The tests check that an event is stored with the outcome and published at least once (REQ-048, REQ-049), that a duplicate delivery has no repeated effect (REQ-050), that a notification is created once (REQ-051), and that the posting to the core banking mock follows the failure modes: success, delay, error 500, timeout, duplicate response (REQ-052 – REQ-055).

### 4.5 Contract and architecture level

**Port contract tests.** One set of checks is written against the core banking port, in the language of the domain, and run against every adapter: the Colvir adapter (with the mock) and the in-memory fake. The checks include: a posting is accepted; the same transfer posted twice is recognised as one; a timeout gives the result UNKNOWN and not a rejection; a rejection carries a reason; an amount is passed without rounding. A future adapter for another core banking system (for example Thought Machine Vault) must pass the same set without changes in it.

**Architecture tests.** ArchUnit rules check that the domain does not depend on frameworks, persistence or messaging, that the application layer depends only on the domain, that there are no cyclic dependencies, and that the name of a specific core banking system appears only in the infrastructure layer (REQ-052, REQ-076, REQ-077).

### 4.6 End-to-end level

E2E tests are few, stable and deterministic. They prepare data through the API, work through the screens by the identifiers of the contract (REQ-061) and check the visible result and the final state through the API. The scenarios:

- the main scenario: sign in → PIN → dashboard → transfer → PIN confirmation → history;
- insufficient funds, wrong PIN and locked PIN;
- the pending state with the delay mode switched on, and the result after it;
- a network cut during the confirmation: the status is verified and no second transfer is created;
- a double tap on the confirmation button.

The same scenarios run on iOS as far as time allows (the main scenario first).

## 5. Test Types and Techniques

### 5.1 Types

| **Type**                    | **What it checks**                                                                              | **Main levels**   | **Requirements**                                                        |
|-----------------------------|-------------------------------------------------------------------------------------------------|-------------------|-------------------------------------------------------------------------|
| Functional                  | Behaviour described by the requirements, normal and alternative flows                           | L1, L2, L6        | All FR, BR                                                              |
| Negative and boundary       | Invalid input, limits, values at and around a boundary                                          | L1, L2            | REQ-009, REQ-012, REQ-015, REQ-016, REQ-045                             |
| State transition            | Allowed and forbidden transitions of a transfer (SRS Appendix C)                                | L1, L2, L3        | REQ-018 – REQ-021, REQ-027                                              |
| Data integrity              | Invariants INV-1 – INV-4, balance against the ledger, history against the ledger                | L3                | REQ-029 – REQ-036, REQ-047                                              |
| Idempotency and concurrency | Repeats, parallel identical and parallel competing requests                                     | L2, L3            | REQ-037 – REQ-043                                                       |
| Resilience                  | Behaviour under delays, crashes, restarts, timeouts and network faults                          | L3, L4, L6        | REQ-021, REQ-026, REQ-054 – REQ-055, REQ-059, REQ-067, REQ-068, REQ-075 |
| Security (basic)            | Authentication, lockouts, access to own data only, credentials not exposed, no secrets in logs  | L2, L3            | REQ-001 – REQ-007, REQ-070, REQ-072, REQ-073                            |
| Performance (light)         | Response time of key requests for one user; behaviour under a parallel burst                    | L2                | REQ-074, REQ-043                                                        |
| Contract                    | The port against every adapter                                                                  | L5                | REQ-052                                                                 |
| Architecture                | Layer rules and replaceability                                                                  | L5                | REQ-076, REQ-077                                                        |
| UI and usability            | Screens, states, messages, navigation, display of money                                         | L6, L7            | REQ-056 – REQ-063                                                       |
| Compatibility               | Android 10 on a device and on an emulator; iOS on a simulator and a device                      | L6, L7            | BRD BC-04, BA-02                                                        |
| Regression                  | Re-run of the existing set after changes                                                        | All               | All                                                                     |
| Test environment            | Reset, seed, failure modes, defect switches work and are not available outside the test profile | L2                | REQ-064 – REQ-069                                                       |

### 5.2 Test design techniques

- **Equivalence partitioning and boundary values:** amounts, limits, string lengths, page size, the number of wrong attempts.
- **Decision tables:** combinations of conditions, for example the result of a transfer creation by the balance, the limit, the recipient and the rate.
- **State transition testing:** every allowed transition of Appendix C and the forbidden ones.
- **Error guessing and fault injection:** known weak spots of financial systems: double submission, race, retry after timeout, crash between steps.
- **Invariant-based checks:** after any scenario the conditions INV-1 – INV-4 must hold, whatever the scenario did.
- **Exploratory testing** by charters.
- **Seeded defects:** the tests are checked by switching on known defects (REQ-069) and confirming that at least one test fails.

## 6. Test Environments

| **ID** | **Environment**          | **Composition**                                                                                                | **Purpose**                                                      |
|--------|--------------------------|----------------------------------------------------------------------------------------------------------------|------------------------------------------------------------------|
| ENV-01 | Local                    | One command (Docker Compose): backend, PostgreSQL, Kafka, Redis, core banking mock, Toxiproxy; test profile on | Development, API, integration and messaging tests, demonstration |
| ENV-02 | Local with observability | ENV-01 plus the observability profile (logs, metrics, event stream viewer)                                     | Diagnostics, analysis of failures                                |
| ENV-03 | CI                       | GitHub Actions; containers started by Testcontainers or Compose                                                | Automatic checks of every change                                 |
| ENV-04 | Android                  | An emulator and a real device with Android 10 (API 29)                                                         | E2E, manual tests                                                |
| ENV-05 | iOS                      | A simulator; a real iPhone 14 for a smoke check                                                                | E2E as far as time allows, manual tests                          |

Rules:

- The test interface (REQ-064) is available only in the test profile; a test checks that it is not available in the default profile.
- Images and tools must work on arm64 and amd64 (REQ-078).
- Time-dependent behaviour (expiry, recovery, key retention) is tested with a controlled clock and not by waiting.
- Network faults are produced by the fault proxy (REQ-068) and not by switching off the machine's network.

## 7. Test Data Management

- Every test creates its own customers and accounts through the seed interface (REQ-066) with unique phone numbers. Tests do not share data and can run in parallel.
- The environment is reset once at the start of a suite and not between tests; tests that need an empty system say so explicitly.
- Opening balances are created through the ledger as journal entries of the kind OPENING_BALANCE from SYSTEM_FUNDING_KZT (REQ-033); they are not transfers. This way the invariants can be checked over all data.
- Amounts in tests are given in minor units; a helper makes the amount readable in the code.
- The tests of limits and rates use the values of the parameters P-01 – P-15 read from a single test configuration and not copied into the tests.
- Passwords and PINs used in tests are fictitious and are not reused anywhere else.
- Data of failed runs is kept for diagnosis until the next reset.

## 8. Test Automation Strategy

### 8.1 Structure

The automation is a separate Maven project with the modules:

| **Module**   | **Content**                                                                                                                 |
|--------------|-----------------------------------------------------------------------------------------------------------------------------|
| common       | Test configuration, test control client, data builders, the invariant check, clock helpers, assertions for money and errors |
| api-tests    | L2 tests; L5 port contract tests                                                                                            |
| db-tests     | L3 and L4 tests with containers; invariant queries                                                                          |
| mobile-tests | Appium sessions, screen objects, the identifier contract                                                                    |
| e2e          | L6 scenarios that combine mobile-tests with common                                                                          |

### 8.2 Conventions

- **Naming.** The name of a test states the behaviour, not the method: `rejectsTransferWhenAmountExceedsBalance`.
- **Traceability.** Every test carries an annotation with the requirement and the criterion (for example REQ-023, AC-2) and the test case identifier. The annotations appear in the report.
- **Tags.** `smoke`, `regression`, `concurrency`, `resilience`, `security`, `performance`, `contract`, `e2e`. The tags select what runs in each cycle.
- **No fixed waits.** Waiting is done by polling a condition with a timeout. A fixed pause is a defect of the test.
- **Screen objects.** The mobile tests find elements only through the identifier contract; locators are kept in one place.
- **Assertions.** A test checks the observable result. For money it checks the balance and the ledger, not only the status code.
- **The global invariant check.** After every suite the consistency check (REQ-036) runs; a violation fails the suite, whichever test caused it.
- **Independence.** A test can run alone and in any order.

### 8.3 Stability rules

- A test is flaky if it gives different results on the same code and data. A flaky test is moved to quarantine (tag `quarantine`) within one working day, a defect is registered, and the test is excluded from the gate until fixed.
- The automatic repeat of a failed test is not used for API and integration tests. For E2E tests one repeat is allowed; a test that passed on the repeat is marked in the report.
- The main E2E scenario must pass 10 consecutive runs before a release (BRD, section 5).
- Concurrency tests run with a fixed number of parallel requests and are repeated several times in the full cycle, because a race may not show in one run.

### 8.4 Execution and reports

- On every change CI builds the project and runs L1, L5 and the tests tagged `smoke`. The full set of L2 – L4 runs on a merge request and every night; E2E runs on demand and before a release.
- The reports are produced with Allure: results by requirement, by tag and by level; history; attachments (requests and responses, logs, screenshots, the event dump).
- A failed test publishes the data needed to repeat it: the request, the response, the correlation identifier (REQ-070) and the relevant logs.

## 9. Manual Testing Strategy

### 9.1 Purpose

Manual testing complements the automation. It is used where a person finds more than a script:

- exploratory sessions on the behaviour that nobody described;
- usability, readability of messages, accessibility, layout on different screens;
- behaviour on real devices: gestures, keyboard, rotation, switching applications during a transfer, interruptions;
- checks that are not worth automating (a one-time or visual check);
- the first run of a new feature, before it is automated.

Manual cases never replace the automated tests of the High-priority requirements (BRD, section 5); they supplement them.

### 9.2 Test case format

Test cases are stored in the repository as text files in the folder `project-docs/test-cases/`. The folder contains:

| **Path**                              | **Content**                                                           |
|---------------------------------------|-----------------------------------------------------------------------|
| `project-docs/test-cases/README.md`   | The format, the identifier scheme, the way to move the cases to a TMS |
| `project-docs/test-cases/cases/*.csv` | Test cases, one file per area; the main store                         |
| `project-docs/test-cases/cases/*.md`  | Optional: long cases with explanations and images                     |
| `project-docs/test-cases/charters/`   | Exploratory charters and the notes of the sessions                    |
| `project-docs/test-cases/checklists/` | Smoke and release checklists                                          |
| `project-docs/test-cases/templates/`  | The templates of a case, a charter and a session note                 |

Columns of the CSV file (UTF-8, comma-separated, text in double quotes, steps separated by a line break):

| **Column**    | **Meaning**                                                                                            |
|---------------|--------------------------------------------------------------------------------------------------------|
| id            | TC-AREA-NNN, for example TC-TRF-014                                                                    |
| title         | A short statement of what is checked                                                                   |
| requirement   | REQ identifiers, separated by semicolons                                                               |
| criteria      | The acceptance criteria covered, for example AC-2;AC-3                                                 |
| level         | L1 – L7                                                                                                |
| type          | Functional, Negative, Boundary, State, Integrity, Concurrency, Resilience, Security, UI, Compatibility |
| priority      | High, Medium, Low (follows the priority of the requirement)                                            |
| automation    | Automated, Candidate, Manual only                                                                      |
| automated_as  | The name of the automated test, if any                                                                 |
| preconditions | The state before the test                                                                              |
| test_data     | The data used                                                                                          |
| steps         | Numbered steps                                                                                         |
| expected      | The expected result for the steps                                                                      |
| environment   | ENV identifiers, for example ENV-01;ENV-04                                                             |
| status        | Draft, Ready, Obsolete                                                                                 |

Identifier areas: AUTH, ACC, TRF, LED, IDM, HIS, EVT, UI, TCA (test control), NFR. The same identifier is written in the annotation of the automated test, so that a case and its automation are linked in both directions.

### 9.3 Moving test cases to a TMS

The CSV columns are chosen so that the cases can be imported into a test management system without rework. The mapping is described in the README of the folder:

| **Column**      | **TestRail**                       | **Allure TestOps**                                   | **Xray (Jira)**     |
|-----------------|------------------------------------|------------------------------------------------------|---------------------|
| id              | Reference (custom field)           | The annotation with the case id of an automated test | Test summary prefix |
| title           | Title                              | Name                                                 | Summary             |
| requirement     | References                         | Requirement link                                     | Linked requirement  |
| level, type     | Type (custom fields)               | Tags                                                 | Labels              |
| priority        | Priority                           | Priority                                             | Priority            |
| steps, expected | Steps (separated), Expected Result | Scenario steps                                       | Steps to reproduce  |
| automation      | Automation Type                    | Automated flag                                       | Test type           |

Automated tests reach Allure TestOps through the annotations and the Allure results, and manual cases through the import of the CSV.

### 9.4 Exploratory testing

Sessions are planned with charters: one sentence of the mission, a time box of 30 – 60 minutes, the areas and the risks to look at, and the notes after the session (what was done, what was found, questions, new cases). The charters are listed in the Test Plan. Defects found in sessions are registered in the same way as any other defect.

### 9.5 Device matrix and smoke checklist

The devices are listed in the Test Plan. A short smoke checklist (about 10 checks, no more than 15 minutes) is run on a real device before every demonstration.

## 10. Defect Management

### 10.1 Records

Every defect is a file `project-docs/defects/BUG-NNN.md` with the fields: identifier, title, the requirement and criterion violated, the environment and the version, steps to reproduce, actual result, expected result, severity, priority, status, evidence (correlation identifier, logs, screenshot), the test that found it and the test that guards against its return.

### 10.2 Severity and priority

| **Severity**   | **Meaning**                                                                       | **Example**                                                 |
|----------------|-----------------------------------------------------------------------------------|-------------------------------------------------------------|
| Blocker        | The system cannot be used or tested further                                       | The backend does not start                                  |
| Critical       | Money or data is wrongly moved, lost or exposed; an invariant is violated         | A duplicate transfer; a negative balance; a PIN is returned |
| Major          | A required function does not work or works wrongly, with no acceptable workaround | A wrong error code; the history skips an item               |
| Minor          | A function works with a small deviation or a workaround exists                    | A wrong text; a wrong sort of equal items                   |
| Trivial        | A cosmetic defect                                                                 | Alignment of a label                                        |

Priority (High, Medium, Low) is set separately from severity: a Critical defect is normally High; a Minor defect that spoils the demonstration may be High.

### 10.3 Life cycle

New → Opened → Confirmed → In progress → Fixed → Verified → Closed. Other outcomes: Rejected (not a defect), Duplicate, Deferred (with the reason and the decision of the author). A defect is closed only after a test that reproduced it passes and has been added to the regression set.

### 10.4 Defects of the product and of the tests

A defect in a test (a flaky or wrong test) is registered with the label `test-defect`. Defects found by the seeded-defect switches are not registered as product defects; they are recorded in the table of REQ-069.

## 11. Quality Gates

| **Gate**      | **Condition**                                                                                                   |
|---------------|-----------------------------------------------------------------------------------------------------------------|
| Merge request | The build passes; L1 and L5 pass; smoke tests pass; no new Blocker or Critical defect                           |
| Sprint end    | The tests planned for the sprint are written and pass; the invariant check is clean; new defects are registered |
| Release       | The exit criteria of the Test Plan are met                                                                      |

The detailed entry, exit and suspension criteria are in the Test Plan.

## 12. Traceability, Metrics and Reporting

The chain is: business goal (BG) → business requirement (BR) → user requirement (UR) → software requirement (REQ) with acceptance criteria (AC) → test case (TC) and automated test → defect (BUG). The links are kept in the documents (the Source fields), in the test annotations and in the defect records. A script builds the traceability matrix «requirement ↔ test ↔ defect» from them and shows the requirements without tests.

| **ID**   | **Metric**                                                                           | **Target**                            |
|----------|--------------------------------------------------------------------------------------|---------------------------------------|
| MT-01    | High-priority requirements with at least one automated test                          | 100%                                  |
| MT-02    | Requirements with at least one test of any kind                                      | 100% for High and Medium              |
| MT-03    | Pass rate of automated tests in CI                                                   | 100% outside quarantine               |
| MT-04    | Violations of the invariants after a test run                                        | 0                                     |
| MT-05    | Open Blocker and Critical defects at a release                                       | 0                                     |
| MT-06    | Stability of the main E2E scenario                                                   | 10 consecutive runs without a failure |
| MT-07    | Tests in quarantine                                                                  | Not more than 3 at a release          |
| MT-08    | Seeded defects detected                                                              | 3 of 3 (REQ-069)                      |
| MT-09    | Code coverage of the domain and application layers (a supporting figure, not a goal) | At least 80% of lines                 |

A test report is published after every CI run. A summary report is written at every checkpoint and at the release (see the Test Plan).

## 13. Non-Functional Testing

- **Performance.** For one user, 100 sequential requests of each kind (sign-in, accounts, history, transfer creation) are measured and the 95th percentile is compared with 1 second (REQ-074). A parallel burst (REQ-043) checks that contention gives no server errors. Large-scale load testing is out of scope.
- **Security.** Checks at API level: access without a token, with an expired and a tampered token; access to another customer's data (REQ-007); lockouts (REQ-002, REQ-006); no passwords, PINs, tokens or hashes in responses, events and logs (REQ-070, REQ-072); plain HTTP refused outside the local environment (REQ-073). A review of the traffic of the mobile application with a proxy tool is part of the manual testing.
- **Reliability.** Restart tests (REQ-075), recovery (REQ-026), event publication after a break (REQ-049).
- **Usability and accessibility (manual).** Understandable messages, the money sign not replaced by the colour (REQ-062), labels of controls for screen readers, text size.

## 14. Roles and Responsibilities

| **Role**      | **Responsibility**                                                                                                 |
|---------------|--------------------------------------------------------------------------------------------------------------------|
| QA Engineer   | Strategy, plan, test design, automation, manual and exploratory testing, defect management, reports                |
| Developer     | Unit tests of the code, fixes of defects, support of the test control interface                                    |
| UI contractor | The screens according to the UI package; the identifiers of the contract; fixes of the defects found in acceptance |
| Reviewer      | Reads the documents, the reports and the repository                                                                |

**Acceptance of the contractor's work.** The screens are accepted by a checklist: every identifier of the contract is found on both platforms (REQ-061); every state of REQ-058 can be reached; the main scenario passes; the defects found are registered with the label `ui-contractor`.

## 15. Assumptions and Limitations

- The shares of the levels, the thresholds of the metrics and the rating of the risks are proposed by the author.
- Real devices and a Mac are required for iOS; the amount of iOS automation depends on the time left after Android (BRD, risk BRK-01).
- The core banking system is a mock; the tests prove the behaviour of our system against the mock and the port contract, not against the real Colvir.
- The tools are those of BRD constraint BC-04; replacing a tool does not change the strategy.
