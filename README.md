# Mini Banking QA Lab

A small mobile bank built as a **testable system**: its purpose is to demonstrate a complete quality assurance process for a financial product, from requirements to automated tests, failure scenarios and reports.

> **Status: work in progress.** The project is built in 20 days (29 Dec 2026 – 17 Jan 2027). All data is fictitious; no real money or customer data is used.

## What this project demonstrates

| Competence                                          | Where to look                                                                                                  |
|-----------------------------------------------------|----------------------------------------------------------------------------------------------------------------|
| Requirements analysis, shift-left (BRD → URD → SRS) | [`project-docs/requirements`](project-docs/requirements)                                                       |
| Architectural decisions (ADR)                       | [`project-docs/adr`](project-docs/adr)                                                                         |
| Test strategy and test plan, risk-based testing     | [`project-docs/test-strategy`](project-docs/test-strategy), [`project-docs/test-plan`](project-docs/test-plan) |
| Design architecture                                 | [`project-docs/architecture`](project-docs/architecture/architecture.md)                                       |

## The product

A customer signs in with a phone number and a password, enters a PIN, sees the balance and the latest operations, transfers money to another customer (confirmed with the PIN) and views the history. Four screens: sign-in with PIN, dashboard, money transfer, transaction history.

**All banking rules are enforced by the backend.** The mobile clients only check the format of the input. A request that breaks a rule is rejected the same way whether it comes from the app or directly from the API.

### What makes it interesting to test

- **Ledger.** Every transfer is two immutable entries (DEBIT and CREDIT). The balance must always equal the sum of the entries ([ADR-002](project-docs/adr), [ADR-004](project-docs/adr)).
- **Visible pending state.** A confirmed transfer is committed as `PENDING` before the money is processed. If the service dies in between, a recovery process completes the transfer exactly once ([ADR-001](project-docs/adr)).
- **Idempotency.** A repeated or concurrent request with the same `Idempotency-Key` never creates a second transfer; the database decides, not the cache ([ADR-003](project-docs/adr)).
- **Reliable events.** The outcome is stored together with an outbox event and published to Kafka at least once; consumers process duplicates once.
- **Replaceable core banking.** The core banking system (Colvir) is simulated behind a port; the domain does not know it. A second, in-memory adapter and a shared contract test suite prove that the implementation can be replaced.
- **Unknown result is not a failure.** After a timeout or a cut connection the client verifies the status and never creates a second transfer.

Repository layout:

```text
backend/          Java + Spring Boot, Maven modules: domain, application, infrastructure, api
mobile/           Kotlin Multiplatform shared module, Android (Compose), iOS (SwiftUI)
web/              Reserved for the future specialist channel (description only)
qa-automation/    Maven: common, api-tests, db-tests, mobile-tests, e2e
infrastructure/   Docker Compose (profiles), Toxiproxy, WireMock, observability, Kubernetes manifests
project-docs/     Requirements, ADR, test strategy and plan, test cases, defects, reports, API contract
```

## Quick start

Requirements: Docker with Compose, JDK 21, Make. Works on Apple Silicon (arm64) and amd64.

```bash
make up          # start the base environment: backend, PostgreSQL, Kafka, Redis, Colvir mock, Toxiproxy
make test        # unit, contract, architecture and API tests
make test-all    # everything except mobile end-to-end tests
make down        # stop and remove the environment
make help        # list all targets
```

Optional profiles:

```bash
make up-observability   # adds Kafka UI, metrics and dashboards
```

The Test Control API (`/test/*`: reset, seed, failure modes, consistency check) exists **only** in the `qa` profile of the backend and answers 404 otherwise.

## Tests

| Level                        | What it checks                                                 | Where                     | Command                 |
|------------------------------|----------------------------------------------------------------|---------------------------|-------------------------|
| L1 Unit                      | Domain rules, state machine, money arithmetic                  | `backend/*/src/test`      | `make test-unit`        |
| L2 API                       | Endpoints, error codes, authorization, rules from the SRS      | `qa-automation/api-tests` | `make test-api`         |
| L3 Integration and data      | Real database and Kafka, concurrency, recovery, SQL invariants | `qa-automation/db-tests`  | `make test-integration` |
| L4 Messaging                 | Outbox, duplicates, core banking failure modes                 | `qa-automation/db-tests`  | `make test-messaging`   |
| L5 Contract and architecture | Core banking port against every adapter; layer rules           | `backend`                 | `make test-contract`    |
| L6 End-to-end                | Main scenario and key failures through the app                 | `qa-automation/e2e`       | `make test-e2e`         |
| L7 Manual                    | Exploratory sessions, usability, real devices                  | `project-docs/test-cases` | see the checklists      |

Every test carries the requirement and acceptance criterion it checks (for example `REQ-023`, `AC-2`). After every run a **consistency check** verifies the ledger invariants INV-1 – INV-4 over all data; a violation fails the run.

Reports are produced with Allure: results by requirement, level and tag. The latest report is published from CI (link in the badges at the top once the pipeline is set up).

### Seeded defects

The test environment can switch on three known defects (idempotency check off, account lock off, final funds check off). Each one must be caught by at least one test — a way to prove that the tests are able to fail. See `project-docs` for the table of defects and the tests that detect them.

## Manual test cases and test management systems

Manual test cases are plain files in [`project-docs/test-cases`](project-docs/test-cases): CSV (one file per area) plus Markdown for long cases, exploratory charters and checklists. The columns are chosen so that the cases move to a test management system without rework:

| CSV column          | TestRail               | Allure TestOps                          | Xray (Jira)        |
|---------------------|------------------------|-----------------------------------------|--------------------|
| `id`                | Reference              | case id annotation of an automated test | summary prefix     |
| `title`             | Title                  | Name                                    | Summary            |
| `requirement`       | References             | requirement link                        | linked requirement |
| `level`, `type`     | custom fields          | tags                                    | labels             |
| `priority`          | Priority               | Priority                                | Priority           |
| `steps`, `expected` | Steps, Expected Result | scenario steps                          | Steps to reproduce |
| `automation`        | Automation Type        | automated flag                          | test type          |

Import steps for each system are in [`project-docs/test-cases/README.md`](project-docs/test-cases/README.md).

## Documentation

| Document                 | Content                                                                                         |
|--------------------------|-------------------------------------------------------------------------------------------------|
| BRD                      | Business goals, scope, success criteria                                                         |
| URD                      | User requirements by user group                                                                 |
| SRS                      | 78 software requirements with acceptance criteria, invariants, error catalog, state transitions |
| ADR-001                  | Committing `PENDING` before processing                                                          |
| ADR-002                  | Sign convention of ledger entries                                                               |
| ADR-003                  | Idempotency state in the database, Redis is secondary                                           |
| ADR-004                  | Materialized balance reconciled with the ledger                                                 |
| Test Strategy, Test Plan | Levels, types, tools, schedule, criteria                                                        |
| API contract             | `project-docs/api/openapi.yaml`                                                                 |

## Roadmap

| Phase               | Content                                                                                                       |
|---------------------|---------------------------------------------------------------------------------------------------------------|
| 1 (this repository) | Mobile banking MVP, ledger, idempotency, events, core banking mock, multi-level test automation               |
| 2 (in future)       | Cards: issue, activation, blocking, reissue, limits                                                           |
| 3 (in future)       | POS and e-commerce payments: authorization, capture, clearing, settlement, refund; card network simulator     |
| 4 (in future)       | Specialist channel: Web client, business processes (Camunda), cross-browser testing                           |
| 5 (in future)       | Platform: container platform (OKD), performance, contract and security testing, real core banking integration |

The MVP already contains the foundations for these phases: the transfer state machine is extensible, the core banking system sits behind a port, the ledger is the source of information about money.
