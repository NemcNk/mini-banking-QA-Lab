# Software Requirements Specification (SRS)

**Mini Banking QA Lab**

| **Field**          | **Value**                                                            |
|--------------------|----------------------------------------------------------------------|
| Version            | 1.0                                                                  |
| Date               | 2026-12-28                                                           |
| Status             | Approved                                                             |
| Product            | Mini Banking QA Lab (mobile banking MVP with a REST backend)         |
| Upstream documents | BRD, URD                                                             |
| Related documents  | ADR-001, ADR-002, ADR-003, ADR-004, UI package (identifier contract) |

## 1. Introduction

### 1.1 Purpose

This document defines the functional and non-functional requirements for the Mini Banking application: a mobile client for retail customers and the backend that owns all banking rules. It describes the expected behaviour of the product, the rules of money movement and the acceptance criteria of every requirement, and serves as the basis for development, testing and assessing the product's conformance to the requirements.

The requirements are stated independently of the implementation: the text uses no class, method or library names. The exceptions are the requirements marked «architectural constraint» (EPIC-07, EPIC-10) and the names of the interfaces (HTTP endpoints, fields and codes) that form the contract between the parts of the system.

### 1.2 Scope

The document covers product requirements: authentication and PIN, accounts and balance, transfers and their life cycle, the ledger and financial integrity, idempotency and concurrency, transaction history, events and core banking integration, the mobile user interface, test control and diagnostics, security, reliability and maintainability.

Outside the document are project and quality-process requirements: continuous integration, reports, defect management and documentation (BR-10, BR-11 in the BRD). They are not duplicated in the SRS. Future functionality (cards, POS payments, Web channel) is described in the BRD roadmap and is not a requirement of this version.

### 1.3 Definitions and Abbreviations

| **Term**                 | **Definition**                                                                                                                                                                                                                 |
|--------------------------|--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| REQ                      | Software requirement                                                                                                                                                                                                           |
| Epic                     | A large module or area of functionality                                                                                                                                                                                        |
| Feature                  | A distinct piece of functionality within an epic                                                                                                                                                                               |
| Type                     | Requirement type: **FR** — functional; **NFR** — non-functional; **BR** — business rule (domain rule); **UI** — user interface requirement; **DR** — data requirement                                                          |
| Priority                 | **High** — without the requirement money can be handled wrongly or the main scenario does not work; **Medium** — important for completeness and convenience, a temporary workaround is possible; **Low** — auxiliary behaviour |
| Source                   | The user requirement (URD) from which the software requirement derives                                                                                                                                                         |
| Acceptance Criteria (AC) | Verifiable conditions that, when met, mean the requirement is implemented                                                                                                                                                      |
| Customer                 | A retail client of the bank who uses the mobile application                                                                                                                                                                    |
| Account                  | A record of the bank that holds the money of a customer; has a currency and a balance                                                                                                                                          |
| Balance                  | The amount of money on an account in minor units                                                                                                                                                                               |
| Minor units              | The smallest unit of a currency (for example cents); 100 minor units are one unit of the currency                                                                                                                              |
| Transfer                 | A movement of money from one account to another initiated by a customer (P2P — person to person)                                                                                                                               |
| Ledger                   | The journal of all movements of money; the source of information about money                                                                                                                                                   |
| Ledger entry             | One record of the ledger: an account, a direction (DEBIT or CREDIT), an amount and a reference to a journal entry                                                                                                              |
| Journal entry            | A group of ledger entries that record one business operation (a transfer or an opening balance) and balance each other; it states the kind of the operation and, for a transfer, refers to it                                  |
| DEBIT / CREDIT           | The direction of an entry from the side of the customer: DEBIT decreases the balance (write-off), CREDIT increases it (crediting)                                                                                              |
| Double entry             | Recording every movement of money as two entries of equal amount, so that their total is zero                                                                                                                                  |
| Technical account        | An internal account of the bank that is not available to customers (for example SYSTEM_FUNDING)                                                                                                                                |
| PIN                      | A four-digit code of a customer used for sign-in and for confirming transfers                                                                                                                                                  |
| Idempotency              | The property of an operation: repeating the same request does not repeat its effect                                                                                                                                            |
| Idempotency key          | A unique value sent with a request (header Idempotency-Key) that identifies one intended operation                                                                                                                             |
| Pending                  | A transfer that has been confirmed and is being processed; its result is not yet final                                                                                                                                         |
| Outbox                   | A table of events written in the same transaction as the operation and published to the event stream afterwards                                                                                                                |
| Event                    | A message about something that happened (for example, a completed transfer) published to the event stream                                                                                                                      |
| Core banking             | The bank's core system of accounts and postings (Colvir); simulated in this project by a mock                                                                                                                                  |
| Invariant                | A condition that must hold at all times (see Appendix A)                                                                                                                                                                       |
| Correlation identifier   | A unique value of a request that appears in the response and in every log line of the request                                                                                                                                  |

### 1.4 References

- Business Requirements Document (BRD), version 1.0.
- User Requirements Document (URD), version 1.0.
- ADR-001 Committing the PENDING status before processing.
- ADR-002 Sign convention of ledger entries.
- ADR-003 Idempotency state in the database; Redis is secondary.
- ADR-004 Materialized account balance reconciled with the ledger.
- UI package: identifier contract of the screen elements (identifiers.csv) and the description of the screen states.

### 1.5 Requirement Format

Each requirement has the fields: **ID**, **Epic**, **Feature**, **Type**, **Priority**, **Source** (the URD user requirement), **Requirement** (the statement), **Preconditions** (if needed), **Acceptance Criteria** (numbered AC-1, AC-2, ... — tests refer to them).

Requirements are stated as «the system shall». Boundary and negative cases are written as separate acceptance criteria. Values marked as parameters (P-01, P-02, ...) are listed in section 2.6.

### 1.6 Requirement Quality Principles

| **Principle**               | **How it is ensured**                                                                                                                                                                     |
|-----------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Unambiguity                 | Exact wording; parameter values, codes and statuses are given explicitly; vague words («fast», «if possible») are not used                                                                |
| Verifiability               | Every requirement has acceptance criteria with a measurable outcome                                                                                                                       |
| Implementation independence | No class, method or library names; exceptions are marked as architectural constraints                                                                                                     |
| Atomicity                   | One requirement describes one behaviour or one rule                                                                                                                                       |
| Completeness                | Normal, boundary and negative scenarios are covered: limits, repeats, concurrency, failures, unknown results                                                                              |
| Traceability                | Every requirement has an ID, a Source field (upward to the URD) and AC-n criteria (downward to checks); the summary «requirement ↔ test ↔ defect» matrix is issued as a separate document |
| Consistency                 | Each rule is described in one place; cross-references are given by ID                                                                                                                     |

## 2. General Description

### 2.1 Application Description

Mini Banking is a mobile banking application. A customer signs in with a phone number and a password, enters a PIN, sees the account balance and the latest operations, transfers money to another customer and views the history of operations. Every transfer is confirmed with the PIN.

All banking rules are enforced by the backend. The mobile clients show the data and send the requests; they decide nothing about money. The backend records every movement of money in a ledger, guards against repeated and concurrent requests, publishes events about completed operations and passes completed transfers to the core banking system (Colvir, simulated by a mock).

The system supports the full life cycle of a transfer: creation, PIN confirmation, processing (with a visible pending state), completion or failure, notification and posting to the core banking system.

### 2.2 Epics

| **Epic**   | **Name**                                  | **Content**                                                                                           | **Requirements**  |
|------------|-------------------------------------------|-------------------------------------------------------------------------------------------------------|-------------------|
| EPIC-01    | Authentication and PIN                    | Sign-in, lockout, access token, PIN creation, verification and attempt limit, access to own data      | 7                 |
| EPIC-02    | Accounts and dashboard                    | Accounts list, money representation, recent operations                                                | 3                 |
| EPIC-03    | Transfer life cycle                       | Creation, validation, limits, state machine, PIN confirmation, pending, processing, recovery, audit   | 18                |
| EPIC-04    | Ledger and financial integrity            | Double entry, entry format, immutability, balance, opening balances, atomicity, consistency check     | 8                 |
| EPIC-05    | Idempotency and concurrency               | Idempotency keys, repeated and concurrent requests, concurrent transfers                              | 7                 |
| EPIC-06    | Transaction history                       | Listing, filters, pagination, content, consistency with the ledger                                    | 4                 |
| EPIC-07    | Events and core banking integration       | Outbox, event publication, idempotent consumers, notifications, core banking port, failure handling   | 8                 |
| EPIC-08    | Mobile client interface                   | Screens, absence of banking rules on the client, states, pending, duplicate protection, identifiers   | 8                 |
| EPIC-09    | Test control and observability            | Test Control API, reset, seed, failure modes, network faults, seeded defects, logs and metrics        | 7                 |
| EPIC-10    | Security, reliability and maintainability | Error format, credential storage, transport, response time, restart safety, architecture, environment | 8                 |

Total requirements: **78**. By type: FR — 30, NFR — 10, BR — 25, UI — 6, DR — 7. By priority: High — 59, Medium — 15, Low — 4.

### 2.3 Users

The product is intended for the customer (UG-01 in the URD). The needs of the QA Engineer, Developer and Reviewer concern testability, diagnostics and architecture; the part of them that is a product capability is elaborated in EPIC-07, EPIC-09 and EPIC-10, the rest is implemented according to the BRD.

### 2.4 Operating Environment

The system consists of the following parts: mobile clients (Android 10 and later; iOS), a backend service with a REST interface over HTTPS and JSON, a relational database, an event stream, a cache for short-lived counters, a core banking mock and, in the test environment, a Test Control interface and a network fault proxy. Specific versions of the platforms are not established by this document.

### 2.5 Constraints and Assumptions

| **ID**   | **Constraint / assumption**                                                                                     |
|----------|-----------------------------------------------------------------------------------------------------------------|
| C-01     | A customer works with one account in one currency; the currency comes from the backend.                         |
| C-02     | The system works with fictitious data only; no real money is moved.                                             |
| C-03     | The core banking system and the notification channel are simulated.                                             |
| C-04     | Functionality is limited to the capabilities described in this document.                                        |
| A-01     | The customers, accounts and opening balances are created by the Test Control interface in the test environment. |
| A-02     | The phone number is the identifier of a customer; the same phone number cannot belong to two customers.         |
| A-03     | The values of the parameters in section 2.6 are proposed by the author of the document.                         |
| A-04     | A transfer is possible only between accounts of the same currency.                                              |

### 2.6 Configurable Parameters

The values are defaults; they are changed in the configuration without changing the requirements.

| **ID**   | **Parameter**                                      | **Default value**                                    | **Used in**   |
|----------|----------------------------------------------------|------------------------------------------------------|---------------|
| P-01     | Failed sign-in attempts before lock; lock duration | 5 attempts; 30 minutes                               | REQ-002       |
| P-02     | Access token lifetime                              | 15 minutes                                           | REQ-003       |
| P-03     | Wrong PIN entries before lock; lock duration       | 3 entries; 15 minutes                                | REQ-006       |
| P-04     | Per-transfer limit; daily limit of a customer      | 1,000,000.00; 2,500,000.00 (in the account currency) | REQ-016       |
| P-05     | Transfer creation rate per customer                | 10 requests per 60 seconds                           | REQ-017       |
| P-06     | Maximum length of the transfer comment             | 140 characters                                       | REQ-012       |
| P-07     | Lifetime of an unconfirmed transfer                | 10 minutes                                           | REQ-027       |
| P-08     | Waiting time for the confirmation result           | 5 seconds                                            | REQ-024       |
| P-09     | Waiting time of a pending transfer before recovery | 30 seconds                                           | REQ-026       |
| P-10     | Retention of idempotency keys                      | 24 hours                                             | REQ-042       |
| P-11     | History page size                                  | 20 by default; 100 at most                           | REQ-045       |
| P-12     | Operations on the dashboard                        | 5                                                    | REQ-010       |
| P-13     | Attempts to post to the core banking system        | 5 attempts with increasing delay                     | REQ-054       |
| P-14     | Client status polling                              | every 2 seconds, up to 60 seconds                    | REQ-059       |
| P-15     | Response time target                               | 1 second for 95% of requests                         | REQ-074       |

## 3. Requirements

### 3.1 EPIC-01 Authentication and PIN

Sign-in, lockout, access token, PIN creation, verification and attempt limit, access to own data.

#### REQ-001 · Sign-in

**ID:** REQ-001\
**Epic:** EPIC-01 Authentication and PIN\
**Feature:** Sign-in\
**Type:** FR\
**Priority:** High\
**Source:** UR-01

**Requirement:** The system shall authenticate a customer by a phone number and a password and return an access token (endpoint POST /api/auth/login).

**Acceptance Criteria:**

- AC-1: With a correct phone number and password the response is 200 with the fields accessToken, expiresIn and pinSet.
- AC-2: With a wrong password or an unknown phone number the response is 401 INVALID_CREDENTIALS, and the response does not reveal which of the two is wrong.
- AC-3: With a missing or malformed phone number or password the response is 400 VALIDATION_ERROR with the field name in details.field.
- AC-4: For a locked account the response is 423 ACCOUNT_LOCKED (REQ-002).
- AC-5: The password is not returned in any response.

#### REQ-002 · Sign-in lockout

**ID:** REQ-002\
**Epic:** EPIC-01 Authentication and PIN\
**Feature:** Sign-in lockout\
**Type:** BR\
**Priority:** Medium\
**Source:** UR-01, UR-10

**Requirement:** After 5 consecutive failed sign-in attempts for the same account the system shall lock sign-in for this account for 30 minutes (P-01).

**Acceptance Criteria:**

- AC-1: After the 5th consecutive failed attempt, the next attempt, even with the correct password, is answered with 423 ACCOUNT_LOCKED.
- AC-2: A successful sign-in resets the counter of failed attempts.
- AC-3: After the lock duration has passed, sign-in with the correct password succeeds.
- AC-4: The lock applies to the account, not to a device or a session.

#### REQ-003 · Access token and protected resources

**ID:** REQ-003\
**Epic:** EPIC-01 Authentication and PIN\
**Feature:** Access token\
**Type:** FR\
**Priority:** High\
**Source:** UR-01, UR-10

**Requirement:** The system shall require a valid access token for every endpoint except sign-in; the token shall be valid for 15 minutes (P-02).

**Acceptance Criteria:**

- AC-1: A request without a token, with a malformed or a tampered token is answered with 401 UNAUTHORIZED.
- AC-2: A request with an expired token is answered with 401 TOKEN_EXPIRED.
- AC-3: A request with a valid token is processed on behalf of the owner of the token.
- AC-4: A token issued before a restart of the backend remains valid until its expiry (REQ-075).

#### REQ-004 · PIN creation

**ID:** REQ-004\
**Epic:** EPIC-01 Authentication and PIN\
**Feature:** PIN creation\
**Type:** FR\
**Priority:** High\
**Source:** UR-02

**Requirement:** The system shall allow a signed-in customer who has no PIN to create a PIN of exactly four digits (endpoint POST /api/auth/pin).

**Preconditions:** The customer is signed in; pinSet is false.

**Acceptance Criteria:**

- AC-1: A PIN of four digits is accepted with the response 204; afterwards pinSet is true.
- AC-2: A PIN with fewer or more than four characters or with a non-digit character is rejected with 400 VALIDATION_ERROR.
- AC-3: If a PIN is already set, the response is 409 PIN_ALREADY_SET and the PIN is not changed.
- AC-4: The PIN is stored according to REQ-072.

#### REQ-005 · PIN verification at sign-in

**ID:** REQ-005\
**Epic:** EPIC-01 Authentication and PIN\
**Feature:** PIN verification\
**Type:** FR\
**Priority:** High\
**Source:** UR-02

**Requirement:** The system shall verify the PIN of a signed-in customer (endpoint POST /api/auth/pin/verify).

**Acceptance Criteria:**

- AC-1: A correct PIN is answered with 204.
- AC-2: A wrong PIN is answered with 422 PIN_INVALID with the number of remaining entries in details.attemptsLeft.
- AC-3: If no PIN is set, the response is 409 PIN_NOT_SET.
- AC-4: If the PIN is locked, the response is 423 PIN_LOCKED (REQ-006).

#### REQ-006 · PIN attempt limit

**ID:** REQ-006\
**Epic:** EPIC-01 Authentication and PIN\
**Feature:** PIN attempt limit\
**Type:** BR\
**Priority:** High\
**Source:** UR-02, UR-10

**Requirement:** After 3 consecutive wrong PIN entries the system shall lock the PIN for 15 minutes (P-03). Entries at sign-in and at transfer confirmation are counted together.

**Acceptance Criteria:**

- AC-1: The first and the second wrong entries return PIN_INVALID with attemptsLeft 2 and 1; the third wrong entry returns 423 PIN_LOCKED.
- AC-2: While the PIN is locked, even the correct PIN is answered with 423 PIN_LOCKED.
- AC-3: A correct entry before the limit is reached resets the counter.
- AC-4: After 15 minutes the PIN can be entered again.
- AC-5: When wrong entries are sent concurrently (for example 10 at once), no more than 3 of them are evaluated before the lock.

#### REQ-007 · Access only to own data

**ID:** REQ-007\
**Epic:** EPIC-01 Authentication and PIN\
**Feature:** Access to own data\
**Type:** BR\
**Priority:** High\
**Source:** UR-11

**Requirement:** The system shall give a customer access only to their own accounts, transfers and history.

**Acceptance Criteria:**

- AC-1: A request for an account of another customer is answered with 404 NOT_FOUND.
- AC-2: A request for the status of a transfer of another customer is answered with 404 NOT_FOUND.
- AC-3: A request for the history of an account of another customer is answered with 404 NOT_FOUND.
- AC-4: Creating a transfer from an account of another customer is answered with 404 NOT_FOUND and creates nothing.
- AC-5: The response does not reveal whether the requested resource exists.

### 3.2 EPIC-02 Accounts and dashboard

Accounts list, money representation, recent operations.

#### REQ-008 · Accounts list

**ID:** REQ-008\
**Epic:** EPIC-02 Accounts and dashboard\
**Feature:** Accounts list\
**Type:** FR\
**Priority:** High\
**Source:** UR-03

**Requirement:** The system shall return the accounts of the signed-in customer with their balances (endpoint GET /api/accounts).

**Acceptance Criteria:**

- AC-1: The response contains only the accounts of the signed-in customer; each item has id, maskedNumber, currency and balanceMinor.
- AC-2: maskedNumber shows only the last four digits of the account number; the rest is hidden.
- AC-3: The balance includes all completed transfers and no pending or failed ones.
- AC-4: For a customer without accounts the response is 200 with an empty list.

#### REQ-009 · Money representation

**ID:** REQ-009\
**Epic:** EPIC-02 Accounts and dashboard\
**Feature:** Money representation\
**Type:** DR\
**Priority:** High\
**Source:** UR-03, UR-11

**Requirement:** The system shall represent every amount in the interfaces, in the data and in the events as an integer number of minor units together with a currency code of three capital letters (ISO 4217).

**Acceptance Criteria:**

- AC-1: An amount with a fractional part or given as a text is rejected with 400 VALIDATION_ERROR.
- AC-2: Transfers of 10 and 20 minor units change the balance by exactly 30 minor units; no rounding occurs.
- AC-3: A currency code that is not three capital letters is rejected with 400 VALIDATION_ERROR.
- AC-4: An amount that does not fit into a 64-bit integer is rejected with 400 VALIDATION_ERROR.

#### REQ-010 · Recent operations on the dashboard

**ID:** REQ-010\
**Epic:** EPIC-02 Accounts and dashboard\
**Feature:** Recent operations\
**Type:** FR\
**Priority:** Medium\
**Source:** UR-04

**Requirement:** The system shall return the latest 5 operations of the account (P-12) for the dashboard, using the history interface (REQ-044) with the page size of 5.

**Acceptance Criteria:**

- AC-1: The response contains at most 5 items, the newest first.
- AC-2: The items have the content defined in REQ-046.
- AC-3: For an account without operations the response is 200 with an empty list.

### 3.3 EPIC-03 Transfer life cycle

Creation, validation, limits, state machine, PIN confirmation, pending, processing, recovery, audit.

#### REQ-011 · Transfer creation

**ID:** REQ-011\
**Epic:** EPIC-03 Transfer life cycle\
**Feature:** Transfer creation\
**Type:** FR\
**Priority:** High\
**Source:** UR-05

**Requirement:** The system shall create a transfer from a request (endpoint POST /api/transfers) with the header Idempotency-Key and the fields fromAccountId, recipient, amountMinor, currency and note.

**Preconditions:** The customer is signed in and has a PIN.

**Acceptance Criteria:**

- AC-1: A valid request is answered with 201 with the fields id and status AWAITING_PIN.
- AC-2: At this step no ledger entries are created and no balance changes.
- AC-3: The transfer and its status changes (REQ-028) are stored.
- AC-4: The field recipient is a phone number in the international format with a leading plus sign or an account number consisting of digits only.

#### REQ-012 · Transfer input validation

**ID:** REQ-012\
**Epic:** EPIC-03 Transfer life cycle\
**Feature:** Input validation\
**Type:** FR\
**Priority:** High\
**Source:** UR-05

**Requirement:** The system shall validate the fields of a transfer request and reject an invalid request without creating a transfer.

**Acceptance Criteria:**

- AC-1: amountMinor equal to or less than zero is rejected with 400 VALIDATION_ERROR (details.field = amountMinor).
- AC-2: A currency that differs from the currency of the source account is rejected with 400 VALIDATION_ERROR (details.field = currency).
- AC-3: A comment longer than 140 characters (P-06) is rejected with 400 VALIDATION_ERROR (details.field = note).
- AC-4: A missing required field is rejected with 400 VALIDATION_ERROR with the field name.
- AC-5: A comment is optional; a request without it is accepted.

#### REQ-013 · Recipient resolution

**ID:** REQ-013\
**Epic:** EPIC-03 Transfer life cycle\
**Feature:** Recipient resolution\
**Type:** FR\
**Priority:** High\
**Source:** UR-05

**Requirement:** The system shall find the recipient account by a phone number or by an account number.

**Acceptance Criteria:**

- AC-1: An existing phone number of a customer resolves to the account of that customer.
- AC-2: An existing account number resolves to that account.
- AC-3: An unknown recipient is rejected with 404 RECIPIENT_NOT_FOUND and no transfer is created.
- AC-4: A technical account (REQ-033) cannot be found as a recipient.

#### REQ-014 · Transfer to oneself is prohibited

**ID:** REQ-014\
**Epic:** EPIC-03 Transfer life cycle\
**Feature:** Transfer to oneself\
**Type:** BR\
**Priority:** Medium\
**Source:** UR-05

**Requirement:** The system shall reject a transfer whose source and destination are the same account.

**Acceptance Criteria:**

- AC-1: A recipient that is the source account is rejected with 422 SELF_TRANSFER.
- AC-2: A recipient given as the phone number of the sender is rejected in the same way.
- AC-3: No transfer is created.

#### REQ-015 · Early funds check

**ID:** REQ-015\
**Epic:** EPIC-03 Transfer life cycle\
**Feature:** Early funds check\
**Type:** FR\
**Priority:** High\
**Source:** UR-07

**Requirement:** At creation the system shall compare the amount with the balance of the source account and reject a transfer that exceeds it.

**Acceptance Criteria:**

- AC-1: An amount greater than the balance is rejected with 422 INSUFFICIENT_FUNDS; no transfer and no ledger entries are created.
- AC-2: An amount equal to the balance is accepted.
- AC-3: An amount greater than the balance by one minor unit is rejected.
- AC-4: This check is preliminary: the final decision is taken at processing (REQ-023).

#### REQ-016 · Transfer limits

**ID:** REQ-016\
**Epic:** EPIC-03 Transfer life cycle\
**Feature:** Transfer limits\
**Type:** BR\
**Priority:** Medium\
**Source:** UR-05

**Requirement:** The system shall enforce a limit per transfer and a daily limit of a customer (P-04).

**Acceptance Criteria:**

- AC-1: An amount above the per-transfer limit is rejected with 422 LIMIT_EXCEEDED with details.limitType = PER_TRANSFER.
- AC-2: If the total of the customer's PENDING and COMPLETED transfers of the current day (UTC) plus the new amount exceeds the daily limit, the request is rejected with 422 LIMIT_EXCEEDED with details.limitType = DAILY.
- AC-3: An amount equal to a limit is accepted.
- AC-4: FAILED and CANCELED transfers are not counted in the daily total.

#### REQ-017 · Basic abuse rules

**ID:** REQ-017\
**Epic:** EPIC-03 Transfer life cycle\
**Feature:** Abuse rules\
**Type:** BR\
**Priority:** Low\
**Source:** UR-05

**Requirement:** The system shall limit the rate of transfer creation per customer and reject transfers to recipients from a block list.

**Acceptance Criteria:**

- AC-1: More than 10 creation requests from one customer within 60 seconds (P-05) are answered with 429 RATE_LIMITED; after the window the requests are accepted again.
- AC-2: A recipient from the block list is rejected with 422 RECIPIENT_BLOCKED; no transfer is created.
- AC-3: A rejected request does not change any balance.

#### REQ-018 · Transfer states and transitions

**ID:** REQ-018\
**Epic:** EPIC-03 Transfer life cycle\
**Feature:** State machine\
**Type:** BR\
**Priority:** High\
**Source:** UR-08

**Requirement:** A transfer shall be in one of the states CREATED, AWAITING_PIN, PENDING, COMPLETED, FAILED or CANCELED and shall change its state only along the transitions of Appendix C.

**Acceptance Criteria:**

- AC-1: A transfer is created in CREATED and within the creation moves to AWAITING_PIN; both states are recorded (REQ-028).
- AC-2: AWAITING_PIN moves to PENDING after a correct PIN, or to CANCELED when the PIN is locked or the transfer expires.
- AC-3: PENDING moves to COMPLETED or to FAILED.
- AC-4: COMPLETED, FAILED and CANCELED are final: no transition leaves them.
- AC-5: Any other transition is impossible.

#### REQ-019 · Transition control

**ID:** REQ-019\
**Epic:** EPIC-03 Transfer life cycle\
**Feature:** Transition control\
**Type:** BR\
**Priority:** High\
**Source:** UR-08, UR-11

**Requirement:** The system shall apply a change of the state of a transfer only if the transfer is still in the expected state and has the expected version; otherwise the change shall have no effect.

**Acceptance Criteria:**

- AC-1: Of two concurrent attempts to move the same transfer from PENDING to COMPLETED exactly one is applied.
- AC-2: An attempt to change a transfer in a final state changes nothing: neither the state, nor the ledger, nor the balances.
- AC-3: Each applied change increases the version of the transfer by 1.

#### REQ-020 · Confirmation with the PIN

**ID:** REQ-020\
**Epic:** EPIC-03 Transfer life cycle\
**Feature:** Confirmation with the PIN\
**Type:** FR\
**Priority:** High\
**Source:** UR-06

**Requirement:** The system shall accept the PIN for a transfer in the state AWAITING_PIN and start processing after a correct PIN (endpoint POST /api/transfers/{id}/confirm).

**Preconditions:** The transfer is in the state AWAITING_PIN.

**Acceptance Criteria:**

- AC-1: A correct PIN moves the transfer to PENDING (REQ-021) and starts processing.
- AC-2: A wrong PIN is answered with 422 PIN_INVALID with details.attemptsLeft; the transfer stays in AWAITING_PIN and no money moves.
- AC-3: When the PIN becomes locked (REQ-006) the response is 423 PIN_LOCKED and the transfer moves to CANCELED.
- AC-4: For a transfer in any other state the response is defined by REQ-041.
- AC-5: A request without the PIN is rejected with 400 VALIDATION_ERROR.

#### REQ-021 · Committing PENDING before processing

**ID:** REQ-021\
**Epic:** EPIC-03 Transfer life cycle\
**Feature:** Visible pending state\
**Type:** BR\
**Priority:** High\
**Source:** UR-08

**Requirement:** After a correct PIN the system shall commit the transition AWAITING_PIN → PENDING in a separate transaction before the money is processed, so that the state PENDING is visible to the customer and to other requests (ADR-001).

**Acceptance Criteria:**

- AC-1: While processing is delayed (REQ-067), the status request returns PENDING and the history shows the operation with the status PENDING.
- AC-2: If the service stops after this commit, the transfer remains PENDING and no ledger entries exist for it.
- AC-3: The transition is recorded as a status change (REQ-028).
- AC-4: This transaction creates no ledger entries and changes no balance.

#### REQ-022 · Transfer processing

**ID:** REQ-022\
**Epic:** EPIC-03 Transfer life cycle\
**Feature:** Processing\
**Type:** FR\
**Priority:** High\
**Source:** UR-06, UR-11

**Requirement:** The system shall process a pending transfer in a single transaction: lock both accounts in a fixed order, check the funds (REQ-023), change the balances, write the ledger entries (REQ-029), record the status change, store the response of the idempotency key and create the outbox event (REQ-048).

**Acceptance Criteria:**

- AC-1: On success the status is COMPLETED, the balance of the source account decreased by the amount and the balance of the destination account increased by the amount.
- AC-2: Exactly two ledger entries are written for the transfer.
- AC-3: The status, the ledger entries and the outbox event are committed together.
- AC-4: A failure at any step cancels the whole transaction (REQ-034).
- AC-5: Both accounts are always locked in the same order, regardless of the direction of the transfer (REQ-043).

#### REQ-023 · Final funds check

**ID:** REQ-023\
**Epic:** EPIC-03 Transfer life cycle\
**Feature:** Final funds check\
**Type:** BR\
**Priority:** High\
**Source:** UR-07

**Requirement:** During processing, under the lock of the source account, the system shall check the funds again and finish the transfer as FAILED if they are not sufficient.

**Acceptance Criteria:**

- AC-1: If the funds are sufficient, processing continues.
- AC-2: If the balance fell below the amount after the creation (for example because of another transfer), the status becomes FAILED with failureReason INSUFFICIENT_FUNDS.
- AC-3: A FAILED transfer has no ledger entries and changes no balance; the outbox event of the failure is created (REQ-048).
- AC-4: The decision is taken under the lock, so two transfers cannot spend the same money.

#### REQ-024 · Confirmation response

**ID:** REQ-024\
**Epic:** EPIC-03 Transfer life cycle\
**Feature:** Confirmation response\
**Type:** FR\
**Priority:** High\
**Source:** UR-08

**Requirement:** The system shall answer the confirmation request with the final status if processing is finished within 5 seconds (P-08), and with the status PENDING otherwise.

**Acceptance Criteria:**

- AC-1: If processing finished within 5 seconds, the response is 200 with the status COMPLETED or FAILED.
- AC-2: Otherwise the response is 200 with the status PENDING.
- AC-3: A later status request returns the final status.
- AC-4: The response never contains COMPLETED before the completion is committed.

#### REQ-025 · Transfer status query

**ID:** REQ-025\
**Epic:** EPIC-03 Transfer life cycle\
**Feature:** Status query\
**Type:** FR\
**Priority:** High\
**Source:** UR-08

**Requirement:** The system shall return the current state of a transfer to its owner (endpoint GET /api/transfers/{id}).

**Acceptance Criteria:**

- AC-1: The response contains id, status, amountMinor, currency and failureReason (empty unless the status is FAILED or CANCELED).
- AC-2: failureReason takes one of the values INSUFFICIENT_FUNDS, PIN_LOCKED, EXPIRED, SYSTEM_ERROR.
- AC-3: The transfer of another customer and an unknown identifier are answered with 404 NOT_FOUND (REQ-007).

#### REQ-026 · Recovery of stuck pending transfers

**ID:** REQ-026\
**Epic:** EPIC-03 Transfer life cycle\
**Feature:** Recovery\
**Type:** FR\
**Priority:** High\
**Source:** UR-08, UR-11

**Requirement:** A background process of the system shall find transfers that are in PENDING for longer than 30 seconds (P-09) and finish their processing exactly once (ADR-001).

**Acceptance Criteria:**

- AC-1: After the service stops between the commit of PENDING and the processing and starts again, the transfer reaches COMPLETED or FAILED within 60 seconds after the start.
- AC-2: However many times processing is attempted, a transfer has exactly one pair of ledger entries.
- AC-3: A transfer that is in PENDING for less than the threshold is not touched.
- AC-4: Two recovery runs at the same time produce one effect (REQ-019).
- AC-5: A status change made by recovery is recorded with the source RECOVERY (REQ-028).

#### REQ-027 · Expiry of unconfirmed transfers

**ID:** REQ-027\
**Epic:** EPIC-03 Transfer life cycle\
**Feature:** Expiry\
**Type:** FR\
**Priority:** Low\
**Source:** UR-08

**Requirement:** The system shall cancel a transfer that stays in AWAITING_PIN for longer than 10 minutes (P-07).

**Acceptance Criteria:**

- AC-1: After 10 minutes the transfer becomes CANCELED with failureReason EXPIRED.
- AC-2: Confirmation of an expired transfer is answered with 409 TRANSFER_STATE_INVALID.
- AC-3: Expiry does not create ledger entries and does not change balances.
- AC-4: Expired transfers are not counted in the daily total (REQ-016).

#### REQ-028 · Transfer audit trail

**ID:** REQ-028\
**Epic:** EPIC-03 Transfer life cycle\
**Feature:** Audit trail\
**Type:** DR\
**Priority:** High\
**Source:** UR-11

**Requirement:** The system shall record every change of the state of a transfer as an event with the fields: sequence number, transfer identifier, previous status (empty for the first), new status, amount, source (API, RECOVERY, EXPIRY, SYSTEM), time and details.

**Acceptance Criteria:**

- AC-1: For a completed transfer the events are in this order: → CREATED, CREATED → AWAITING_PIN, AWAITING_PIN → PENDING, PENDING → COMPLETED.
- AC-2: An event is stored in the same transaction as the change of the state.
- AC-3: Events cannot be changed or deleted.
- AC-4: The events of a transfer are ordered by the sequence number, which grows with every event.

### 3.4 EPIC-04 Ledger and financial integrity

Double entry, entry format, immutability, balance, opening balances, atomicity, consistency check.

#### REQ-029 · Double-entry ledger

**ID:** REQ-029\
**Epic:** EPIC-04 Ledger and financial integrity\
**Feature:** Double entry\
**Type:** BR\
**Priority:** High\
**Source:** UR-11, UR-17

**Requirement:** For every COMPLETED transfer the system shall write exactly two ledger entries: a DEBIT entry on the source account and a CREDIT entry on the destination account, with the same amount and currency, belonging to one journal entry of the kind TRANSFER that refers to the transfer (invariant INV-1).

**Acceptance Criteria:**

- AC-1: A completed transfer of an amount N has exactly two ledger entries: DEBIT N and CREDIT N.
- AC-2: For every transfer the total of CREDIT entries equals the total of DEBIT entries.
- AC-3: Transfers in the states AWAITING_PIN, PENDING, FAILED and CANCELED have no ledger entries.
- AC-4: The entries are written in the same transaction as the status COMPLETED.
- AC-5: A transfer has at most one journal entry; a second one for the same transfer is rejected by the data store.

#### REQ-030 · Ledger entry format

**ID:** REQ-030\
**Epic:** EPIC-04 Ledger and financial integrity\
**Feature:** Ledger entry format\
**Type:** DR\
**Priority:** High\
**Source:** UR-17

**Requirement:** A ledger entry shall contain: identifier, journal entry identifier, account identifier, entry type (DEBIT or CREDIT), amount, currency and creation time. The amount shall be a positive integer of minor units; the direction is expressed only by the entry type (invariant INV-4, ADR-002).

**Acceptance Criteria:**

- AC-1: An entry with an amount equal to or less than zero is rejected by the data store itself, also when it is inserted directly.
- AC-2: An entry type other than DEBIT or CREDIT is rejected by the data store.
- AC-3: No signed amounts are stored in the ledger.
- AC-4: A DEBIT entry decreases and a CREDIT entry increases the balance of a customer account.

#### REQ-031 · Ledger immutability

**ID:** REQ-031\
**Epic:** EPIC-04 Ledger and financial integrity\
**Feature:** Immutability\
**Type:** BR\
**Priority:** High\
**Source:** UR-17

**Requirement:** The system shall not allow changing or deleting ledger entries; a correction shall be made only by new entries (invariant INV-3).

**Acceptance Criteria:**

- AC-1: An attempt to change an entry is rejected.
- AC-2: An attempt to delete an entry is rejected.
- AC-3: The rejection also holds for direct access to the data store with the credentials used by the application.
- AC-4: The entries and their content are the same before and after a restart of the system.

#### REQ-032 · Balance equals the ledger

**ID:** REQ-032\
**Epic:** EPIC-04 Ledger and financial integrity\
**Feature:** Balance equals the ledger\
**Type:** BR\
**Priority:** High\
**Source:** UR-11, UR-17

**Requirement:** The balance of every account shall always equal the total of its CREDIT entries minus the total of its DEBIT entries (invariant INV-2).

**Acceptance Criteria:**

- AC-1: After every automated test run the balance of every account equals the total of its ledger entries.
- AC-2: The equality holds after a series of concurrent transfers (REQ-043).
- AC-3: The balance returned by the interface (REQ-008) equals the same total.
- AC-4: A deviation can be detected and reported (REQ-036).

#### REQ-033 · Opening balances

**ID:** REQ-033\
**Epic:** EPIC-04 Ledger and financial integrity\
**Feature:** Opening balances\
**Type:** DR\
**Priority:** Medium\
**Source:** UR-15, UR-17

**Requirement:** The opening balance of an account shall be created as a journal entry of the kind OPENING_BALANCE with ledger entries from the technical account SYSTEM_FUNDING of the currency of the account (SYSTEM_FUNDING_KZT for tenge), so that the total of all entries of all accounts, technical ones included, is zero. An opening balance is not a transfer: no transfer is created for it and it is never shown in a history.

**Acceptance Criteria:**

- AC-1: Creating an account with an opening balance of 100000 minor units writes one journal entry of the kind OPENING_BALANCE with a DEBIT of 100000 on SYSTEM_FUNDING and a CREDIT of 100000 on the account.
- AC-2: The technical account is not shown in any list of accounts and cannot be found as a recipient.
- AC-3: The total of CREDIT minus DEBIT over all accounts, technical ones included, is zero after any test run.
- AC-4: Technical accounts may have a negative balance; the restriction of REQ-035 applies to customer accounts only.
- AC-5: Creating an account with an opening balance creates no transfer; the history of the account (REQ-044) does not contain it.

#### REQ-034 · Atomicity

**ID:** REQ-034\
**Epic:** EPIC-04 Ledger and financial integrity\
**Feature:** Atomicity\
**Type:** BR\
**Priority:** High\
**Source:** UR-11

**Requirement:** The processing of a transfer shall be applied completely or not at all: money shall never be written off without being credited.

**Acceptance Criteria:**

- AC-1: A failure injected after each step of processing (after the lock, after the change of the balances, after the first ledger entry, before the commit) leaves no ledger entries and no changed balances.
- AC-2: After such a failure the transfer stays PENDING and is finished later by recovery (REQ-026).
- AC-3: Other requests never see a state in which the source account is debited and the destination account is not yet credited.
- AC-4: A cancelled processing leaves no outbox event (REQ-048).

#### REQ-035 · Non-negative balance

**ID:** REQ-035\
**Epic:** EPIC-04 Ledger and financial integrity\
**Feature:** Non-negative balance\
**Type:** BR\
**Priority:** High\
**Source:** UR-07, UR-11

**Requirement:** The balance of a customer account shall never become negative.

**Acceptance Criteria:**

- AC-1: At no moment is the balance of a customer account below zero.
- AC-2: The rule holds under concurrent processing (REQ-043).
- AC-3: A transfer that would make the balance negative ends as FAILED with failureReason INSUFFICIENT_FUNDS.

#### REQ-036 · Consistency check

**ID:** REQ-036\
**Epic:** EPIC-04 Ledger and financial integrity\
**Feature:** Consistency check\
**Type:** FR\
**Priority:** Medium\
**Source:** UR-17

**Requirement:** In the test environment the system shall provide a check of the invariants INV-1, INV-2 and INV-3 for all accounts and transfers, which reports every violation with the identifier of the account or the transfer, the expected and the actual value.

**Acceptance Criteria:**

- AC-1: For consistent data the report is empty.
- AC-2: For data deliberately corrupted in the test environment the report names each violation with the identifier and the values.
- AC-3: The check does not change any data.

### 3.5 EPIC-05 Idempotency and concurrency

Idempotency keys, repeated and concurrent requests, concurrent transfers.

#### REQ-037 · Idempotency key is required

**ID:** REQ-037\
**Epic:** EPIC-05 Idempotency and concurrency\
**Feature:** Idempotency key\
**Type:** FR\
**Priority:** High\
**Source:** UR-08

**Requirement:** The system shall require the header Idempotency-Key for the creation of a transfer.

**Acceptance Criteria:**

- AC-1: A request without the header is rejected with 400 VALIDATION_ERROR (details.field = Idempotency-Key).
- AC-2: A key shorter than 1 or longer than 255 characters is rejected with 400 VALIDATION_ERROR.
- AC-3: Keys are separate for each customer: the same key of two customers does not conflict.
- AC-4: The key is stored together with the request in the same transaction as the transfer.

#### REQ-038 · Idempotent replay

**ID:** REQ-038\
**Epic:** EPIC-05 Idempotency and concurrency\
**Feature:** Replay\
**Type:** BR\
**Priority:** High\
**Source:** UR-08

**Requirement:** For a repeated request of the same customer with the same key and the same content the system shall return the stored original response and shall not create a new transfer.

**Acceptance Criteria:**

- AC-1: The second identical request returns the same status code and the same body, including the same transfer identifier.
- AC-2: After two identical requests there is exactly one transfer and no additional ledger entries.
- AC-3: The replayed response is the original one (status AWAITING_PIN); the current state is available by the status query (REQ-025).
- AC-4: If the original request failed before it was committed (for example because of a server error), the key is not stored and a repeat is processed as a new request.

#### REQ-039 · Key reuse with a different request

**ID:** REQ-039\
**Epic:** EPIC-05 Idempotency and concurrency\
**Feature:** Key reuse\
**Type:** BR\
**Priority:** High\
**Source:** UR-08

**Requirement:** The system shall reject a request that uses a key already used for a request with different content.

**Acceptance Criteria:**

- AC-1: The same key with a different amount, recipient, source account, currency or comment is rejected with 422 IDEMPOTENCY_KEY_REUSED.
- AC-2: No new transfer is created and the original transfer is not changed.

#### REQ-040 · Concurrent identical requests

**ID:** REQ-040\
**Epic:** EPIC-05 Idempotency and concurrency\
**Feature:** Concurrent identical requests\
**Type:** BR\
**Priority:** High\
**Source:** UR-08

**Requirement:** When several identical requests with the same key arrive at the same time, the system shall create exactly one transfer.

**Acceptance Criteria:**

- AC-1: After 20 simultaneous identical requests there is exactly one transfer.
- AC-2: Each response is either the original response (201) or 409 REQUEST_IN_PROGRESS; no response is a server error.
- AC-3: After the first request has finished, a repeat returns the original response.

#### REQ-041 · Idempotent confirmation

**ID:** REQ-041\
**Epic:** EPIC-05 Idempotency and concurrency\
**Feature:** Idempotent confirmation\
**Type:** BR\
**Priority:** High\
**Source:** UR-08

**Requirement:** The system shall process the confirmation of a transfer only once, and shall not process a confirmation of a transfer that is not in AWAITING_PIN.

**Acceptance Criteria:**

- AC-1: A confirmation of a transfer in PENDING, COMPLETED or FAILED is answered with 409 TRANSFER_ALREADY_CONFIRMED with the current state in details.status.
- AC-2: A confirmation of a CANCELED transfer is answered with 409 TRANSFER_STATE_INVALID.
- AC-3: In these cases the PIN is not checked and the counter of wrong PIN entries is not changed.
- AC-4: Of 20 simultaneous confirmations of one transfer exactly one is processed; there is exactly one pair of ledger entries; the others are answered with 409 TRANSFER_ALREADY_CONFIRMED.

#### REQ-042 · Retention of idempotency keys

**ID:** REQ-042\
**Epic:** EPIC-05 Idempotency and concurrency\
**Feature:** Key retention\
**Type:** DR\
**Priority:** Low\
**Source:** UR-08

**Requirement:** The system shall keep an idempotency key with the stored response for 24 hours (P-10).

**Acceptance Criteria:**

- AC-1: Within 24 hours a repeated request returns the stored response.
- AC-2: After 24 hours the same key is treated as a new request.
- AC-3: Removal of an expired key does not remove or change the transfer.

#### REQ-043 · Concurrent transfers from one account

**ID:** REQ-043\
**Epic:** EPIC-05 Idempotency and concurrency\
**Feature:** Concurrent transfers\
**Type:** BR\
**Priority:** High\
**Source:** UR-11

**Requirement:** The system shall process concurrent transfers correctly: without a negative balance, without a lost update, without a double write-off and without a deadlock.

**Acceptance Criteria:**

- AC-1: With a balance of 1000 units and 10 simultaneously confirmed transfers of 200 units from the same account, exactly 5 transfers are COMPLETED, 5 are FAILED with INSUFFICIENT_FUNDS and the balance is 0.
- AC-2: In every case the balance equals the opening balance minus the amounts of the completed transfers (no lost update).
- AC-3: At least 20 transfers from A to B and 20 from B to A at the same time all finish as COMPLETED or FAILED within 10 seconds, without a deadlock.
- AC-4: After the series the invariants INV-1 – INV-4 hold.
- AC-5: Contention does not produce server errors visible to the customer.

### 3.6 EPIC-06 Transaction history

Listing, filters, pagination, content, consistency with the ledger.

#### REQ-044 · History listing and filters

**ID:** REQ-044\
**Epic:** EPIC-06 Transaction history\
**Feature:** History listing\
**Type:** FR\
**Priority:** High\
**Source:** UR-04, UR-09

**Requirement:** The system shall return the operations of an account with an optional filter (endpoint GET /api/accounts/{id}/transactions with the parameters type, page and size).

**Acceptance Criteria:**

- AC-1: The filter type takes ALL (default), SENT or RECEIVED; another value is rejected with 400 VALIDATION_ERROR.
- AC-2: SENT contains the operations where the account is the source; RECEIVED where it is the destination.
- AC-3: The operations are sorted by the creation time of the transfer, the newest first; operations with the same time are sorted by the identifier in the descending order.
- AC-4: A filter without results is answered with 200, an empty list and hasNext = false.

#### REQ-045 · Pagination

**ID:** REQ-045\
**Epic:** EPIC-06 Transaction history\
**Feature:** Pagination\
**Type:** FR\
**Priority:** High\
**Source:** UR-09

**Requirement:** The system shall return the history in pages: the page number starts at 0, the page size is 20 by default and at most 100 (P-11).

**Acceptance Criteria:**

- AC-1: A size above 100 or a negative page or size is rejected with 400 VALIDATION_ERROR.
- AC-2: For unchanged data consecutive pages contain no duplicates and no gaps.
- AC-3: hasNext is true if and only if there are more operations after the page.
- AC-4: A page after the last one is answered with 200, an empty list and hasNext = false.

#### REQ-046 · History item content

**ID:** REQ-046\
**Epic:** EPIC-06 Transaction history\
**Feature:** History item\
**Type:** DR\
**Priority:** Medium\
**Source:** UR-09

**Requirement:** Each history item shall contain: id, type (SENT or RECEIVED), counterparty, amountMinor, currency, status and createdAt.

**Acceptance Criteria:**

- AC-1: The sender sees the transfers in the states PENDING, COMPLETED and FAILED.
- AC-2: The recipient sees only COMPLETED transfers.
- AC-3: Transfers in AWAITING_PIN and CANCELED are not shown.
- AC-4: The amount of an item is positive; the direction is given by type.
- AC-5: The counterparty is shown with the phone number masked: only the last four digits are visible.

#### REQ-047 · History consistent with the ledger

**ID:** REQ-047\
**Epic:** EPIC-06 Transaction history\
**Feature:** Consistency of history\
**Type:** BR\
**Priority:** High\
**Source:** UR-11

**Requirement:** The history shall agree with the ledger and shall not change when it is opened again.

**Acceptance Criteria:**

- AC-1: Every COMPLETED item has ledger entries with the same amount on the same account.
- AC-2: For an account whose balance results from the opening balance and transfers, the balance equals the opening balance plus the RECEIVED completed amounts minus the SENT completed amounts.
- AC-3: Repeated requests of the same page without changes of the data return the same items in the same order.
- AC-4: When a PENDING item becomes COMPLETED or FAILED, its identifier and its position do not change.

### 3.7 EPIC-07 Events and core banking integration

Outbox, event publication, idempotent consumers, notifications, core banking port, failure handling.

#### REQ-048 · Outbox event with the outcome

**ID:** REQ-048\
**Epic:** EPIC-07 Events and core banking integration\
**Feature:** Outbox\
**Type:** BR\
**Priority:** High\
**Source:** UR-18

**Requirement:** The system shall store an event about the final outcome of a transfer (COMPLETED or FAILED) in the same transaction as the outcome.

**Acceptance Criteria:**

- AC-1: Every COMPLETED and every FAILED transfer has exactly one event.
- AC-2: If the transaction is cancelled, no event is stored.
- AC-3: A new event has the state NEW and becomes PUBLISHED after it was published (REQ-049).
- AC-4: There is never an outcome without an event, or an event without an outcome.

#### REQ-049 · Event publication

**ID:** REQ-049\
**Epic:** EPIC-07 Events and core banking integration\
**Feature:** Event publication\
**Type:** FR\
**Priority:** High\
**Source:** UR-18

**Requirement:** The system shall publish the stored events to the event stream (topic banking.transfers) at least once, with the transfer identifier as the key of the message.

**Acceptance Criteria:**

- AC-1: Every stored event is published; the event contains eventId, eventType (TransferCompleted or TransferFailed), transferId, status, amountMinor, currency, fromAccountId, toAccountId, occurredAt and schemaVersion.
- AC-2: When the event stream is unavailable and becomes available again, the events are published afterwards and none is lost.
- AC-3: Events of one transfer are delivered in the order of their creation.
- AC-4: A repeated publication carries the same eventId.
- AC-5: An event contains no PIN, password, token or full account number.

#### REQ-050 · Idempotent consumers

**ID:** REQ-050\
**Epic:** EPIC-07 Events and core banking integration\
**Feature:** Idempotent consumers\
**Type:** BR\
**Priority:** High\
**Source:** UR-18

**Requirement:** Every consumer of the events shall process an event with the same eventId only once, even if the event is delivered several times.

**Acceptance Criteria:**

- AC-1: An event delivered twice creates one notification and one chain of posting attempts.
- AC-2: The consumer keeps a record of the processed events.
- AC-3: A restart of a consumer during processing does not lead to a repeated effect.
- AC-4: A message that cannot be processed after the retries is moved to a dead-letter topic and does not block other messages.

#### REQ-051 · Customer notification

**ID:** REQ-051\
**Epic:** EPIC-07 Events and core banking integration\
**Feature:** Notification\
**Type:** FR\
**Priority:** Medium\
**Source:** UR-12

**Requirement:** For every TransferCompleted event the system shall create a notification record for the sender and one for the recipient.

**Acceptance Criteria:**

- AC-1: One notification of each of the two customers is created per completed transfer.
- AC-2: A duplicate event creates no additional notification (REQ-050).
- AC-3: A failure of the notification does not change the status of the transfer.
- AC-4: A notification contains the transfer identifier, the text and the creation time; no external channel is used.

#### REQ-052 · Core banking port

**ID:** REQ-052\
**Epic:** EPIC-07 Events and core banking integration\
**Feature:** Core banking port\
**Type:** NFR\
**Priority:** High\
**Source:** UR-16, UR-25

**Requirement (architectural constraint):** The system shall integrate with the core banking system only through an abstraction (the core banking port) that the transfer logic depends on; the core banking system (Colvir) shall be simulated by a mock implementation behind it.

**Acceptance Criteria:**

- AC-1: Replacing the implementation behind the port does not require changes in the domain and application layers (verified by REQ-076).
- AC-2: The mock supports the modes SUCCESS, DELAY, ERROR_500, TIMEOUT (no answer) and DUPLICATE (the same response twice).
- AC-3: A posting carries the transfer identifier as the external reference, so that a repeated posting of the same transfer is recognised.

#### REQ-053 · Core synchronization status

**ID:** REQ-053\
**Epic:** EPIC-07 Events and core banking integration\
**Feature:** Synchronization status\
**Type:** FR\
**Priority:** High\
**Source:** UR-16

**Requirement:** The system shall keep for every COMPLETED transfer the status of its posting to the core banking system: NOT_SYNCED, RETRYING, SYNCED or FAILED.

**Acceptance Criteria:**

- AC-1: At completion the status is NOT_SYNCED.
- AC-2: After a successful posting the status is SYNCED.
- AC-3: After a temporary failure the status is RETRYING.
- AC-4: After the attempts are exhausted the status is FAILED.
- AC-5: The status is available to the QA Engineer through the test interface (REQ-064) and is not shown to the customer.

#### REQ-054 · Core banking failure handling

**ID:** REQ-054\
**Epic:** EPIC-07 Events and core banking integration\
**Feature:** Failure handling\
**Type:** FR\
**Priority:** High\
**Source:** UR-16

**Requirement:** When the core banking system does not answer or answers with an error, the system shall repeat the posting up to 5 times with an increasing delay (P-13); a missing answer shall be treated as an unknown result and not as a failure.

**Acceptance Criteria:**

- AC-1: A timeout or an error 5xx sets the status RETRYING and leads to a new attempt.
- AC-2: After 5 unsuccessful attempts the status is FAILED and the event is moved to a dead-letter topic.
- AC-3: In the mode TIMEOUT, where the mock has accepted the posting but has not answered, the mock records exactly one posting after all attempts.
- AC-4: In the mode DUPLICATE the second response is recognised as a repeat and the posting is counted once.

#### REQ-055 · Transfer result is independent of core banking

**ID:** REQ-055\
**Epic:** EPIC-07 Events and core banking integration\
**Feature:** Independence of core banking\
**Type:** BR\
**Priority:** High\
**Source:** UR-11

**Requirement:** The outcome of a transfer for the customer shall not depend on the availability of the core banking system.

**Acceptance Criteria:**

- AC-1: With the mock in the modes ERROR_500 or TIMEOUT a transfer still reaches COMPLETED within the time of REQ-024.
- AC-2: The balance and the history of the customer do not depend on the synchronization status.
- AC-3: After the mock returns to the mode SUCCESS the transfers in RETRYING reach SYNCED by themselves, and the transfers in FAILED reach SYNCED after their dead-letter events are replayed; no action of the customer is needed.

### 3.8 EPIC-08 Mobile client interface

Screens, absence of banking rules on the client, states, pending, duplicate protection, identifiers.

#### REQ-056 · Screens and navigation

**ID:** REQ-056\
**Epic:** EPIC-08 Mobile client interface\
**Feature:** Screens and navigation\
**Type:** UI\
**Priority:** High\
**Source:** UR-01, UR-02, UR-03, UR-05, UR-06, UR-09

**Requirement:** The mobile client shall provide four screens: sign-in with PIN, dashboard, money transfer (form, PIN confirmation, result) and transaction history.

**Acceptance Criteria:**

- AC-1: The sign-in screen has a phone number field, a password field and the button «Sign in»; the PIN screen has a keypad of ten digits, a delete key and an indicator of four positions.
- AC-2: The dashboard shows the greeting, the balance card with the masked account number, the button «Send», the latest operations and the link «View all».
- AC-3: The transfer screen has the form (recipient, amount, comment, button «Continue»), then the PIN confirmation, then the result.
- AC-4: The history screen has the filters «All», «Sent», «Received» and the list of operations.
- AC-5: After the sign-in and the PIN the dashboard opens; «Send» opens the transfer; «View all» opens the history; from the transfer result and from the history the customer returns to the dashboard.

#### REQ-057 · No banking rules on the client

**ID:** REQ-057\
**Epic:** EPIC-08 Mobile client interface\
**Feature:** Rules on the backend only\
**Type:** BR\
**Priority:** High\
**Source:** UR-11, UR-14

**Requirement:** The mobile client shall check only the format of the input and shall show the decisions of the backend; it shall not decide about funds, limits, the correctness of the PIN or the state of a transfer.

**Acceptance Criteria:**

- AC-1: The client checks only the format: fields are not empty, the phone number and the PIN have the allowed characters, the amount has at most two decimal digits.
- AC-2: The client sends a request of a valid format also when the amount exceeds the balance or a limit, and shows the answer of the backend.
- AC-3: The same request sent directly to the interface of the backend, bypassing the client, is rejected with the same code.
- AC-4: Balances and amounts are shown as received from the backend; after a transfer the client requests the data again and does not calculate the balance itself.

#### REQ-058 · Screen states

**ID:** REQ-058\
**Epic:** EPIC-08 Mobile client interface\
**Feature:** Screen states\
**Type:** UI\
**Priority:** High\
**Source:** UR-10

**Requirement:** Every screen shall implement the states described in the UI package, including loading, empty, error and the states caused by the answers of the backend.

**Acceptance Criteria:**

- AC-1: Sign-in: initial, loading, wrong data (INVALID_CREDENTIALS), locked (ACCOUNT_LOCKED), no network.
- AC-2: PIN: creation, confirmation mismatch, wrong PIN with the number of remaining entries, locked PIN.
- AC-3: Dashboard: loading, loaded, no operations, refreshing, error with «Retry», notice that the data may be outdated.
- AC-4: Transfer: empty form, format error, creating, insufficient funds, recipient not found, transfer to oneself, limit exceeded, awaiting PIN, wrong PIN, locked PIN, processing, completed, failed, status being verified.
- AC-5: History: loading, loaded, no operations, no operations for the filter, loading the next page, error of the next page with «Retry», error with «Retry».
- AC-6: The answer 401 TOKEN_EXPIRED on any screen returns the customer to the sign-in; the entered but not sent data of a transfer is not kept.
- AC-7: The action «Retry» is offered only where a repeat cannot create a second operation.

#### REQ-059 · Pending and unknown result

**ID:** REQ-059\
**Epic:** EPIC-08 Mobile client interface\
**Feature:** Pending and unknown result\
**Type:** UI\
**Priority:** High\
**Source:** UR-08

**Requirement:** For a transfer in the state PENDING the client shall show the processing state and query the status every 2 seconds for up to 60 seconds (P-14); for an unknown result it shall show the state «status being verified» and shall not create a new transfer.

**Acceptance Criteria:**

- AC-1: When the confirmation response contains PENDING, the screen «Operation is being processed» is shown and the status is queried every 2 seconds.
- AC-2: When the final status is received, the result screen of this status is shown.
- AC-3: When the polling time is over, or a network error or a timeout occurs after the confirmation was sent, the screen «Verifying the status» with the button «Check status» is shown.
- AC-4: The button «Check status» queries the status (REQ-025) and does not send the transfer again.
- AC-5: No new transfer is created automatically in any of these cases.

#### REQ-060 · Protection against duplicate submission

**ID:** REQ-060\
**Epic:** EPIC-08 Mobile client interface\
**Feature:** Duplicate submission\
**Type:** UI\
**Priority:** High\
**Source:** UR-08

**Requirement:** The client shall prevent a duplicate submission of an operation and shall reuse the idempotency key when it repeats the same request.

**Acceptance Criteria:**

- AC-1: Buttons that send a request are disabled while the request is running.
- AC-2: Two taps within 300 milliseconds send one request.
- AC-3: A repeat of the creation request after a network failure uses the same idempotency key.
- AC-4: A new idempotency key is generated for a new transfer form after the previous transfer has finished or the form was left.

#### REQ-061 · Identifier contract

**ID:** REQ-061\
**Epic:** EPIC-08 Mobile client interface\
**Feature:** Identifier contract\
**Type:** UI\
**Priority:** High\
**Source:** UR-19

**Requirement:** Every element listed in the identifier contract shall have the identifier given there; the identifiers shall be the same on Android and iOS.

**Acceptance Criteria:**

- AC-1: Each identifier of the contract (identifiers.csv) is found by the automation on Android.
- AC-2: Each identifier of the contract is found by the automation on iOS.
- AC-3: The identifiers do not depend on the language of the interface.
- AC-4: Text elements give the shown text without additions.
- AC-5: The fields of the password and the PIN give no entered value.

#### REQ-062 · Money display

**ID:** REQ-062\
**Epic:** EPIC-08 Mobile client interface\
**Feature:** Money display\
**Type:** UI\
**Priority:** Medium\
**Source:** UR-03

**Requirement:** The client shall show an amount with the currency, formatted by the locale from the minor units, and with a sign for operations.

**Acceptance Criteria:**

- AC-1: An amount of 284750 minor units in a currency with two decimal digits is shown as 2,847.50 or 2 847,50 according to the locale, with the currency.
- AC-2: A sent operation is shown with a minus, a received one with a plus; the sign is not replaced by the colour.
- AC-3: Amounts are never rounded.

#### REQ-063 · Sensitive data on the client

**ID:** REQ-063\
**Epic:** EPIC-08 Mobile client interface\
**Feature:** Sensitive data\
**Type:** NFR\
**Priority:** High\
**Source:** UR-02

**Requirement:** The client shall protect the password, the PIN and the access token.

**Acceptance Criteria:**

- AC-1: The password and the PIN are masked on the screen.
- AC-2: The password and the PIN are not written to logs, to crash reports or to analytics.
- AC-3: The password and the PIN are not stored on the device.
- AC-4: The access token is stored in the secure storage of the platform and is removed at the sign-out and at the expiry.

### 3.9 EPIC-09 Test control and observability

Test Control API, reset, seed, failure modes, network faults, seeded defects, logs and metrics.

#### REQ-064 · Test Control API availability

**ID:** REQ-064\
**Epic:** EPIC-09 Test control and observability\
**Feature:** Test Control API\
**Type:** FR\
**Priority:** High\
**Source:** UR-15

**Requirement:** The system shall provide in the test environment a Test Control interface (endpoints under /test), which is not available in any other environment.

**Acceptance Criteria:**

- AC-1: In the test profile the endpoints /test/reset, /test/seed, /test/failures, /test/consistency and /test/transfers/{id} are available.
- AC-2: In any other profile the same endpoints are answered with 404.
- AC-3: A request to the interface requires a shared test secret in a header; without it the response is 401.
- AC-4: /test/transfers/{id} returns, besides the data of REQ-025, the synchronization status of REQ-053.

#### REQ-065 · Reset

**ID:** REQ-065\
**Epic:** EPIC-09 Test control and observability\
**Feature:** Reset\
**Type:** FR\
**Priority:** High\
**Source:** UR-15

**Requirement:** The system shall bring itself to a known baseline state on the request POST /test/reset.

**Acceptance Criteria:**

- AC-1: After the reset there are no customers, accounts, transfers, ledger entries, idempotency keys, events or notifications except the technical accounts.
- AC-2: The counters of failed sign-ins, wrong PIN entries and the request rate are zero.
- AC-3: All failure modes of REQ-067 are in their default state.
- AC-4: Events that were created before the reset have no effect after it.
- AC-5: The reset completes within 10 seconds.

#### REQ-066 · Seed

**ID:** REQ-066\
**Epic:** EPIC-09 Test control and observability\
**Feature:** Seed\
**Type:** FR\
**Priority:** High\
**Source:** UR-15

**Requirement:** The system shall create customers with accounts and given opening balances on the request POST /test/seed.

**Acceptance Criteria:**

- AC-1: For each customer of the request (phone number, password, optional PIN, opening balance, optional flags) a customer and an account are created; the response contains the identifiers.
- AC-2: The opening balance is created by ledger entries (REQ-033); the balance equals the total of the entries.
- AC-3: A phone number that already exists is rejected with 409.
- AC-4: The flags ACCOUNT_LOCKED and PIN_LOCKED create customers in the corresponding state.

#### REQ-067 · Failure modes

**ID:** REQ-067\
**Epic:** EPIC-09 Test control and observability\
**Feature:** Failure modes\
**Type:** FR\
**Priority:** High\
**Source:** UR-16

**Requirement:** The system shall provide switchable failure modes (request POST /test/failures): a delay between the commit of PENDING and the processing; a failure at a given step of processing (after the lock, after the balances, after the first ledger entry, before the commit); a stop of the processing after the commit of PENDING; the mode of the core banking mock (REQ-052); a failure of the notification.

**Acceptance Criteria:**

- AC-1: Each mode can be switched on and off by an automated test.
- AC-2: A mode affects only the operations that start after it was switched on.
- AC-3: The delay makes the state PENDING observable (REQ-021).
- AC-4: A failure at a step leads to the cancellation described in REQ-034.
- AC-5: The reset (REQ-065) switches all modes off.

#### REQ-068 · Network fault injection

**ID:** REQ-068\
**Epic:** EPIC-09 Test control and observability\
**Feature:** Network faults\
**Type:** FR\
**Priority:** Medium\
**Source:** UR-16

**Requirement:** The test environment shall provide controllable network faults (delay, connection cut) between the client and the backend and between the backend and its dependencies (database, event stream, core banking mock).

**Acceptance Criteria:**

- AC-1: A delay of 3 seconds on the way from the client to the backend makes the client show the loading state and, if the time is exceeded, the state of REQ-059.
- AC-2: A connection cut during the confirmation leads to the state «status being verified» and not to a second transfer.
- AC-3: The faults can be switched on and off by an automated test.
- AC-4: In the default state of the environment there are no faults.

#### REQ-069 · Seeded defect switches

**ID:** REQ-069\
**Epic:** EPIC-09 Test control and observability\
**Feature:** Seeded defects\
**Type:** FR\
**Priority:** Low\
**Source:** UR-16

**Requirement:** The test environment shall provide switches that deliberately introduce known defects: the idempotency check off, the account lock off, the final funds check off.

**Acceptance Criteria:**

- AC-1: All switches are off by default and are not available outside the test environment.
- AC-2: With each switch on, at least one automated test fails.
- AC-3: A document lists which test detects which defect.

#### REQ-070 · Logging and metrics

**ID:** REQ-070\
**Epic:** EPIC-09 Test control and observability\
**Feature:** Logging and metrics\
**Type:** NFR\
**Priority:** Medium\
**Source:** UR-24

**Requirement:** The system shall write structured logs with a correlation identifier, report its health and publish basic metrics.

**Acceptance Criteria:**

- AC-1: Every response contains the correlation identifier in the header X-Request-Id, and every log line of the request contains the same identifier.
- AC-2: Every change of the state of a transfer is logged with the transfer identifier, the previous and the new status.
- AC-3: Logs contain no passwords, PINs, tokens or full account numbers.
- AC-4: A health endpoint reports whether the service, the database and the event stream are available.
- AC-5: The metrics include the number of transfers by status, the processing time and the number of events not yet published.

### 3.10 EPIC-10 Security, reliability and maintainability

Error format, credential storage, transport, response time, restart safety, architecture, environment.

#### REQ-071 · Error format

**ID:** REQ-071\
**Epic:** EPIC-10 Security, reliability and maintainability\
**Feature:** Error format\
**Type:** DR\
**Priority:** High\
**Source:** UR-10

**Requirement:** Every error response shall be a JSON object with the fields code, message and details, where the code is taken from the catalog of Appendix B.

**Acceptance Criteria:**

- AC-1: Every error response has the fields code, message and details.
- AC-2: The HTTP status matches the catalog.
- AC-3: An unexpected error is answered with 500 INTERNAL_ERROR without a stack trace and without internal details.
- AC-4: An error of validation names the field in details.field.

#### REQ-072 · Credential storage

**ID:** REQ-072\
**Epic:** EPIC-10 Security, reliability and maintainability\
**Feature:** Credential storage\
**Type:** NFR\
**Priority:** High\
**Source:** UR-02

**Requirement:** The system shall store passwords and PINs only as salted hashes made with an algorithm designed for passwords.

**Acceptance Criteria:**

- AC-1: No password or PIN is stored in a readable form.
- AC-2: Hashes are not returned in any response and are not written to logs.
- AC-3: Two customers with the same PIN have different hashes.

#### REQ-073 · Transport security

**ID:** REQ-073\
**Epic:** EPIC-10 Security, reliability and maintainability\
**Feature:** Transport security\
**Type:** NFR\
**Priority:** Medium\
**Source:** UR-10

**Requirement:** Outside the local environment the system shall accept requests only over HTTPS and only with the token in the header Authorization.

**Acceptance Criteria:**

- AC-1: A request over plain HTTP outside the local environment is refused.
- AC-2: A token in the address of a request is not accepted.

#### REQ-074 · Response time

**ID:** REQ-074\
**Epic:** EPIC-10 Security, reliability and maintainability\
**Feature:** Response time\
**Type:** NFR\
**Priority:** Medium\
**Source:** UR-13

**Requirement:** For a single user in the reference environment, 95% of the requests of sign-in, accounts, history and transfer creation shall be answered within 1 second (P-15). The value is proposed by the author of the document (A-03).

**Acceptance Criteria:**

- AC-1: Of 100 sequential requests of each kind, at least 95 are answered within 1 second.
- AC-2: The response to the confirmation is limited by REQ-024.

#### REQ-075 · Restart safety

**ID:** REQ-075\
**Epic:** EPIC-10 Security, reliability and maintainability\
**Feature:** Restart safety\
**Type:** NFR\
**Priority:** High\
**Source:** UR-11

**Requirement:** A restart or a failure of the backend shall not lose or change committed data and shall not leave money half-moved.

**Acceptance Criteria:**

- AC-1: After a restart all committed transfers, ledger entries and balances are unchanged.
- AC-2: Transfers in PENDING are finished by recovery (REQ-026).
- AC-3: Events that were not yet published are published after the restart (REQ-049).
- AC-4: Access tokens remain valid after the restart until their expiry.

#### REQ-076 · Layered architecture

**ID:** REQ-076\
**Epic:** EPIC-10 Security, reliability and maintainability\
**Feature:** Layered architecture\
**Type:** NFR\
**Priority:** High\
**Source:** UR-25

**Requirement (architectural constraint):** The backend shall be divided into the layers domain, application, infrastructure and api. The domain layer shall not depend on frameworks, persistence or messaging; the application layer shall depend only on the domain; the layers api and infrastructure shall depend on the application layer. The project shall consist of the separate parts backend, mobile, QA automation, infrastructure and documentation.

**Acceptance Criteria:**

- AC-1: An automated architecture check fails if the domain layer uses a framework, persistence or messaging.
- AC-2: The layers have no cyclic dependencies.
- AC-3: Each part of the project is built and started separately.

#### REQ-077 · Replaceable integrations

**ID:** REQ-077\
**Epic:** EPIC-10 Security, reliability and maintainability\
**Feature:** Replaceable integrations\
**Type:** NFR\
**Priority:** Medium\
**Source:** UR-14, UR-25

**Requirement (architectural constraint):** The time source, the core banking system, the notification channel and the publication of events shall be accessed through abstractions and shall be replaceable without changes in the domain layer.

**Acceptance Criteria:**

- AC-1: Tests can control the time, so that the expiry (REQ-027) and the recovery (REQ-026) are checked without waiting.
- AC-2: The core banking system is replaced by a mock (REQ-052).
- AC-3: The notification channel is replaced by an implementation that records the notifications.

#### REQ-078 · Reproducible environment

**ID:** REQ-078\
**Epic:** EPIC-10 Security, reliability and maintainability\
**Feature:** Reproducible environment\
**Type:** NFR\
**Priority:** Medium\
**Source:** UR-22

**Requirement:** The whole system shall be started with one command in containers; the schema of the database shall be created from an empty database by versioned migrations.

**Acceptance Criteria:**

- AC-1: One command starts the base environment: the backend, the database, the event stream, the cache, the core banking mock and the network fault proxy.
- AC-2: The observability tools are started by a separate profile.
- AC-3: The images work on the processor architectures arm64 and amd64.
- AC-4: Starting from an empty database creates the whole schema by migrations without manual actions.

## 4. Verification

### 4.1 Product Acceptance Criteria

The product is considered accepted when:

- the acceptance criteria of all High-priority requirements are verified by automated tests and pass;
- the invariants INV-1 – INV-4 hold after the whole set of automated tests, including the concurrency and repeated-request tests;
- the main scenario «sign in → PIN → dashboard → transfer → PIN confirmation → history» passes on Android;
- the failure scenarios (REQ-021, REQ-026, REQ-034, REQ-054, REQ-059, REQ-067, REQ-068) pass;
- every switch of REQ-069 makes at least one test fail;
- the requirements, the identifier contract and the architectural decisions are available in the repository.

### 4.2 Traceability

Every requirement of this document refers to the user requirement of the URD in the field «Source»; the URD refers to the BRD. The table of Appendix D lists the requirements with their sources. The summary traceability matrix «requirement ↔ test ↔ defect» is issued as a separate document.

## Appendix A. Financial integrity invariants

The invariants must hold after every operation and after every test run.

| **ID**  | **Invariant**                                                                                                                                                      | **Requirements**  |
|---------|--------------------------------------------------------------------------------------------------------------------------------------------------------------------|-------------------|
| INV-1   | For every journal entry the total of CREDIT entries equals the total of DEBIT entries; a COMPLETED transfer has exactly one journal entry with exactly two entries | REQ-029, REQ-033  |
| INV-2   | The balance of every account equals the total of its CREDIT entries minus the total of its DEBIT entries                                                           | REQ-032, REQ-033  |
| INV-3   | Ledger entries cannot be changed or deleted                                                                                                                        | REQ-031           |
| INV-4   | The amount of a ledger entry is a positive integer; the direction is given only by the entry type                                                                  | REQ-030           |

The five principles of financial integrity of the BRD (BR-03) are covered as follows.

| **Principle**                          | **Requirements**                   | **Invariants**      |
|----------------------------------------|------------------------------------|---------------------|
| 1. Ledger as the source of information | REQ-029, REQ-030, REQ-031, REQ-033 | INV-1, INV-3, INV-4 |
| 2. Atomic transaction                  | REQ-022, REQ-034                   | INV-1               |
| 3. Idempotency                         | REQ-037 – REQ-042                  | INV-1               |
| 4. Concurrency                         | REQ-019, REQ-035, REQ-043          | INV-1, INV-2        |
| 5. Data consistency                    | REQ-032, REQ-036, REQ-047          | INV-2               |

## Appendix B. Error catalog

| **Code**                   | **HTTP**  | **Meaning**                                            | **Requirements**                            |
|----------------------------|-----------|--------------------------------------------------------|---------------------------------------------|
| VALIDATION_ERROR           | 400       | An invalid field; the field name is in details.field   | REQ-001, REQ-009, REQ-012, REQ-037, REQ-045 |
| UNAUTHORIZED               | 401       | No valid access token                                  | REQ-003                                     |
| INVALID_CREDENTIALS        | 401       | Wrong phone number or password                         | REQ-001                                     |
| TOKEN_EXPIRED              | 401       | The access token has expired                           | REQ-003                                     |
| NOT_FOUND                  | 404       | The resource is unknown or belongs to another customer | REQ-007, REQ-025                            |
| RECIPIENT_NOT_FOUND        | 404       | The recipient is unknown                               | REQ-013                                     |
| ACCOUNT_LOCKED             | 423       | The account is locked after failed sign-ins            | REQ-002                                     |
| PIN_LOCKED                 | 423       | The PIN is locked after wrong entries                  | REQ-006                                     |
| PIN_INVALID                | 422       | Wrong PIN; details.attemptsLeft                        | REQ-005, REQ-006, REQ-020                   |
| PIN_NOT_SET                | 409       | The customer has no PIN                                | REQ-005                                     |
| PIN_ALREADY_SET            | 409       | The PIN is already set                                 | REQ-004                                     |
| INSUFFICIENT_FUNDS         | 422       | The funds are not sufficient                           | REQ-015, REQ-023                            |
| LIMIT_EXCEEDED             | 422       | A limit is exceeded; details.limitType                 | REQ-016                                     |
| SELF_TRANSFER              | 422       | Source and destination are the same account            | REQ-014                                     |
| RECIPIENT_BLOCKED          | 422       | The recipient is on the block list                     | REQ-017                                     |
| RATE_LIMITED               | 429       | Too many requests                                      | REQ-017                                     |
| IDEMPOTENCY_KEY_REUSED     | 422       | The key was used for a different request               | REQ-039                                     |
| REQUEST_IN_PROGRESS        | 409       | A request with the same key is being processed         | REQ-040                                     |
| TRANSFER_ALREADY_CONFIRMED | 409       | The transfer is already confirmed; details.status      | REQ-041                                     |
| TRANSFER_STATE_INVALID     | 409       | The state of the transfer does not allow the operation | REQ-027, REQ-041                            |
| INTERNAL_ERROR             | 500       | An unexpected error                                    | REQ-071                                     |

## Appendix C. Transfer state transitions

| **State**    | **Valid transitions to**   | **Condition**                                                                      |
|--------------|----------------------------|------------------------------------------------------------------------------------|
| CREATED      | AWAITING_PIN               | The transfer is accepted (REQ-011)                                                 |
| AWAITING_PIN | PENDING                    | Correct PIN (REQ-020, REQ-021)                                                     |
| AWAITING_PIN | CANCELED                   | PIN locked (REQ-006) or expiry after 10 minutes (REQ-027)                          |
| PENDING      | COMPLETED                  | Processing succeeded (REQ-022)                                                     |
| PENDING      | FAILED                     | Processing finished without the transfer, for example INSUFFICIENT_FUNDS (REQ-023) |
| COMPLETED    | — (final)                  |                                                                                    |
| FAILED       | — (final)                  |                                                                                    |
| CANCELED     | — (final)                  |                                                                                    |

The states AUTHORIZED, CAPTURED, SETTLED, REFUND_PENDING, PARTIALLY_REFUNDED and DISPUTED of the card payment life cycle are not used in this version; they are planned for the phase of POS payments.

## Appendix D. Requirement index and traceability

| **Requirement**  | **Title**                                      | **Type**  | **Priority**   | **Source (URD)**                         |
|------------------|------------------------------------------------|-----------|----------------|------------------------------------------|
| REQ-001          | Sign-in                                        | FR        | High           | UR-01                                    |
| REQ-002          | Sign-in lockout                                | BR        | Medium         | UR-01, UR-10                             |
| REQ-003          | Access token and protected resources           | FR        | High           | UR-01, UR-10                             |
| REQ-004          | PIN creation                                   | FR        | High           | UR-02                                    |
| REQ-005          | PIN verification at sign-in                    | FR        | High           | UR-02                                    |
| REQ-006          | PIN attempt limit                              | BR        | High           | UR-02, UR-10                             |
| REQ-007          | Access only to own data                        | BR        | High           | UR-11                                    |
| REQ-008          | Accounts list                                  | FR        | High           | UR-03                                    |
| REQ-009          | Money representation                           | DR        | High           | UR-03, UR-11                             |
| REQ-010          | Recent operations on the dashboard             | FR        | Medium         | UR-04                                    |
| REQ-011          | Transfer creation                              | FR        | High           | UR-05                                    |
| REQ-012          | Transfer input validation                      | FR        | High           | UR-05                                    |
| REQ-013          | Recipient resolution                           | FR        | High           | UR-05                                    |
| REQ-014          | Transfer to oneself is prohibited              | BR        | Medium         | UR-05                                    |
| REQ-015          | Early funds check                              | FR        | High           | UR-07                                    |
| REQ-016          | Transfer limits                                | BR        | Medium         | UR-05                                    |
| REQ-017          | Basic abuse rules                              | BR        | Low            | UR-05                                    |
| REQ-018          | Transfer states and transitions                | BR        | High           | UR-08                                    |
| REQ-019          | Transition control                             | BR        | High           | UR-08, UR-11                             |
| REQ-020          | Confirmation with the PIN                      | FR        | High           | UR-06                                    |
| REQ-021          | Committing PENDING before processing           | BR        | High           | UR-08                                    |
| REQ-022          | Transfer processing                            | FR        | High           | UR-06, UR-11                             |
| REQ-023          | Final funds check                              | BR        | High           | UR-07                                    |
| REQ-024          | Confirmation response                          | FR        | High           | UR-08                                    |
| REQ-025          | Transfer status query                          | FR        | High           | UR-08                                    |
| REQ-026          | Recovery of stuck pending transfers            | FR        | High           | UR-08, UR-11                             |
| REQ-027          | Expiry of unconfirmed transfers                | FR        | Low            | UR-08                                    |
| REQ-028          | Transfer audit trail                           | DR        | High           | UR-11                                    |
| REQ-029          | Double-entry ledger                            | BR        | High           | UR-11, UR-17                             |
| REQ-030          | Ledger entry format                            | DR        | High           | UR-17                                    |
| REQ-031          | Ledger immutability                            | BR        | High           | UR-17                                    |
| REQ-032          | Balance equals the ledger                      | BR        | High           | UR-11, UR-17                             |
| REQ-033          | Opening balances                               | DR        | Medium         | UR-15, UR-17                             |
| REQ-034          | Atomicity                                      | BR        | High           | UR-11                                    |
| REQ-035          | Non-negative balance                           | BR        | High           | UR-07, UR-11                             |
| REQ-036          | Consistency check                              | FR        | Medium         | UR-17                                    |
| REQ-037          | Idempotency key is required                    | FR        | High           | UR-08                                    |
| REQ-038          | Idempotent replay                              | BR        | High           | UR-08                                    |
| REQ-039          | Key reuse with a different request             | BR        | High           | UR-08                                    |
| REQ-040          | Concurrent identical requests                  | BR        | High           | UR-08                                    |
| REQ-041          | Idempotent confirmation                        | BR        | High           | UR-08                                    |
| REQ-042          | Retention of idempotency keys                  | DR        | Low            | UR-08                                    |
| REQ-043          | Concurrent transfers from one account          | BR        | High           | UR-11                                    |
| REQ-044          | History listing and filters                    | FR        | High           | UR-04, UR-09                             |
| REQ-045          | Pagination                                     | FR        | High           | UR-09                                    |
| REQ-046          | History item content                           | DR        | Medium         | UR-09                                    |
| REQ-047          | History consistent with the ledger             | BR        | High           | UR-11                                    |
| REQ-048          | Outbox event with the outcome                  | BR        | High           | UR-18                                    |
| REQ-049          | Event publication                              | FR        | High           | UR-18                                    |
| REQ-050          | Idempotent consumers                           | BR        | High           | UR-18                                    |
| REQ-051          | Customer notification                          | FR        | Medium         | UR-12                                    |
| REQ-052          | Core banking port                              | NFR       | High           | UR-16, UR-25                             |
| REQ-053          | Core synchronization status                    | FR        | High           | UR-16                                    |
| REQ-054          | Core banking failure handling                  | FR        | High           | UR-16                                    |
| REQ-055          | Transfer result is independent of core banking | BR        | High           | UR-11                                    |
| REQ-056          | Screens and navigation                         | UI        | High           | UR-01, UR-02, UR-03, UR-05, UR-06, UR-09 |
| REQ-057          | No banking rules on the client                 | BR        | High           | UR-11, UR-14                             |
| REQ-058          | Screen states                                  | UI        | High           | UR-10                                    |
| REQ-059          | Pending and unknown result                     | UI        | High           | UR-08                                    |
| REQ-060          | Protection against duplicate submission        | UI        | High           | UR-08                                    |
| REQ-061          | Identifier contract                            | UI        | High           | UR-19                                    |
| REQ-062          | Money display                                  | UI        | Medium         | UR-03                                    |
| REQ-063          | Sensitive data on the client                   | NFR       | High           | UR-02                                    |
| REQ-064          | Test Control API availability                  | FR        | High           | UR-15                                    |
| REQ-065          | Reset                                          | FR        | High           | UR-15                                    |
| REQ-066          | Seed                                           | FR        | High           | UR-15                                    |
| REQ-067          | Failure modes                                  | FR        | High           | UR-16                                    |
| REQ-068          | Network fault injection                        | FR        | Medium         | UR-16                                    |
| REQ-069          | Seeded defect switches                         | FR        | Low            | UR-16                                    |
| REQ-070          | Logging and metrics                            | NFR       | Medium         | UR-24                                    |
| REQ-071          | Error format                                   | DR        | High           | UR-10                                    |
| REQ-072          | Credential storage                             | NFR       | High           | UR-02                                    |
| REQ-073          | Transport security                             | NFR       | Medium         | UR-10                                    |
| REQ-074          | Response time                                  | NFR       | Medium         | UR-13                                    |
| REQ-075          | Restart safety                                 | NFR       | High           | UR-11                                    |
| REQ-076          | Layered architecture                           | NFR       | High           | UR-25                                    |
| REQ-077          | Replaceable integrations                       | NFR       | Medium         | UR-14, UR-25                             |
| REQ-078          | Reproducible environment                       | NFR       | Medium         | UR-22                                    |

