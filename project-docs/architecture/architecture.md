# Architecture

```mermaid
flowchart LR
    subgraph Clients
        A[Android app<br/>Jetpack Compose]
        I[iOS app<br/>SwiftUI]
        K[Shared KMP module]
    end
    A --- K
    I --- K
    K -->|REST / HTTPS| API
    subgraph Backend [Backend - Java, Spring Boot]
        API[api] --> APP[application]
        APP --> DOM[domain]
        INF[infrastructure] --> APP
    end
    INF --> PG[(PostgreSQL)]
    INF --> RD[(Redis)]
    INF --> KF[[Kafka]]
    INF -->|CoreBankingPort| CV[Colvir mock<br/>WireMock]
    KF --> CONS[Notification and core posting consumers]
    TX[Toxiproxy] -.network faults.- INF
    QA[QA automation<br/>API, DB, messaging, E2E] --> API
    QA --> PG
    QA --> KF
```