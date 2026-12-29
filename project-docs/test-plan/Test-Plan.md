# Test Plan

**Mini Banking QA Lab**

| **Field**          | **Value**                                                    |
|--------------------|--------------------------------------------------------------|
| Version            | 1.0                                                          |
| Date               | 2026-12-28                                                   |
| Status             | Approved                                                     |
| Product            | Mini Banking QA Lab (mobile banking MVP with a REST backend) |
| Test object        | Release 1.0 (the delivery of 29 Dec 2026 – 17 Jan 2027)      |
| Upstream documents | BRD, URD, SRS, Test Strategy                                 |
| Related documents  | ADR-001 – ADR-004                                            |

## 1. Introduction

### 1.1 Purpose

A test plan says what is tested in this delivery, when, by whom, in which environment and when testing is considered complete. The general approach is in the Test Strategy; this document applies it to Release 1.0 and gives the scope, the schedule, the volumes and the criteria.

### 1.2 References

- SRS version 1.0: requirements REQ-001 – REQ-078, invariants INV-1 – INV-4, parameters P-01 – P-15.
- Test Strategy version 1.0: levels L1 – L7, principles TS-01 – TS-11, risks RSK-01 – RSK-10, metrics MT-01 – MT-09, environments ENV-01 – ENV-05.
- BRD, section 5 (quality objectives) and section 7 (success criteria).

## 2. Test Items and Scope

### 2.1 Items under test

| **Epic**   | **Name**                                  | **Requirements**   | **Main levels**    | **Main risks**   |
|------------|-------------------------------------------|--------------------|--------------------|------------------|
| EPIC-01    | Authentication and PIN                    | REQ-001 – REQ-007  | L1, L2, L3, L6, L7 | RSK-05           |
| EPIC-02    | Accounts and dashboard                    | REQ-008 – REQ-010  | L1, L2, L6         | RSK-08           |
| EPIC-03    | Transfer life cycle                       | REQ-011 – REQ-028  | L1, L2, L3, L6, L7 | RSK-01, RSK-04   |
| EPIC-04    | Ledger and financial integrity            | REQ-029 – REQ-036  | L1, L3             | RSK-01           |
| EPIC-05    | Idempotency and concurrency               | REQ-037 – REQ-043  | L2, L3             | RSK-02, RSK-03   |
| EPIC-06    | Transaction history                       | REQ-044 – REQ-047  | L1, L2, L3, L6     | RSK-08           |
| EPIC-07    | Events and core banking integration       | REQ-048 – REQ-055  | L3, L4, L5         | RSK-06, RSK-10   |
| EPIC-08    | Mobile client interface                   | REQ-056 – REQ-063  | L6, L7             | RSK-07           |
| EPIC-09    | Test control and observability            | REQ-064 – REQ-070  | L2, L3             | RSK-09           |
| EPIC-10    | Security, reliability and maintainability | REQ-071 – REQ-078  | L2, L3, L5         | RSK-09, RSK-10   |

### 2.2 Features not tested or tested to a limited extent

| **Item** | **Reason** |
|--------------------------------------------------|--------------------------------------------------------------------------|
| iOS automation | Bonus: planned for one day (day 16). If time runs out, iOS is covered by manual tests only (BRD, risk BRK-01) |
| Real Colvir | Simulated by the mock (BRD, BA-01); the port contract is tested instead |
| Real push, SMS and e-mail | Out of scope (BRD, BA-04); the notification record is tested |
| Large-scale load and penetration testing | Out of scope (Test Strategy, section 1.2) |
| Observability tools (dashboards) | Checked manually and only as far as REQ-070 requires |
| The Web client, cards, POS payments | Roadmap, not in this release |

## 3. Test Approach and Coverage

### 3.1 Coverage by level

The marks show where the requirements of an epic are checked (● main level, ○ additional).

| **Epic**   | **L1 Unit**   | **L2 API**  | **L3 Integration, data**   | **L4 Messaging**   | **L5 Contract, architecture**   | **L6 E2E**   | **L7 Manual**   |
|------------|:-------------:|:-----------:|:--------------------------:|:------------------:|:-------------------------------:|:------------:|:---------------:|
| EPIC-01    |       ●       |      ●      |             ○              |                    |                                 |      ●       |        ●        |
| EPIC-02    |       ●       |      ●      |                            |                    |                                 |      ●       |        ○        |
| EPIC-03    |       ●       |      ●      |             ●              |                    |                                 |      ●       |        ●        |
| EPIC-04    |       ●       |      ○      |             ●              |                    |                                 |              |                 |
| EPIC-05    |       ○       |      ●      |             ●              |                    |                                 |      ○       |                 |
| EPIC-06    |       ●       |      ●      |             ○              |                    |                                 |      ●       |        ○        |
| EPIC-07    |       ○       |             |             ●              |         ●          |                ●                |              |                 |
| EPIC-08    |               |             |                            |                    |                                 |      ●       |        ●        |
| EPIC-09    |               |      ●      |             ●              |                    |                                 |              |                 |
| EPIC-10    |       ○       |      ●      |             ○              |                    |                ●                |              |        ○        |

### 3.2 Key scenarios

The scenarios that decide whether the release is acceptable. Each becomes one or more automated tests; the ones marked M also have a manual case.

| **ID**  | **Scenario**                                                                                                                                                 | **Requirements**                                              | **Level**   | **Risk**   |
|---------|--------------------------------------------------------------------------------------------------------------------------------------------------------------|---------------------------------------------------------------|-------------|------------|
| KS-01   | The main scenario: sign in → PIN → dashboard → transfer → PIN confirmation → history; the balances of both customers change by the amount (M)                | REQ-001, REQ-005, REQ-008, REQ-011, REQ-020, REQ-022, REQ-044 | L6, L2      | RSK-01     |
| KS-02   | Insufficient funds: at creation and when the balance changes between creation and processing                                                                 | REQ-015, REQ-023                                              | L2, L3      | RSK-01     |
| KS-03   | A wrong PIN three times locks the PIN; the transfer is canceled; the lock holds under parallel entries (M)                                                   | REQ-006, REQ-020                                              | L1, L2, L6  | RSK-05     |
| KS-04   | Five failed sign-ins lock the account for 30 minutes (P-01)                                                                                                  | REQ-002                                                       | L2          | RSK-05     |
| KS-05   | The access to another customer's account, transfer and history is answered with 404                                                                          | REQ-007                                                       | L2          | RSK-05     |
| KS-06   | The same creation request sent twice returns the same response; one transfer exists                                                                          | REQ-038                                                       | L2          | RSK-03     |
| KS-07   | 20 identical requests with one key in parallel: one transfer, no server errors                                                                               | REQ-040                                                       | L3          | RSK-03     |
| KS-08   | The same key with a different request is rejected                                                                                                            | REQ-039                                                       | L2          | RSK-03     |
| KS-09   | 20 parallel confirmations of one transfer: one pair of ledger entries                                                                                        | REQ-041                                                       | L3          | RSK-02     |
| KS-10   | 10 parallel transfers of 200 from a balance of 1000: 5 completed, 5 failed, balance 0                                                                        | REQ-043, REQ-035                                              | L3          | RSK-02     |
| KS-11   | Opposite transfers A→B and B→A in parallel: no deadlock; invariants hold                                                                                     | REQ-043, REQ-022                                              | L3          | RSK-02     |
| KS-12   | The delay mode makes PENDING visible in the status and the history; the client shows processing (M)                                                          | REQ-021, REQ-059, REQ-067                                     | L3, L6      | RSK-04     |
| KS-13   | A stop after PENDING and a restart: recovery completes the transfer once, with two ledger entries                                                            | REQ-026, REQ-075                                              | L3          | RSK-04     |
| KS-14   | An exception inside processing: nothing is changed; the transfer stays PENDING and is recovered                                                              | REQ-034                                                       | L3          | RSK-01     |
| KS-15   | The ledger invariants INV-1 – INV-4 are checked after every run; direct insertion of a zero or negative amount is rejected                                   | REQ-029 – REQ-032, REQ-036                                    | L3          | RSK-01     |
| KS-16   | Balance equals the ledger after a series of mixed operations                                                                                                 | REQ-032, REQ-047                                              | L3          | RSK-01     |
| KS-17   | An event is stored with the outcome, published at least once and processed once on a duplicate delivery                                                      | REQ-048 – REQ-051                                             | L4          | RSK-06     |
| KS-18   | The core banking mock in the modes error, timeout, duplicate and delay: the transfer completes, the posting is retried and recognised, the dead-letter works | REQ-052 – REQ-055                                             | L4, L5      | RSK-06     |
| KS-19   | A network cut during the confirmation: the client shows «verifying the status» and creates no second transfer (M)                                            | REQ-059, REQ-060, REQ-068                                     | L6          | RSK-07     |
| KS-20   | A double tap on the confirm button creates one request                                                                                                       | REQ-060                                                       | L6          | RSK-07     |
| KS-21   | Pagination and filters of the history without duplicates or gaps; history agrees with the ledger                                                             | REQ-044 – REQ-047                                             | L2, L3      | RSK-08     |
| KS-22   | The test interface is available only in the test profile; reset and seed give a known state                                                                  | REQ-064 – REQ-066                                             | L2          | RSK-09     |
| KS-23   | The seeded defects (idempotency off, lock off, final funds check off) are each detected by a test                                                            | REQ-069                                                       | L2, L3      | RSK-09     |
| KS-24   | Port contract tests pass against both adapters; architecture rules pass                                                                                      | REQ-052, REQ-076, REQ-077                                     | L5          | RSK-10     |

## 4. Test Deliverables

| **Deliverable**                                        | **Location**                          | **When**                     |
|--------------------------------------------------------|---------------------------------------|------------------------------|
| Test Strategy, Test Plan                               | `project-docs/`                       | Day 1 – 2                    |
| Test cases (CSV, Markdown)                             | `project-docs/test-cases/`            | Grow with the sprints        |
| Exploratory charters and session notes                 | `project-docs/test-cases/charters/`   | Sprints 4, 7, 10             |
| Smoke and release checklists                           | `project-docs/test-cases/checklists/` | Sprint 7, updated at release |
| Automated tests                                        | `qa-automation/`                      | Every sprint                 |
| Defect records                                         | `project-docs/defects/`               | Throughout                   |
| Traceability matrix (generated)                        | `project-docs/traceability/`          | Every checkpoint             |
| Allure reports                                         | Published from CI                     | Every CI run                 |
| Checkpoint reports and the release report              | `project-docs/reports/`               | Day 6, 9, 11, 15, 20         |
| Table of seeded defects and the tests that detect them | `project-docs/`                       | Sprint 9                     |

## 5. Schedule

The delivery lasts 20 days, from 29 December 2026 to 17 January 2027 (day 1 = 29 December). The testing activities follow the sprints of the project plan.

| **Days**   | **Dates**      | **Sprint**                                                    | **Testing activities**                                                                                                                                                                                   | **Priority**     |
|------------|----------------|---------------------------------------------------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|------------------|
| 1 – 2      | 29 – 30 Dec    | Sprint 0: requirements, skeleton, OpenAPI, contractor handoff | Test Strategy and Test Plan; test case templates; the test case folder; review of the requirements for testability; first manual cases from the acceptance criteria; the CI skeleton with an empty suite | Core             |
| 3 – 4      | 31 Dec – 1 Jan | Sprint 1: backend foundation                                  | L1 tests of the domain; API tests for EPIC-01, EPIC-02; the error format; the test control client and data builders; the first smoke set in CI                                                           | Core             |
| 5 – 6      | 2 – 3 Jan      | Sprint 2: transfer and ledger                                 | L1 and L2 tests for EPIC-03, EPIC-04, EPIC-06; the state machine; limits; boundary tests; the invariant queries                                                                                          | Core             |
| 7          | 4 Jan          | Sprint 3: Test Control API                                    | Tests of reset, seed, failure modes and the profile restriction (EPIC-09); the global invariant check                                                                                                    | Core             |
| 8 – 9      | 5 – 6 Jan      | Sprint 4: integration QA                                      | L3 tests: concurrency, idempotency, recovery, atomicity; the first exploratory session (CH-01, CH-02); the first set of manual-only cases                                                                | Core             |
| 10 – 11    | 7 – 8 Jan      | Sprint 5: Kafka and core banking mock                         | L4 tests; port contract tests with the in-memory fake and the Colvir adapter; failure modes of the mock                                                                                                  | Extension        |
| 12 – 13    | 9 – 10 Jan     | Sprint 6: API automation, Allure, CI                          | Completion of the API suite by the coverage matrix; tags and cycles in CI; Allure reports; the traceability script                                                                                       | Extension        |
| 14 – 15    | 11 – 12 Jan    | Sprint 7: Android E2E                                         | Screen objects; E2E scenarios KS-01, KS-03, KS-12, KS-19, KS-20; exploratory sessions on the device (CH-03, CH-04); the smoke checklist                                                                  | Core             |
| 16         | 13 Jan         | Sprint 8: iOS                                                 | The main scenario on iOS; if not feasible, manual cases on iOS                                                                                                                                           | Bonus            |
| 17 – 18    | 14 – 15 Jan    | Sprint 9: advanced, observability, seeded defects             | The seeded-defect set; the performance sample; the security checks; the observability check; the exploratory session CH-05                                                                               | Extension, Bonus |
| 19 – 20    | 16 – 17 Jan    | Sprint 10: packaging                                          | The full cycle; 10 consecutive runs of the main E2E scenario; the release smoke on real devices (CH-06); the release report                                                                              | Core             |

**Checkpoints.** Day 6 (3 Jan), day 9 (6 Jan), day 11 (8 Jan) and day 15 (12 Jan). At a checkpoint the author compares the actual numbers with the plan (section 9), reviews the risk ratings, updates the traceability matrix and decides what to cut. The cut order, if the plan is behind, is Camunda → Web → observability → iOS; the core testing (L1 – L4, Android E2E, the invariants) is not cut.

## 6. Test Environment

### 6.1 Environments

The environments ENV-01 – ENV-05 are described in the Test Strategy, section 6. For the plan the following applies:

- Sprints 1 – 6 use ENV-01 and ENV-03.
- ENV-02 is used from sprint 9.
- ENV-04 (Android) is needed from day 14; the emulator is prepared in sprint 0 so that the contractor's screens can be tried as soon as they arrive.
- ENV-05 (iOS) is needed from day 16; the toolchain is set up in a time box of one to two days (BRD, risk BRK-01).

### 6.2 Device matrix

| **ID**  | **Platform**                         | **Device**                          | **Use**                                           |
|---------|--------------------------------------|-------------------------------------|---------------------------------------------------|
| DEV-01  | Android 10 (API 29)                  | Emulator, arm64 image               | E2E automation; repeated runs                     |
| DEV-02  | Android 10                           | The real old Android device         | Manual tests, exploratory sessions, release smoke |
| DEV-03  | iOS (current at the time of testing) | Simulator with an iPhone 14 profile | E2E automation; manual tests                      |
| DEV-04  | iOS                                  | The real iPhone 14                  | Release smoke and demonstration                   |

### 6.3 Test data

Data is prepared as described in the Test Strategy, section 7. The parameters used in the tests are the defaults of SRS section 2.6: lockout of sign-in 5 attempts and 30 minutes, PIN lock 3 entries and 15 minutes, per-transfer limit 1,000,000.00, daily limit 2,500,000.00, confirmation wait 5 seconds, recovery threshold 30 seconds, expiry 10 minutes, key retention 24 hours. They are read from one test configuration; if the SRS values change, only the configuration changes.

## 7. Entry, Exit and Suspension Criteria

### 7.1 Entry criteria

| **ID**   | **Criterion**                                                                                                 |
|----------|---------------------------------------------------------------------------------------------------------------|
| EN-01    | The requirement under test is in the approved SRS with acceptance criteria                                    |
| EN-02    | The build is available and starts with one command in the environment                                         |
| EN-03    | The environment is clean (reset) and the test interface is available                                          |
| EN-04    | For the mobile tests: the screens exist, the identifiers of the contract are in place and the device is ready |
| EN-05    | The smoke tests of the build pass                                                                             |

### 7.2 Exit criteria (release)

| **ID**   | **Criterion**                                                                         | **Metric**   |
|----------|---------------------------------------------------------------------------------------|--------------|
| EX-01    | All planned tests of the Core priority are written and pass in CI, outside quarantine | MT-03        |
| EX-02    | Every High-priority requirement has at least one automated test                       | MT-01        |
| EX-03    | Every High and Medium requirement has at least one test of any kind                   | MT-02        |
| EX-04    | The invariants INV-1 – INV-4 hold after the full cycle                                | MT-04        |
| EX-05    | No open Blocker or Critical defect; every open Major defect has a decision            | MT-05        |
| EX-06    | The main E2E scenario on Android passes 10 consecutive runs                           | MT-06        |
| EX-07    | Each of the three seeded defects is detected by a test                                | MT-08        |
| EX-08    | The tests in quarantine do not exceed 3 and each has a defect record                  | MT-07        |
| EX-09    | The failure scenarios KS-12, KS-13, KS-14, KS-18, KS-19 pass                          |              |
| EX-10    | The traceability matrix and the release report are issued                             |              |

### 7.3 Suspension and resumption

| **ID**  | **Suspension criterion**                                                                     | **Resumption**                                                   |
|---------|----------------------------------------------------------------------------------------------|------------------------------------------------------------------|
| SU-01   | The build does not start or the smoke tests fail                                             | A fixed build passes the smoke tests                             |
| SU-02   | The environment is unstable: more than 10% of the tests fail for reasons outside the product | The cause is found and removed; the run is repeated              |
| SU-03   | A Blocker defect in the area under test                                                      | The defect is fixed and verified                                 |
| SU-04   | The invariant check fails in a suite                                                         | The cause is found; the suite is repeated on a clean environment |

## 8. Test Cycles

| **Cycle**    | **Content**                                                                                                | **When**                                       | **Duration target**  |
|--------------|------------------------------------------------------------------------------------------------------------|------------------------------------------------|----------------------|
| Smoke        | L1, L5 and the tests tagged `smoke`                                                                        | Every change in CI                             | Up to 5 minutes      |
| Regression   | The full L1 – L5 set                                                                                       | Every merge request and every night            | Up to 20 minutes     |
| E2E          | The Android E2E set; iOS as available                                                                      | On demand, before a checkpoint and the release | Up to 30 minutes     |
| Full         | Regression, E2E (the main scenario 10 times), the performance sample, the repeats of the concurrency tests | Before the release                             | Up to 90 minutes     |
| Exploratory  | The charters of section 10                                                                                 | As scheduled in section 5                      | 30 – 60 minutes each |
| Device smoke | The smoke checklist on the real devices                                                                    | Before a demonstration and the release         | Up to 15 minutes     |

The duration targets are proposed and refined when the real durations are known.

## 9. Planned Test Volume

The numbers are the author's estimates for planning and are compared with the real ones at each checkpoint.

| **Level**                    | **Estimated tests**                                                   | **Mainly in sprints**  |
|------------------------------|-----------------------------------------------------------------------|------------------------|
| L1 Unit                      | 120                                                                   | 1, 2                   |
| L2 API                       | 110                                                                   | 1, 2, 3, 6             |
| L3 Integration and data      | 35                                                                    | 4                      |
| L4 Messaging                 | 15                                                                    | 5                      |
| L5 Contract and architecture | 10 contract checks run against two adapters, and 5 architecture rules | 5                      |
| L6 E2E, Android              | 12                                                                    | 7                      |
| L6 E2E, iOS                  | 3 – 6                                                                 | 8                      |
| L7 Manual test cases         | 50, of which 10 – 15 are manual only                                  | Throughout             |
| Exploratory sessions         | 6                                                                     | 4, 7, 9, 10            |

By the number of requirements: 78 requirements, of them 59 with High, 15 with Medium and 4 with Low priority. Every requirement has at least one case; the acceptance criteria are the basis of the cases.

## 10. Manual Test Plan

### 10.1 Exploratory charters

| **ID**  | **Charter**                                                                                                                                                            | **Device**     | **Sprint**  |
|---------|------------------------------------------------------------------------------------------------------------------------------------------------------------------------|----------------|-------------|
| CH-01   | Explore the transfer creation and validation through the API with unusual inputs (long and special characters, boundaries, repeated fields) to find missing validation | —              | 4           |
| CH-02   | Explore the PIN confirmation, the lockouts and the expiry to find inconsistent states                                                                                  | —              | 4           |
| CH-03   | Explore the transfer screen on the real Android device under interruptions (a call, a locked screen, switching applications, rotation)                                 | DEV-02         | 7           |
| CH-04   | Explore the behaviour of the application under a slow and an unstable network (delay and cut through the fault proxy)                                                  | DEV-01, DEV-02 | 7           |
| CH-05   | Explore the logs, the events and the notifications for secrets, missing identifiers and confusing records                                                              | —              | 9           |
| CH-06   | A free session on the full release candidate on the real devices before the release                                                                                    | DEV-02, DEV-04 | 10          |

### 10.2 Manual-only areas

The cases that stay manual: readability of messages and layout on different screens; accessibility (screen reader labels, text size, the money sign not carried by the colour alone); behaviour on interruptions on real devices; inspection of the mobile traffic with a proxy tool; the visual check of the states of REQ-058 that are not reached by the automation; the release smoke checklist.

## 11. Defect Handling and Reporting

- Defects are recorded and handled as described in the Test Strategy, section 10.
- A Blocker or Critical defect is reported at once; the author decides whether to suspend (SU-03).
- A checkpoint report (one page) contains: the planned and the actual volume of tests, the pass rate, the invariant result, the open defects by severity, the requirements without tests, the change of the risks, the decision on cuts.
- The release report contains: the result against every exit criterion, the traceability matrix, the list of known defects and limitations, the Allure report and the numbers of MT-01 – MT-09.

## 12. Risks of the Plan

| **ID**   | **Risk**                                    | **Effect**                      | **Mitigation**                                                                                                                                                       |
|----------|---------------------------------------------|---------------------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| PRK-01   | The contractor's screens arrive late        | E2E starts later than day 14    | The API and integration tests do not depend on the UI; the emulator and the page objects are prepared in advance; Android screens may be done in-house (BRD, BRK-02) |
| PRK-02   | The environment is slow on the 16 GB laptop | Long cycles, lost time          | The base profile is light; observability is a separate profile; containers are started once per suite                                                                |
| PRK-03   | Flaky concurrency and E2E tests             | Distrust in the results         | Polling instead of waits; the quarantine rule; repeated runs; deterministic data                                                                                     |
| PRK-04   | The iOS toolchain takes too much time       | Less testing elsewhere          | A time box of one to two days; the fallback is manual testing on iOS                                                                                                 |
| PRK-05   | The SRS changes during the work             | Tests and cases become outdated | The parameters are in one configuration; cases refer to REQ and AC; changes are reviewed at the checkpoints                                                          |
| PRK-06   | The volume of the manual cases grows        | Time taken from the automation  | Cases are written from the acceptance criteria; manual-only cases are limited to section 10.2                                                                        |
| PRK-07   | Defects found late                          | Rework near the end             | Early start of the API tests (sprint 1); the checkpoint on day 9 reviews the open defects                                                                            |

## 13. Responsibilities

All testing roles are performed by the project author (see the Test Strategy, section 14). The contractor is responsible for the identifiers of the UI package and for fixing the defects marked `ui-contractor`.

## 14. Change Control

The plan is updated at each checkpoint: the volume table, the schedule and the risks. A change of an SRS requirement or parameter is followed by an update of the affected cases and tests and of the traceability matrix. The version and the date of the plan are changed with each update.
