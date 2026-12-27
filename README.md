# ResumeMatch API

Spring Boot backend that compares a resume with a job description.

## Features
- Signup and login with JWT
- PDF resume text extraction (up to 5 MB)
- Keyword match for tech skills, with matched and missing lists
- AI analysis with Google Gemini (rate limited per account)

## Tech stack
Java 21, Spring Boot 4.1, Spring Security, Spring Data JPA, PostgreSQL, Apache PDFBox

Frontend: [resume-matcher-frontend](https://github.com/AADARSHRAY21/resume-matcher-frontend)

## Run locally
1. Create a PostgreSQL database named `resume_matcher_db` (user `postgres`).
2. Set these environment variables:

| Name | Value |
|---|---|
| `DB_PASSWORD` | your PostgreSQL password |
| `JWT_SECRET` | random string, at least 32 characters |
| `GEMINI_API_KEY` | your Gemini API key |

3. Start the app (Windows):

```powershell
cd resume-matcher
.\mvnw.cmd spring-boot:run
```

The API runs on `http://localhost:8008`.

## API

| Method | Path | Login needed |
|---|---|---|
| GET | `/health` | No |
| POST | `/auth/signup` | No |
| POST | `/auth/login` | No |
| POST | `/resume/upload` | Yes |
| POST | `/match/analyze` | Yes |
| POST | `/match/ai-analyze` | Yes |

## Tests
```powershell
.\mvnw.cmd test "-Dtest=MatchServiceTest"
```