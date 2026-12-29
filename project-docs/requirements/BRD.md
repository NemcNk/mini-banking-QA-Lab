# Business Requirements Document (BRD)

**Mini Banking QA Lab**

| **Field**         | **Value**                                                                                       |
|-------------------|-------------------------------------------------------------------------------------------------|
| Version           | 1.0                                                                                             |
| Date              | 2026-12-28                                                                                      |
| Status            | Approved                                                                                        |
| Project type      | QA Pet Project                                                                                  |
| Domain            | Banking / Software Quality Assurance                                                            |
| Application type  | Mobile banking (Android, iOS) with a REST backend                                               |
| Target platforms  | Android 10+ (API 29), iOS (Simulator, smoke check on iPhone 14); backend in containers (Docker) |
| Related documents | URD (user requirements), SRS (software requirements), ADR-001, ADR-002                          |

## 1. Business Context

Mini Banking QA Lab is an educational and demonstration (pet) project. It is a small mobile bank for retail customers: sign-in with a PIN, accounts and balance, money transfers between accounts and a transaction history. The product is a testable system on which practical software quality assurance skills are demonstrated.

The system has clearly separated parts: mobile clients (Android, iOS), a backend that owns all banking rules, a database, an event stream, a simulated core banking system (Colvir) and an independent QA automation project. The parts have defined responsibilities and can be tested independently, at several levels: API, database, messaging and mobile end-to-end.

The main value of the project is not the banking functionality itself but the demonstration of a complete quality assurance process for a financial product: requirement analysis before coding (shift-left), test design, test automation, verification of financial integrity (ledger, atomicity, idempotency, concurrency, consistency), reproducible failure scenarios, defect tracking and documentation of results.

## 2. Stakeholders

| **ID**   | **Stakeholder**     | **Interest**                                                        |
|----------|---------------------|---------------------------------------------------------------------|
| SH-01    | QA Engineer         | Demonstrating QA competences; maintaining the project               |
| SH-02    | Reviewer / QA Lead  | Assessing the quality of QA processes, automation and documentation |
| SH-03    | Customer (end user) | Correct, understandable and safe handling of money                  |
| SH-04    | Developer           | A clear architecture and fast feedback on changes                   |

## 3. Business Goals

| **ID**   | **Goal**                                                                                              | **Achievement indicator**                    |
|----------|-------------------------------------------------------------------------------------------------------|----------------------------------------------|
| BG-01    | Demonstrate QA skills at every level: API, database, messaging, mobile; functional and non-functional | Success criteria SC-01, SC-02, SC-05 are met |
| BG-02    | Guarantee correctness of money movements: no lost, duplicated or invented money                       | Success criteria SC-01, SC-03, SC-06 are met |
| BG-03    | Demonstrate a traceable shift-left QA process from requirement to test to defect                      | Success criteria SC-04, SC-07 are met        |
| BG-04    | Provide a reproducible, automated quality environment: CI, reports, diagnostics                       | Success criteria SC-02, SC-08 are met        |
| BG-05    | Show a credible development path from the MVP to a fuller mobile bank (cards, POS payments)           | Success criterion SC-09 is met               |

## 4. Business Requirements

Every requirement is stated independently of tools; the list of tools is given in section 8 as a constraint. Priority: High — without it the project goals are not achieved; Medium — significantly increases value; Low — desirable.

**BR-01. Working banking MVP**

- Goal: BG-01, BG-02. Priority: High.
- Requirement: the project shall include a mobile banking application with four screens: sign-in with PIN, dashboard with balance, money transfer with PIN confirmation, and transaction history.
- Acceptance criteria: the full scenario «sign in → dashboard → transfer → PIN confirmation → history» can be completed on Android; the behaviour is described in the SRS and confirmed by automated checks.

**BR-02. Server-side enforcement of banking rules**

- Goal: BG-02. Priority: High.
- Requirement: all banking rules (available funds, limits, PIN correctness, permitted state changes) shall be checked and guaranteed by the backend, independently of the client channel (Android, iOS, Web or a direct API call). Clients shall contain no banking business logic.
- Acceptance criteria: a request that violates a rule is rejected by the backend when it is sent directly to the API, bypassing any client; the clients validate only the format of the input.

**BR-03. Financial integrity**

- Goal: BG-02. Priority: High.
- Requirement: the system shall guarantee five principles of financial integrity: (1) a ledger as the source of information about money movement; (2) atomic transactions; (3) idempotency of repeated requests; (4) correctness under concurrent operations; (5) consistency of balance, ledger entries, history and API responses.
- Acceptance criteria: for each principle there are automated checks; after any test run the invariants INV-1 – INV-4 of the SRS (Appendix A) hold.

**BR-04. Modular architecture**

- Goal: BG-01, BG-05. Priority: High.
- Requirement: the project shall be divided into independent parts: backend, mobile client with shared logic, QA automation, infrastructure and documentation. Business logic shall be separated from the user interface, and the domain model from infrastructure.
- Acceptance criteria: each part is built and run separately; the replacement of a client does not require changes in the backend; layer boundaries of the backend are verified by automated architecture checks.

**BR-05. Testability and test control**

- Goal: BG-01, BG-04. Priority: High.
- Requirement: the system shall provide, in the test environment only, means to prepare deterministic test data, to reset the environment and to switch failure modes.
- Acceptance criteria: an automated test can bring the system to a known state without manual actions; the means are not available outside the test environment.

**BR-06. Multi-level test automation**

- Goal: BG-01. Priority: High.
- Requirement: the project shall contain automated tests of the following kinds: unit, API, integration (with real database and messaging in containers), database checks of invariants, messaging checks and mobile end-to-end.
- Acceptance criteria: tests of every kind are present in the repository and run automatically; the execution results are available as a report.

**BR-07. Core banking integration through a replaceable adapter**

- Goal: BG-01, BG-05. Priority: Medium.
- Requirement: the integration with the core banking system (Colvir) shall be isolated behind an abstraction, and the core banking system shall be simulated by a controllable mock with failure modes.
- Acceptance criteria: the mock can be switched into the modes success, delay, error and duplicate response; replacing the mock with another implementation does not change the transfer logic.

**BR-08. Reliable event delivery**

- Goal: BG-02. Priority: High.
- Requirement: completed money operations shall be reliably published as events for other systems (notifications, core banking): no event is lost and a repeated delivery does not repeat the effect.
- Acceptance criteria: an event is stored together with the operation; after a restart or a consumer failure the delivery continues; a duplicate event does not create a second notification or posting.

**BR-09. Resilience to failures and unknown results**

- Goal: BG-01, BG-02. Priority: High.
- Requirement: the system and the clients shall behave correctly on a repeated request, a double tap, backend failure, network loss, timeout and unavailability of the core banking system; an unknown result shall never be treated as a failure and never lead to a second operation.
- Acceptance criteria: each of the listed situations has a reproducible automated scenario with a defined expected outcome.

**BR-10. Requirements traceability and documentation**

- Goal: BG-03. Priority: High.
- Requirement: the project documentation shall make it possible to trace the link «business goal → user requirement → software requirement → test → defect»; architectural decisions shall be recorded.
- Acceptance criteria: every URD requirement references its source in the BRD; every SRS requirement references its source in the URD and has acceptance criteria; architectural decisions are recorded as ADR; a summary traceability matrix (requirement ↔ test ↔ defect) is issued as a separate document.

**BR-11. Automated checks and reports in CI**

- Goal: BG-04. Priority: Medium.
- Requirement: quality checks shall run automatically when source code changes, as part of a continuous integration (CI) process, and their results shall be published.
- Acceptance criteria: on every change the build and the automated tests run; a test report is published.

**BR-12. Observability and diagnostics**

- Goal: BG-04. Priority: Low.
- Requirement: the system shall provide structured logs, basic metrics and the means to inspect the event stream, so that failures can be diagnosed.
- Acceptance criteria: a request can be traced in the logs by an identifier; the state of the event stream and of the key metrics can be viewed.

**BR-13. Documented development roadmap**

- Goal: BG-05. Priority: Low.
- Requirement: the planned development (cards, POS payments, specialist channel, platform) shall be documented together with the architectural decisions that prepare it.
- Acceptance criteria: the repository description contains a roadmap with phases, scope and the foundations already laid in the MVP.

## 5. Quality Objectives

| **Indicator**                                  | **Target value**                                                                               | **Link**     |
|------------------------------------------------|------------------------------------------------------------------------------------------------|--------------|
| Financial invariants INV-1 – INV-4             | Hold after every automated test run                                                            | BR-03        |
| Concurrent transfers from one account          | 0 negative balances and 0 lost updates in the concurrency test (at least 20 parallel requests) | BR-03        |
| Repeated request with the same idempotency key | Exactly 1 transfer and 1 pair of ledger entries                                                | BR-03, BR-09 |
| Requirements covered by tests                  | 100% of High-priority SRS requirements have at least one automated test                        | BR-10        |
| Automated test success                         | 100% of tests pass in CI                                                                       | BR-06, BR-11 |
| End-to-end scenario on Android                 | The main scenario passes stably in 10 consecutive runs                                         | BR-01, BR-06 |
| Open Blocker and Critical defects at release   | 0                                                                                              | BR-10        |

The thresholds are proposed by the author of the document and change only together with an update of this document.

## 6. Project Scope

**In Scope:**

- Mobile banking MVP: four screens on Android; the same flow on iOS as far as time allows.
- Backend with authentication, PIN, accounts, transfers, ledger, transaction history.
- Idempotency, concurrency control and the transfer state machine.
- Event delivery through an outbox and a message broker; notifications (simulated).
- Core banking integration through an adapter and a Colvir mock.
- Test Control API, failure injection and network fault simulation.
- API, integration, database, messaging and mobile end-to-end tests; test reports.
- Documentation: BRD, URD, SRS, ADR, test strategy, test cases, defect records.

**Out of Scope:**

- A production banking product and real money.
- A real Colvir integration and real card networks.
- Customer identification and anti-money-laundering procedures (KYC / AML).
- Multi-currency transfers and currency conversion.
- Real push, SMS or e-mail delivery.
- A Web client (planned; the folder holds only a description).
- Deployment to a production container platform (described as a design only).

**Planned development (roadmap, not part of the current delivery):**

| **Phase**  | **Content**                                                                                                                   |
|------------|-------------------------------------------------------------------------------------------------------------------------------|
| Phase 2    | Cards: issue, activation, blocking, reissue, limits                                                                           |
| Phase 3    | POS and e-commerce payments: authorization, capture, clearing, settlement, refund; card network simulator                     |
| Phase 4    | Bank specialist channel: Web client, business processes (Camunda), cross-browser testing                                      |
| Phase 5    | Platform: deployment to a container platform (OKD), performance, contract and security testing, real core banking integration |

## 7. Business Success Criteria

| **ID**   | **Criterion**                                                                                                                      | **Goals**    | **Requirements**    |
|----------|------------------------------------------------------------------------------------------------------------------------------------|--------------|---------------------|
| SC-01    | The main scenario «sign in → dashboard → transfer → PIN confirmation → history» completes without errors on Android                | BG-01, BG-02 | BR-01, BR-02        |
| SC-02    | All automated tests (unit, API, integration, database, messaging, mobile end-to-end) pass                                          | BG-01, BG-04 | BR-06, BR-11        |
| SC-03    | The financial invariants hold after every test run, including the concurrency and repeated-request tests                           | BG-02        | BR-03               |
| SC-04    | Every High-priority SRS requirement has a source, acceptance criteria and at least one test                                        | BG-03        | BR-10               |
| SC-05    | The failure scenarios (repeat, double tap, backend failure, network loss, timeout, core banking failure) are reproducible and pass | BG-01        | BR-05, BR-07, BR-09 |
| SC-06    | A duplicate event or a repeated delivery does not repeat the effect; no event is lost after a restart                              | BG-02        | BR-08               |
| SC-07    | The BRD, URD, SRS, ADR and defect records are available in the repository                                                          | BG-03        | BR-10               |
| SC-08    | Quality checks run automatically on every change and the reports are published                                                     | BG-04        | BR-11, BR-12        |
| SC-09    | The roadmap and the foundations for cards and POS payments are described in the repository                                         | BG-05        | BR-13               |

## 8. Constraints, Assumptions and Risks

**Constraints**

| **ID**   | **Constraint**                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     |
|----------|----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| BC-01    | The project is carried out individually as a QA Pet Project; its goal is to demonstrate QA competences.                                                                                                                                                                                                                                                                                                                                                                                            |
| BC-02    | The planned duration of the current delivery is 20 days.                                                                                                                                                                                                                                                                                                                                                                                                                                           |
| BC-03    | All data is fictitious; no real customer data or real money is used.                                                                                                                                                                                                                                                                                                                                                                                                                               |
| BC-04    | Technologies and tools: backend — Java, Spring Boot, Maven; database — PostgreSQL with Flyway migrations; event stream — Kafka; cache — Redis; core banking simulation — WireMock; network faults — Toxiproxy; mobile — Kotlin Multiplatform shared module, Jetpack Compose (Android), SwiftUI (iOS), Gradle; tests — JUnit, RestAssured, Testcontainers, Appium; reports — Allure; environment — Docker Compose; CI — GitHub Actions. Replacing a tool does not change the business requirements. |
| BC-05    | The user interface of the mobile applications may be developed by an external contractor under the UI package of the project; the rules of the UI package are binding.                                                                                                                                                                                                                                                                                                                             |

**Assumptions**

| **ID**   | **Assumption**                                                                                                |
|----------|---------------------------------------------------------------------------------------------------------------|
| BA-01    | The core banking system Colvir is simulated by a mock; the real contract of the integration is not available. |
| BA-02    | iOS is verified on the Simulator; a physical iPhone is used for a smoke check and demonstration only.         |
| BA-03    | The MVP works with one currency, which comes from the backend.                                                |
| BA-04    | Notifications are simulated: a notification record is created, no external channel is used.                   |
| BA-05    | Readers of the documentation (Reviewer) have access to the project repository.                                |

**Risks**

| **ID**   | **Risk**                                                            | **Mitigation**                                                                                         |
|----------|---------------------------------------------------------------------|--------------------------------------------------------------------------------------------------------|
| BRK-01   | The iOS toolchain consumes the time planned for tests               | Time-box the iOS setup to 1–2 days; if it fails, keep Android-first and describe iOS as the next step  |
| BRK-02   | The UI contractor delivers late                                     | Android screens are prepared in-house as a fallback; the backend and API tests do not depend on the UI |
| BRK-03   | Scope grows towards cards and POS payments before the MVP is stable | Cards and POS stay in the roadmap; the cut order is fixed: Camunda → Web → observability → iOS         |
| BRK-04   | Unstable (flaky) end-to-end tests                                   | Deterministic test data through the Test Control API; business checks are done at the API level        |
| BRK-05   | Documentation and code diverge as the project evolves               | Update requirements together with code; issue the traceability matrix; record decisions as ADR         |

## 9. Traceability

| **Goal**   | **Business requirements**                | **Success criteria**  |
|------------|------------------------------------------|-----------------------|
| BG-01      | BR-01, BR-04, BR-05, BR-06, BR-07, BR-09 | SC-01, SC-02, SC-05   |
| BG-02      | BR-01, BR-02, BR-03, BR-08, BR-09        | SC-01, SC-03, SC-06   |
| BG-03      | BR-10                                    | SC-04, SC-07          |
| BG-04      | BR-05, BR-11, BR-12                      | SC-02, SC-08          |
| BG-05      | BR-04, BR-07, BR-13                      | SC-09                 |

Business requirements are elaborated in the URD (the «Source» field of every user requirement). The summary traceability matrix «requirement ↔ test ↔ defect» is issued as a separate document.
