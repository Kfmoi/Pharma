# PharmaCore

A centralized pharmacy management platform: inventory tracking, patient/prescription records with a clinical notes timeline and document uploads, low-stock and refill alerts, an analytics dashboard, role-based access control, live NDC drug lookup, and an AI assistant for natural-language questions over pharmacy data — built as a full-stack + AI portfolio project.

## Architecture

```
pharmacore/
├── backend/      Spring Boot 4 (Java 21) — REST API, JWT auth, RBAC, PostgreSQL
├── frontend/     Next.js 16 (App Router, TypeScript) — UI
├── ai-service/   Python (FastAPI) — Claude-powered natural-language Q&A
└── docker-compose.yml
```

- **Frontend → Backend**: REST over HTTP, JWT bearer auth (token kept client-side, sent as `Authorization: Bearer`).
- **Frontend → AI service**: REST `POST /chat`, forwarding the user's JWT so the AI service's tools call the backend with the same auth/RBAC as the user.
- **AI service → Backend**: calls the backend's REST API as tool functions (medications, inventory, patients, prescriptions, alerts) rather than touching the database directly, so authorization and business rules stay centralized in the backend.
- **Backend → PostgreSQL**: Spring Data JPA + Flyway migrations.
- **Alerts**: an hourly `@Scheduled` job (plus a run on startup and an on-demand endpoint) scans inventory for low stock and expiring batches; a refill that exhausts its allowed refills raises an alert immediately, event-driven.

## Tech stack

- **Backend**: Spring Boot 4, Spring Security (JWT via `jjwt`, method-level `@PreAuthorize` RBAC), Spring Data JPA, PostgreSQL, Flyway, `RestClient` (openFDA integration), JUnit 5 + Testcontainers
- **Frontend**: Next.js 16 (App Router), TypeScript, Tailwind CSS, shadcn/ui (Base UI), TanStack Query, Recharts, next-themes (dark mode)
- **AI service**: FastAPI, Anthropic SDK (`claude-opus-5`) with the beta tool-runner for tool-calling
- **Infra**: Docker Compose, PostgreSQL 17

## Features

- **Auth & accounts** — JWT login/register; ADMIN can invite PHARMACIST/TECHNICIAN teammates from the Team page.
- **Role-based access control** — TECHNICIAN can manage inventory, medications, and patients but not create/refill prescriptions; only ADMIN manages the team. Enforced server-side (`@PreAuthorize`) and reflected in the UI.
- **Inventory** — medications and batches by lot/expiration/reorder threshold; low-stock badges; NDC lookup against the FDA's public drug directory to auto-fill new medications.
- **Patients & prescriptions** — patient records, prescriptions with dosage schedules, refill tracking with a hard stop at zero refills remaining.
- **Clinical notes & documents** — a timestamped notes timeline per patient (general/consultation/counseling), and document uploads (doctor letters, lab results, insurance cards, consent forms — PDF/JPEG/PNG up to 10MB) stored on disk with authenticated, pharmacy-scoped download; deleting a document is ADMIN/PHARMACIST only.
- **Alerts** — low stock, expiring inventory, and exhausted refills, auto-scanned hourly (and on demand), resolvable from the Alerts page.
- **Analytics** — pharmacy-wide stats and a top-medications chart.
- **AI assistant** — a chat widget on every dashboard page that can look up medications, inventory, patients, prescriptions, and open alerts in plain English, using the same RBAC-scoped backend API as the UI.
- **Dark mode** and a sidebar-based UI with a teal brand accent.

## Running locally

### Option A — Docker Compose (everything)

```sh
cp .env.example .env   # set ANTHROPIC_API_KEY (and optionally JWT_SECRET)
docker compose up --build
```

- Frontend: http://localhost:3000
- Backend API: http://localhost:8080
- AI service: http://localhost:8000 (docs at `/docs`)

### Option B — run services individually (faster iteration)

```sh
# Postgres only
docker run -d --name pharmacore-postgres -p 5432:5432 \
  -e POSTGRES_DB=pharmacore -e POSTGRES_USER=pharmacore -e POSTGRES_PASSWORD=pharmacore \
  postgres:17-alpine

# Backend (add DEMO_DATA_ENABLED=true for seeded demo data — see below)
cd backend && ./mvnw spring-boot:run

# Frontend
cd frontend && cp .env.local.example .env.local && npm install && npm run dev

# AI service
cd ai-service && cp .env.example .env   # set ANTHROPIC_API_KEY
python3 -m venv .venv && .venv/bin/pip install -r requirements.txt
.venv/bin/uvicorn app.main:app --reload
```

### Demo data

Set `DEMO_DATA_ENABLED=true` (backend env var) on a fresh database to seed a demo pharmacy with an ADMIN, PHARMACIST, and TECHNICIAN account (all `password123`), medications, inventory (including a low-stock and an expiring batch), patients, and prescriptions:

- `demo@pharmacore.dev` — ADMIN
- `pharmacist@pharmacore.dev` — PHARMACIST
- `tech@pharmacore.dev` — TECHNICIAN

### Try it out

1. Open http://localhost:3000, click **Register your pharmacy** (or log in with a demo account above).
2. Add a medication via **Inventory** — try **Look up by NDC** with `0069-3150` to pull real FDA drug data.
3. Add a patient and a prescription with a dosage schedule, then refill it down to zero and watch an alert appear on the **Alerts** page.
4. On a patient's page, try the **Notes** and **Documents** tabs — add a note, upload a PDF, and download it back.
5. Check **Analytics** for the pharmacy-wide stats and top-medications chart.
6. Open the chat bubble (bottom-right) and ask "how much ibuprofen do we have?" or "what alerts are open?".

## Testing

```sh
cd backend && ./mvnw test    # Testcontainers-based integration tests (needs Docker running)
cd frontend && npm run build && npx eslint .
```
