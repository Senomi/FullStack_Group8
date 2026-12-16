# SIS Client – Examination Results & Publication (Member 03)

React + Vite + Tailwind CSS frontend for the results module (`com.sis.result` in `sis-backend`).

## Run

```bash
# 1. start the backend (port 8080)
cd ../sis-backend && ./mvnw spring-boot:run

# 2. start the client (port 5173)
cd ../client
npm install
npm run dev
```

The Vite dev server proxies `/api` to `http://localhost:8080` (override with `VITE_API_TARGET`).

## Screens

| Role | Route | Purpose |
|---|---|---|
| Lecturer | `/lecturer/upload` | Download template, upload `.xlsx`, preview, validate (grades calculated), submit or discard |
| Lecturer | `/lecturer/submissions` | Submission history, status, admin feedback, resubmit rejected |
| Lecturer | `/lecturer/submissions/:id` | Submission detail + summary (pass rate, mean, grade spread) |
| Admin | `/admin/pending` | Pending submissions |
| Admin | `/admin/review/:id` | Review records, approve (optional note) / reject (reason required) |
| Admin | `/admin/publication` | Publish approved results now or schedule; reschedule / cancel schedules |
| Student | `/student/results` | Own published results, filtered by semester and course |

## Example Excel files

[`public/samples/`](public/samples/) has five ready-made marks files: valid ones, one full of errors, and a
corrected re-upload. You can also download them from the Upload Marks page. See
[`public/samples/README.md`](public/samples/README.md) for which Subject/Semester IDs to use and a
step-by-step walkthrough.

## Structure

```
src/
  api/          http.js (fetch wrapper), resultsApi.js (all module endpoints)
  context/      SessionContext.jsx (temporary role/user selection)
  components/   Layout, tables, badges, modal, alerts
  hooks/        useAsync.js
  pages/        lecturer/, admin/, student/
  utils/        format.js
```

## Authentication

Until the shared auth module is integrated, the backend identifies callers by the
`X-SIS-User-Id` header. `SessionContext` provides a temporary sign-in screen where you
choose a role and user ID (defaults: lecturer 1, admin 2, student 1). To integrate real auth,
replace `SessionProvider` and the header logic in `src/api/http.js`.
