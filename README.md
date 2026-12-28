# Science Faculty Information System (SFIS)

SFIS manages a science-faculty student's journey from account creation to official transcript.
It is a **modular monolith**: one Spring Boot deployable with four feature modules, one MySQL
schema, and a React single-page application that talks to the REST API under `/api/v1`.

This repository is a **working skeleton**. Authentication, shared infrastructure, the database
pipeline and the full package tree are in place; feature logic inside each module is left as
owner-tagged placeholders for the four team members to implement.

## Stack

| Layer | Technology |
| --- | --- |
| Backend | Java 21, Spring Boot 3.5.16, Spring Data JPA, Spring Security + JWT, Flyway |
| Database | MySQL 8.4 LTS (Docker Compose) |
| Frontend | React 18, Vite, TypeScript, React Router, Axios, TanStack Query, Recharts |
| Build | Maven wrapper (`mvnw`), npm |
| API docs | Swagger UI (`springdoc-openapi`) |

> Spring Boot 3.5.16 is the last 3.x release and is OSS-EOL; it is pinned because the project
> guide targets Spring Boot 3.x. Moving to 4.x is a deliberate future migration.

## Repository layout

```
.
├─ docker-compose.yml            # MySQL 8.4 for local development
├─ scripts/                      # PowerShell helpers (db-up, dev-backend, dev-frontend, verify)
├─ Informational Documents(readme)/   # source requirements and API contract
├─ sfis-backend/                 # Spring Boot application
│  └─ src/main/java/com/university/sfis/
│     ├─ common/                 # shared DTOs, entities, enums, services, utils
│     ├─ config/                 # security, CORS, OpenAPI, auditing, scheduling
│     ├─ security/               # JWT provider/filter/user-details
│     ├─ exception/              # shared exceptions + global handler
│     ├─ user/                   # Member 01
│     ├─ academic/               # Member 02
│     ├─ result/                 # Member 03
│     └─ analytics/              # Member 04
└─ sfis-frontend/                # Vite + React + TypeScript SPA
```

## Prerequisites

- **JDK 21** (the helper scripts use `C:\Program Files\Java\jdk-21`; set `JAVA_HOME` if yours differs)
- **Docker Desktop** running (for MySQL)
- **Node.js 20+** and npm
- Maven is optional; the Maven wrapper is committed

## Quickstart

```powershell
# 1. Start MySQL 8.4 and wait until it is healthy
.\scripts\db-up.ps1

# 2. Start the backend (profile: dev)
.\scripts\dev-backend.ps1

# 3. In a second terminal, start the frontend
.\scripts\dev-frontend.ps1
```

Useful URLs:

| Service | URL |
| --- | --- |
| API base | http://localhost:8080/api/v1 |
| Health | http://localhost:8080/api/v1/health |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| Frontend | http://localhost:5173 |

### Seeded administrator

Flyway creates the schema, roles and metadata. On first start, `DataInitializer` creates an
admin account if it does not exist:

```
email:    admin@sfis.local
password: Admin@12345
```

Change this password before using the system on any shared machine. Override the seed password
with `APP_SEED_ADMIN_PASSWORD`.

## Configuration

Copy `sfis-backend/.env.example` to `sfis-backend/.env` and adjust values if needed. Secrets are
never committed. The `dev` profile defaults match `docker-compose.yml`:

| Variable | Default |
| --- | --- |
| `DB_URL` | `jdbc:mysql://localhost:3306/sfis_db` |
| `DB_USER` | `sfis` |
| `DB_PASS` | `sfis_dev_password` |
| `JWT_SECRET` | dev-only placeholder (replace for anything shared) |

Run the backend with an environment file of your choice; Spring Boot reads `DB_*` and `JWT_SECRET`
through the placeholders in `application.yml`.

## Tests

```powershell
# Backend (H2 test profile, Flyway disabled)
cd sfis-backend
.\mvnw.cmd test

# Frontend
cd ..\sfis-frontend
npm run test
```

Or run everything:

```powershell
.\scripts\verify.ps1
```

## Frontend structure

```
sfis-frontend/src/
├─ api/                 # Axios client + endpoint groups for every module
├─ auth/                # AuthContext, ProtectedRoute, token storage
├─ components/          # Layout, Navbar, Sidebar, PagePlaceholder
├─ pages/
│  ├─ common/           # Login, Dashboard, 403, 404
│  └─ member01..04/     # Placeholder screens owned by each member
├─ routes/              # Route table and sidebar navigation
├─ types/               # Shared API and auth types
└─ test/                # Vitest + Testing Library setup
```

The frontend is intentionally placeholder-driven. Each member replaces the pages in
their own `pages/memberXX` folder and calls the typed helpers in `src/api/endpoints.ts`.
Shared frontend files (`api`, `auth`, `components`, `routes`, `types`) follow the same
review rule as the backend's shared packages.

## Module ownership

| Module | Owner | Responsibility |
| --- | --- | --- |
| `user` | Member 01 | Auth, users, students, lecturers, disciplinary, complaints, chatbot, notifications |
| `academic` | Member 02 | Years, semesters, courses, subjects, assignments, registration, eligibility, timetable, repeat, medical |
| `result` | Member 03 | Excel upload, validation, submission, approval, publication, revisions |
| `analytics` | Member 04 | GPA/CGPA, rankings, Dean's List, transcripts, reports, lookups |

Shared packages (`common`, `config`, `security`, `exception`) change only through a reviewed pull
request. See `CONTRIBUTING.md` for the branch model, migration ranges and PR checklist.

## Troubleshooting

- **`Unsupported class file major version` / Lombok errors**: you are probably building with
  JDK 25 from `PATH`. Use `scripts\dev-backend.ps1` or set `JAVA_HOME` to JDK 21.
- **Port 3306 already in use**: stop the other MySQL/MariaDB service or change the port mapping in
  `docker-compose.yml` and `DB_URL`.
- **Flyway checksum error after editing a migration**: never edit a migration that was already
  applied. Add a new file in your member's version range, or reset the local volume with
  `docker compose down -v` (destroys local data).
- **Docker not running**: start Docker Desktop and wait for the engine indicator to turn green.

## Source documents

- `Informational Documents(readme)/SFIS Business Logic, Tools and AI Agent Guide.md`
- `Informational Documents(readme)/SFIS_API_Endpoints_All_Members.txt`
- `Informational Documents(readme)/SFIS_Backend_Folder_Structure.txt`
