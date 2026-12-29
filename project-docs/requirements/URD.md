# User Requirements Document (URD)

**Mini Banking QA Lab**

| **Field**           | **Value**                                         |
|---------------------|---------------------------------------------------|
| Version             | 1.0                                               |
| Date                | 2026-12-28                                        |
| Status              | Approved                                          |
| Project type        | QA Pet Project                                    |
| Application type    | Mobile banking (Android, iOS) with a REST backend |
| Target platforms    | Android 10+ (API 29), iOS (Simulator)             |
| Upstream document   | BRD                                               |
| Downstream document | SRS                                               |

## 1. Purpose

This document describes the needs of the users of the Mini Banking application and of the project participants: what each group needs to be able to do. User requirements are the basis for software requirements (SRS), test scenarios and assessment of how well the product meets user expectations.

The document distinguishes two kinds of requirements:

- customer requirements (UG-01: UR-01 – UR-13) are implemented by the application and elaborated in the SRS;
- requirements of project participants (UG-02 – UG-04: QA Engineer, Developer, Reviewer) concern the testability, the quality infrastructure and the documentation of the project. Part of them (UR-14 – UR-19, UR-22, UR-24, UR-25) is elaborated in the SRS as product capabilities (test control, diagnostics, architecture); the rest is implemented by the processes of the project according to the BRD and is not elaborated in the SRS.

A future user group — the bank specialist working in a Web interface — is not part of the current scope (see the BRD, section 6).

## 2. User Groups

| **ID**   | **Group**           | **Main needs**                                                         |
|----------|---------------------|------------------------------------------------------------------------|
| UG-01    | Customer (End User) | Sign in, see accounts and balance, transfer money, see the history     |
| UG-02    | QA Engineer         | Verify rules and financial integrity, prepare data, reproduce failures |
| UG-03    | Developer           | Run the system, verify changes, diagnose errors                        |
| UG-04    | Reviewer            | Assess QA processes, automation, architecture and documentation        |

## 3. User Requirements

Fields: **Source** — the BRD requirement from which the requirement derives; **Priority** — High / Medium / Low; **Realization** — where the requirement is elaborated; **Acceptance criteria** — how the user makes sure the need is satisfied.

### 3.1. Customer (UG-01)

**UR-01. Signing in**

- Requirement: the customer shall be able to sign in with a phone number and a password.
- Source: BR-01, BR-02. Priority: High. Realization: SRS, EPIC-01, EPIC-08.
- Acceptance criteria: with correct data the customer reaches the next step; with incorrect data a clear message is shown and the entered phone number is kept.

**UR-02. Creating and entering a PIN**

- Requirement: the customer shall be able to create a four-digit PIN at the first sign-in and to enter it at the following sign-ins and when confirming a transfer.
- Source: BR-01. Priority: High. Realization: SRS, EPIC-01, EPIC-08.
- Acceptance criteria: a PIN is created once with a confirmation entry; a wrong PIN shows the number of remaining attempts; the PIN is never shown on the screen.

**UR-03. Viewing accounts and balance**

- Requirement: the customer shall see their account (masked number) and the current balance with the currency on the dashboard.
- Source: BR-01, BR-03. Priority: High. Realization: SRS, EPIC-02, EPIC-08.
- Acceptance criteria: after the sign-in the dashboard shows the balance; after a completed transfer the balance on the dashboard is updated.

**UR-04. Recent operations on the dashboard**

- Requirement: the customer shall see the latest five operations on the dashboard with a link to the full history.
- Source: BR-01. Priority: Medium. Realization: SRS, EPIC-02, EPIC-06.
- Acceptance criteria: the list shows at most five operations, the newest first; for a customer without operations a message is shown.

**UR-05. Initiating a transfer**

- Requirement: the customer shall be able to start a transfer by specifying the recipient (phone number or account number), the amount and an optional comment.
- Source: BR-01, BR-02. Priority: High. Realization: SRS, EPIC-03, EPIC-08.
- Acceptance criteria: an invalid amount, an unknown recipient and a transfer to oneself are rejected with a clear message; a valid request leads to the PIN confirmation.

**UR-06. Confirming a transfer with the PIN**

- Requirement: the customer shall confirm every transfer with the PIN before the money is moved.
- Source: BR-01. Priority: High. Realization: SRS, EPIC-03, EPIC-08.
- Acceptance criteria: no money is moved before the PIN confirmation; after a correct PIN the transfer is processed.

**UR-07. Knowing that funds are insufficient**

- Requirement: the customer shall be told when the available funds are not enough, before the PIN is requested and, if the balance changed in the meantime, at the end of processing.
- Source: BR-02, BR-03. Priority: High. Realization: SRS, EPIC-03.
- Acceptance criteria: a message about insufficient funds is shown; no money is moved and the balance does not change.

**UR-08. Transfer status without duplicates**

- Requirement: the customer shall see the status of a transfer (processing, completed, failed or being verified) and shall be sure that a repeated tap, a repeated request or a connection problem never creates a second transfer.
- Source: BR-03, BR-09. Priority: High. Realization: SRS, EPIC-03, EPIC-05, EPIC-08.
- Acceptance criteria: a double tap on the confirm button creates one transfer; after an unclear result the status can be checked and no new transfer is created automatically.

**UR-09. Transaction history**

- Requirement: the customer shall be able to view the history of operations with the filters «All», «Sent», «Received» and to load older operations page by page.
- Source: BR-01. Priority: High. Realization: SRS, EPIC-06, EPIC-08.
- Acceptance criteria: operations are shown newest first with the amount, sign, counterparty, date and status; further pages load without duplicates.

**UR-10. Understanding errors and recovering**

- Requirement: the customer shall receive an understandable message and a way to continue in case of an error: no network, expired session, wrong or blocked PIN, blocked account, server error.
- Source: BR-09. Priority: High. Realization: SRS, EPIC-01, EPIC-08, EPIC-10.
- Acceptance criteria: each listed situation has a message; where a repeat is safe, a «Retry» action is available; an expired session returns the customer to the sign-in.

**UR-11. Trusting the numbers**

- Requirement: the customer shall be able to rely on the fact that the balance, the history and the confirmations agree with each other and with the real movement of money, including after a restart of the application or a failure of the service.
- Source: BR-03. Priority: High. Realization: SRS, EPIC-04, EPIC-05, EPIC-06.
- Acceptance criteria: the balance equals the sum of the movements; reopening the history shows the same data; a transfer is never half-done.

**UR-12. Notification about a completed transfer**

- Requirement: the customer shall receive a notification about a completed transfer.
- Source: BR-08. Priority: Medium. Realization: SRS, EPIC-07.
- Acceptance criteria: one notification is created for one completed transfer, even if the event is delivered twice.

**UR-13. Stable operation and response**

- Requirement: the customer expects the application not to crash and to respond to actions without a noticeable delay.
- Source: BR-01. Priority: High. Realization: SRS, EPIC-10.
- Acceptance criteria: the main scenario completes without failures; screens respond within the time given in the SRS.

### 3.2. QA Engineer (UG-02)

**UR-14. Verifying banking rules without the interface**

- Requirement: the QA Engineer shall be able to verify the banking rules through the API without the mobile interface and to confirm that the backend, not the client, enforces them.
- Source: BR-02, BR-06. Priority: High. Realization: SRS (EPIC-03, EPIC-08, EPIC-10), BRD.
- Acceptance criteria: a request that violates a rule, sent directly to the API, is rejected.

**UR-15. Preparing data and resetting the environment**

- Requirement: the QA Engineer shall be able to put the system into a known state: reset the data and create customers and accounts with given balances.
- Source: BR-05. Priority: High. Realization: SRS, EPIC-09.
- Acceptance criteria: after a reset and a seed, the same test gives the same result on every run.

**UR-16. Reproducing failures**

- Requirement: the QA Engineer shall be able to reproduce failures on demand: a delay or a crash during processing, a timeout or an error of the core banking system, a network delay or a connection loss.
- Source: BR-05, BR-09. Priority: High. Realization: SRS, EPIC-07, EPIC-09.
- Acceptance criteria: every listed failure can be switched on and off from an automated test.

**UR-17. Verifying financial invariants**

- Requirement: the QA Engineer shall be able to verify the financial invariants directly in the data: ledger balance of every transfer, balance against ledger, immutability of entries.
- Source: BR-03, BR-06. Priority: High. Realization: SRS, EPIC-04.
- Acceptance criteria: each invariant has a database query or check that returns a clear pass or fail.

**UR-18. Verifying event delivery and duplicates**

- Requirement: the QA Engineer shall be able to verify that events are published, delivered at least once and processed without a repeated effect.
- Source: BR-06, BR-08. Priority: High. Realization: SRS, EPIC-07.
- Acceptance criteria: the published events can be inspected; a duplicated event can be produced and its effect checked.

**UR-19. Mobile end-to-end tests with stable identifiers**

- Requirement: the QA Engineer shall be able to run end-to-end scenarios on Android and iOS, finding screen elements by stable identifiers that are the same on both platforms.
- Source: BR-06. Priority: High. Realization: SRS, EPIC-08.
- Acceptance criteria: the identifier contract is available and every element in it is found on both platforms.

**UR-20. Reports and traceability**

- Requirement: the QA Engineer shall receive a test report after every run and be able to trace a requirement to its tests and defects.
- Source: BR-10, BR-11. Priority: Medium. Realization: BRD.
- Acceptance criteria: a report with the result of each test is available; the traceability matrix is maintained.

**UR-21. Defect registration**

- Requirement: the QA Engineer shall be able to document defects with reproduction steps, actual and expected results, severity and priority.
- Source: BR-10. Priority: Medium. Realization: BRD.
- Acceptance criteria: a defect record contains all the listed fields and a reference to the requirement.

### 3.3. Developer (UG-03)

**UR-22. Running the system locally**

- Requirement: the Developer shall be able to start the whole system (backend, database, event stream, mocks) locally with one command.
- Source: BR-04, BR-11. Priority: High. Realization: SRS, EPIC-10.
- Acceptance criteria: one command starts the environment on a developer machine; the base and the observability profiles can be started separately.

**UR-23. Running tests locally and in CI**

- Requirement: the Developer shall be able to run the automated tests locally and shall receive their results after every change.
- Source: BR-06, BR-11. Priority: High. Realization: BRD.
- Acceptance criteria: the tests run with a single command; after every change the checks run automatically and the result is published.

**UR-24. Diagnosing problems**

- Requirement: the Developer shall be able to diagnose problems with the logs, the state of the event stream and basic metrics.
- Source: BR-12. Priority: Medium. Realization: SRS, EPIC-09.
- Acceptance criteria: a request can be found in the logs by an identifier; the log contains no secrets.

**UR-25. Enforced architecture boundaries**

- Requirement: the Developer shall be sure that the architecture boundaries are kept: business logic does not depend on the interface or the infrastructure, and the integrations can be replaced.
- Source: BR-04, BR-07. Priority: Medium. Realization: SRS, EPIC-07, EPIC-10.
- Acceptance criteria: a violation of a layer boundary makes an automated check fail.

### 3.4. Reviewer (UG-04)

**UR-26. Studying requirements and decisions**

- Requirement: the Reviewer shall be able to study the requirements, the architectural decisions and the test documentation.
- Source: BR-10. Priority: Medium. Realization: BRD.
- Acceptance criteria: the BRD, URD, SRS, ADR and defect records are available in the repository.

**UR-27. Understanding the project quickly**

- Requirement: the Reviewer shall be able to understand the architecture, the way to run the project and the roadmap from the repository description.
- Source: BR-10, BR-13. Priority: Medium. Realization: BRD.
- Acceptance criteria: the description contains the architecture scheme, the run instructions and the roadmap.

**UR-28. Assessing quality indicators**

- Requirement: the Reviewer shall be able to see the test results and the status of the automatic checks.
- Source: BR-11. Priority: Medium. Realization: BRD.
- Acceptance criteria: the reports and the check statuses are available in the repository.

## 4. User Expectations

| **ID**   | **Expectation**                                                                        | **Related to**      |
|----------|----------------------------------------------------------------------------------------|---------------------|
| UE-01    | The interface is predictable: the same action gives the same result on Android and iOS | UR-01, UR-05        |
| UE-02    | Money is never lost, duplicated or half-moved                                          | UR-07, UR-08, UR-11 |
| UE-03    | Results are not lost after a restart of the application or of the service              | UR-11               |
| UE-04    | Automated tests verify the key rules and their results are available                   | UR-14 – UR-19       |
| UE-05    | Environment preparation and failure simulation are automated                           | UR-15, UR-16        |
| UE-06    | Documentation is structured, linked by identifiers and up to date                      | UR-26, UR-27        |

## 5. User Constraints

| **ID**  | **Constraint**                                                                                  |
|---------|-------------------------------------------------------------------------------------------------|
| UC-01   | The customer uses the application with one account and one currency.                            |
| UC-02   | All data is fictitious; no real money or real customer data is used.                            |
| UC-03   | The QA Engineer and the Developer work with the tools defined by the project (see BRD, BC-04).  |
| UC-04   | The Reviewer gets access to the documentation and check results through the project repository. |

## 6. Criteria for Satisfying User Requirements

User requirements are considered satisfied when the following conditions are met.

| **ID**  | **Criterion**                                                                                                         | **Requirements**     |
|---------|-----------------------------------------------------------------------------------------------------------------------|----------------------|
| US-01   | The customer completes the scenario «sign in → PIN → dashboard → transfer → PIN confirmation → history» on Android    | UR-01 – UR-09        |
| US-02   | The customer gets a clear message and a way out in every listed error situation                                       | UR-07, UR-10         |
| US-03   | Repeated requests, double taps, concurrent operations and failures never produce a wrong amount of money              | UR-08, UR-11         |
| US-04   | The QA Engineer prepares data, reproduces failures and verifies the rules, invariants and events with automated tests | UR-14 – UR-19        |
| US-05   | The Developer starts the system, runs the tests and receives check results after every change                         | UR-22 – UR-25        |
| US-06   | The Reviewer finds the requirements, decisions, reports and the roadmap in the repository                             | UR-20, UR-26 – UR-28 |

## 7. Traceability

Every user requirement has a «Source» field (a BRD business requirement). The customer requirements (UR-01 – UR-13) and the requirements UR-14 – UR-19, UR-22, UR-24 and UR-25 are elaborated in SRS requirements whose «Source» field refers to the corresponding UR. The other requirements of project participants (UR-20, UR-21, UR-23, UR-26 – UR-28) are implemented by the processes and infrastructure of the project according to the BRD.
