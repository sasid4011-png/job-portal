# Architecture

## Layers
```mermaid
flowchart TD
    UI[Web page / Swagger / API client] --> SEC[Security filter: JWT and roles]
    SEC --> C[web: controllers]
    C --> S[service: business rules and transactions]
    S --> R[repository: Spring Data JPA]
    R --> DB[(H2 or PostgreSQL)]
```

| Package | Responsibility |
|---|---|
| `web` | HTTP mapping and input validation |
| `dto` | Request and response records; entities are never returned directly |
| `service` | Business rules, ownership checks, transaction boundaries |
| `repository` | Database queries |
| `domain` | JPA entities and enums |
| `security` | Token issuing, decoding and URL access rules |
| `exception` | Turns errors into problem-detail responses |
| `config` | OpenAPI and demo data |

## Database
```mermaid
erDiagram
    USERS ||--o| COMPANIES : owns
    COMPANIES ||--o{ JOBS : posts
    JOBS ||--o{ APPLICATIONS : receives
    USERS ||--o{ APPLICATIONS : submits
    USERS {
        bigint id PK
        varchar name
        varchar email UK
        varchar password_hash
        varchar role
        timestamp created_at
    }
    COMPANIES {
        bigint id PK
        varchar name
        bigint owner_id FK, UK
    }
    JOBS {
        bigint id PK
        bigint company_id FK
        varchar title
        varchar description
        varchar location
        int salary
        varchar status
        timestamp created_at
    }
    APPLICATIONS {
        bigint id PK
        bigint job_id FK
        bigint candidate_id FK
        varchar cover_letter
        varchar resume_url
        varchar status
        timestamp applied_at
    }
```

The full definition is in `src/main/resources/schema.sql`. `UNIQUE (job_id, candidate_id)` stops duplicate applications even when two requests arrive together.

## Request flow: applying for a job
1. The security filter verifies the JWT signature and expiry, and requires the `CANDIDATE` role.
2. The controller validates the body.
3. The service checks that the job exists, is open and has not already been applied to.
4. The repository saves the row and the service returns a DTO.

## Design decisions
- **Stateless JWT:** no server session, so the app can restart or scale freely.
- **Candidate identity comes from the token,** never from the request body.
- **Jobs are closed, not deleted,** to keep application history.
- **`open-in-view` is off:** all data loading happens inside service transactions.

## Build process
`mvn verify` compiles, runs tests and packages `target/job-portal.jar`. The `Dockerfile` builds in a Maven image and runs on a smaller JRE image. GitHub Actions runs the tests on every push.
