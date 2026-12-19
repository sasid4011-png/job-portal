# Job Portal Backend

A Java / Spring Boot REST API where employers post jobs and candidates apply to them, with a small web page for demonstration.

**Live site:** https://job-portal-dz53.onrender.com (free hosting: the first visit after a quiet spell takes about a minute)
**Demo video:** [download the walkthrough](https://github.com/sasid4011-png/job-portal/releases/download/demo-video/demo.mp4) (captioned, recorded on the live site)

## Features
- Registration and login with BCrypt password hashing and JWT (8 hour expiry)
- Two roles: `EMPLOYER` and `CANDIDATE`, with ownership checks
- Job posting, editing, closing, search by title/company and location, pagination
- Apply once per job; employer moves applications to shortlisted, hired or rejected
- Validation and consistent error responses (RFC 9457 problem details)
- Employers edit jobs from the page and see a hiring summary; candidates can withdraw an application until the employer acts on it
- A hired or rejected application is final
- Swagger UI at `/swagger-ui.html`

## Tech stack
Java 17+, Spring Boot 4.1, Spring Security, Spring Data JPA, H2 (local), PostgreSQL (production), springdoc-openapi, Maven, Docker, GitHub Actions

## Run locally
Needs JDK 17+ and Maven 3.9+.

    mvn spring-boot:run

Open http://localhost:8080. Or with Docker:

    docker build -t job-portal .
    docker run -p 8080:8080 job-portal

Run tests: `mvn test`

Demo accounts (password `Demo@1234`): `employer@demo.com`, `candidate@demo.com`.
These are public by design. Set `APP_SEED=false` for any real use.

## API
| Method | Path | Access |
|---|---|---|
| POST | `/api/auth/register` | Public |
| POST | `/api/auth/login` | Public |
| GET | `/api/jobs?q=&location=&page=&size=` | Public |
| GET | `/api/jobs/{id}` | Public |
| GET | `/api/jobs/mine` | Employer |
| POST | `/api/jobs` | Employer |
| PUT | `/api/jobs/{id}` | Owning employer |
| DELETE | `/api/jobs/{id}` (closes the job) | Owning employer |
| POST | `/api/jobs/{jobId}/applications` | Candidate |
| GET | `/api/applications/mine` | Candidate |
| GET | `/api/jobs/{jobId}/applications/received` | Owning employer |
| PATCH | `/api/applications/{id}/status` | Owning employer |
| DELETE | `/api/applications/{id}` (withdraw, only while `APPLIED`) | Candidate who applied |
| GET | `/api/employer/stats` | Employer |
| GET | `/api/health` | Public |

Send the token as `Authorization: Bearer <token>`.

Example:

    curl -X POST http://localhost:8080/api/auth/login \
      -H "Content-Type: application/json" \
      -d '{"email":"candidate@demo.com","password":"Demo@1234"}'

## Documentation
- [Architecture and database design](docs/ARCHITECTURE.md)
- [Deployment](docs/DEPLOYMENT.md)
- [Demo video script](docs/DEMO_SCRIPT.md)

## Limitations and next steps
- Resumes are links, not file uploads
- No password reset, email verification or login rate limiting
- Schema is a single `schema.sql`; use Flyway when it starts changing
