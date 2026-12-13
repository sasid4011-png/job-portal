# Demo video script (about 5 minutes)

| Time | Show | Say |
|---|---|---|
| 0:00 | Live site | "This is a job portal backend in Java and Spring Boot with two roles, employer and candidate." |
| 0:30 | GitHub repo, package folders | "It is layered: controllers, services, repositories and entities, with DTOs at the API boundary." |
| 1:15 | ER diagram in docs/ARCHITECTURE.md | "Four tables. An employer owns a company, the company posts jobs, candidates apply. A unique constraint blocks duplicates." |
| 1:45 | Log in as employer, post a job | "The token carries the role, so only employers can post." |
| 2:30 | Log out, log in as candidate, search, apply | "Search is filtered and paginated." |
| 3:15 | Apply to the same job again | "The second attempt is rejected with 409 Conflict." |
| 3:30 | Log in as employer, view applicants, shortlist | "Only the owner of the job can see and update applicants." |
| 4:00 | Swagger UI: call POST /api/jobs without a token | "Protected endpoints return 401." |
| 4:30 | Actions tab and Render dashboard | "Tests run on every push, and the app is deployed from the same Docker file." |

Record with OBS Studio, or the Windows Game Bar (Win+G) on the browser window. Upload as an unlisted YouTube video or a Drive link, then add it to the README.
