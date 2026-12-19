# Smart Support & Lead Triage Hub

A small full-stack web app. Submit a customer message and an LLM automatically gives it a **category**, **urgency**, a **one-line summary** and a **suggested reply**. Everything is stored in PostgreSQL and shown in a dashboard where you can filter and change each inquiry's status.

**Live demo:** https://smart-support-triage-hub.onrender.com

## Tech stack

| Layer | Technology |
|---|---|
| Frontend | HTML, CSS, Thymeleaf (server-rendered) |
| Backend | Java 17, Spring Boot 3 (Spring Web, JdbcTemplate) |
| Database | PostgreSQL on Supabase (Session pooler) |
| LLM | Google Gemini API (JSON output mode) |
| Deployment | Render (Docker) |
| Version control | GitHub |

## Architecture

```
Browser (Thymeleaf page)
   |  POST /submit            GET /            POST /inquiries/{id}/status
   v
WebController / ApiController  (/api/inquiries)
   v
InquiryService   -- validates input, applies fallback
   |-- GeminiService     -- calls Gemini, parses and validates JSON
   '-- InquiryRepository -- JdbcTemplate SQL
                               v
                       Supabase PostgreSQL
```

### How the AI call and fallback work

1. `GeminiService` sends the message with `responseMimeType: application/json` and a configurable request timeout (`gemini.timeout-seconds`, 30 seconds by default).
2. The reply is parsed (code fences are stripped) and checked: category must be one of Sales / Support / Appointment / Billing / Spam, urgency one of Low / Medium / High, and summary and reply must not be empty.
3. If **anything** fails (timeout, HTTP 429 rate limit, malformed JSON, invalid values, missing key), `InquiryService` logs the error and saves the inquiry with `category = "Needs Manual Review"`, `urgency = "Medium"` and a generic reply. The app never crashes.

## REST API

| Method | Path | Body | Result |
|---|---|---|---|
| POST | `/api/inquiries` | `{"name","contact","message"}` | 201 + triaged inquiry |
| GET | `/api/inquiries?status=New` | | list (status optional) |
| PATCH | `/api/inquiries/{id}/status` | `{"status":"Reviewed"}` | 200, or 404 |

## Run locally

Requirements: Java 17, Maven (or Eclipse with its built-in Maven support), a Supabase project and a Gemini API key.

1. Create the table in Supabase (SQL Editor). The same SQL is in `src/main/resources/schema.sql` and also runs automatically on startup.
2. Set the environment variables listed in `.env.example`.
3. Run `TriageApplication` (or `mvn spring-boot:run`) and open http://localhost:8080.

## Deploy on Render

1. Push this repo to GitHub.
2. Render > New > Web Service > select the repo > Runtime: **Docker**.
3. Add the environment variables from `.env.example`.
4. Deploy and open the generated URL.

## Known limitations

- Render's free instance sleeps after inactivity, so the first request can take around 50 seconds.
- On Render's slow free CPU the AI call can occasionally time out. Those inquiries are saved as "Needs Manual Review" by the fallback.
- There is no login. Anyone with the link can view and edit inquiries (fine for a demo, not for production).
- Timestamps are shown in UTC.