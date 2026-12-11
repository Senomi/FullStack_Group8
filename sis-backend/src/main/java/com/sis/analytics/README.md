# Member 04 — Academic Analytics, Ranking & Transcripts

Package `com.sis.analytics` (the folder document's `com.university.sfis.analytics`, renamed to the
repo's base package). Everything Member 04 owns lives here and in
`src/test/java/com/sis/analytics`. No shared package (`common`, `config`, `security`, `exception`),
configuration file or teammate package was created or changed.

## 1. Layout

```
analytics/
├── calculation/        pure GPA logic, no Spring (section 8.1-8.3)
│   └── model/          GradingScheme, ResolvedSubject, GpaFigure, DegreeClass ...
├── student/            StudentAnalyticsController, services, PerformanceSummary (cache), ResultAttemptLoader
├── admin/              AdminAnalyticsController, overview / grade distribution / subject performance
├── ranking/            RankingController, CompetitionRanking (pure), RankingRecord snapshots
├── deanslist/          DeansListController, DeansListRuleEvaluator (pure), DeansListRecord versions
├── transcript/         TranscriptController, assembler + snapshot codec (pure), PDF generator, TranscriptRecord
├── report/             ReportHistoryService, ReportGenerationHistory
├── lookup/             LookupController, GradingScaleService, GradingScale (grading_scale table)
├── api/                AnalyticsRefreshService: what Member 03 calls after publish / revision
├── integration/
│   ├── port/           interfaces Member 04 owns for teammates' data (+ port/dto records)
│   ├── mock/           stand-in adapters + deterministic demo data (default until integration)
│   └── real/           empty: real adapters go here at integration
└── support/            module-only envelope, errors, access guard, properties, base entity
```

## 2. Before it compiles: libraries the shared `pom.xml` must provide

The module only uses libraries from the agreed list (folder document section 3 and guide section 11.2).
`main` currently still has MongoDB, so **this module compiles once the team's shared pom update lands**:

| Library | Used for |
|---|---|
| `spring-boot-starter-data-jpa` + `mysql-connector-j` | entities and repositories |
| `spring-boot-starter-security` | `@PreAuthorize` on every endpoint, `AccessDeniedException` handling |
| `openpdf` 3.x | `transcript/pdf/TranscriptPdfGenerator` (package `org.openpdf`, needs Java 21). If the team pins OpenPDF 1.x/2.0.x for Java 17, change `org.openpdf` to `com.lowagie` in that one file's imports. |
| `com.google.zxing:core` | QR code on official transcripts |
| `spring-boot-starter-validation`, `spring-boot-starter-webmvc` | already in the pom |
| tests: JUnit 5, AssertJ, Mockito, spring-test | already brought by the pom's existing `spring-boot-starter-webmvc-test` |

Not needed by this module: MapStruct (the analytics folder has no mappers; DTOs use small `from(...)`
factories), springdoc annotations (Swagger UI lists the endpoints without them), Thymeleaf.

## 3. Database tables (migrations not created yet)

Six tables, all owned by Member 04. With `spring.jpa.hibernate.ddl-auto=validate` they must exist
before the app starts, which is what the V400–V402 Flyway files will do once agreed. Ids of
teammates' rows (`student_id`, `academic_year_id`) are plain `BIGINT` columns; foreign keys can be
added in a later migration once the column names are agreed with Members 01 and 02.

| Table | Entity | Purpose |
|---|---|---|
| `grading_scale` | `lookup.entity.GradingScale` | grade boundaries and points (seeded from section 7.4) |
| `performance_summaries` | `student.entity.PerformanceSummary` | cached GPA per student and semester |
| `ranking_records` | `ranking.entity.RankingRecord` | ranking snapshots (one generation id per run) |
| `deans_list_records` | `deanslist.entity.DeansListRecord` | Dean's List versions with exclusion reasons |
| `transcript_records` | `transcript.entity.TranscriptRecord` | issued transcripts, snapshot + SHA-256 |
| `report_generation_history` | `report.entity.ReportGenerationHistory` | who generated what, when |

Until the tables exist the module degrades gracefully where it can: the grading scale falls back
to the section 7.4 defaults (one WARN log) and student analytics still work (the cache write is
skipped with a WARN). Rankings, Dean's Lists, transcripts and report history need their tables.

## 4. Running with mock data (until teammates are ready)

The ports in `integration/port` are filled by stand-in adapters in `integration/mock`, switched by:

```properties
app.analytics.integration.member1=mock   # users, students, disciplinary, notifications
app.analytics.integration.member2=mock   # calendar, subjects, registrations, repeats
app.analytics.integration.member3=mock   # published results
```

All default to `mock`, so nothing has to be configured now. Act as a user with the header
`X-Mock-User` (it never clashes with Member 01's JWT in `Authorization`):

```bash
curl -H "X-Mock-User: admin"       localhost:8080/api/v1/analytics/admin/overview
curl -H "X-Mock-User: SC/2022/001" localhost:8080/api/v1/analytics/students/me/gpa/semesters
curl -X POST -H "X-Mock-User: admin" localhost:8080/api/v1/analytics/rankings/batches/2023/generate
curl -X POST -H "X-Mock-User: admin" -H "Content-Type: application/json" \
     -d '{"academicYearId":2}' localhost:8080/api/v1/analytics/deans-list/generate
```

`GET /api/v1/analytics/dev/mock-users` lists every account with a note on the test case it covers;
`GET /api/v1/analytics/dev/mock-summary` shows visible vs hidden (unpublished) results. Both exist
only while Member 01 is mocked.

Demo calendar: academic years 2023/2024 (id 1) to 2026/2027 (id 4, current). Batches 2022, 2023,
2024 (published results up to 2025/2026) and 2025 (registered, nothing published).

## 5. Endpoints (all under `/api/v1/analytics`)

| Method | Path | Roles |
|---|---|---|
| GET | `/students/{studentId}/summary` | S (own), L, A |
| GET | `/students/{studentId}/gpa/semesters` | S (own), L, A |
| GET | `/students/{studentId}/gpa/years` | S (own), L, A |
| GET | `/students/{studentId}/gpa/streams/{stream}` (`CS` or `ELECTRONICS`) | S (own), L, A |
| GET | `/students/{studentId}/gpa/overall` | S (own), L, A |
| GET | `/students/{studentId}/grade-distribution` | S (own), L, A |
| GET | `/admin/overview` | A |
| GET | `/admin/grade-distribution?batch=&academicYearId=&year=&stream=&subjectCode=` | A |
| GET | `/admin/subjects/{subjectCode}/performance?academicYearId=&semesterId=` | A, L |
| GET | `/rankings/batches/{intakeYear}?page=&size=` | A, L, S |
| GET | `/rankings/batches/{intakeYear}/top?limit=` | A, L, S |
| GET | `/rankings/batches/{intakeYear}/streams/{stream}/top?limit=` | A, L, S |
| POST | `/rankings/batches/{intakeYear}/generate` (optional body `{"asOf": "..."}`) | A |
| GET | `/rankings/my` | S |
| GET | `/deans-list?academicYearId=&year=` | A, L, S |
| POST | `/deans-list/generate` (body `{"academicYearId": 2}`) | A |
| GET | `/deans-list/{academicYearId}/excluded` | A |
| GET | `/deans-list/my` | S |
| GET | `/students/{studentId}/transcript` | S (own), A |
| GET | `/students/{studentId}/transcript/pdf` | S (own), A |
| POST | `/students/{studentId}/transcript/generate` | A |
| GET | `/transcripts/{transcriptNo}/verify` | PUBLIC |
| GET | `/reports/history?type=&page=&size=` | A |
| GET | `/lookups/grading-scale` | S, L, A |
| GET | `/lookups/batches` | L, A |
| GET | `/lookups/academic-years` | S, L, A |
| GET | `/lookups/students?batch=&q=` | L, A |

`{studentId}` accepts `me` for the logged-in student. Responses use the team envelope
`{success, message, data, timestamp}`; errors use `{success:false, status, error, message, path, timestamp}`.

## 6. Rules implemented and configuration keys

* Only PUBLISHED results of GPA subjects count; MC is excluded until a real grade exists; AB counts 0.0.
* A subject counts once: the latest real attempt. A normal repeat is capped at C; a re-sit after an
  approved medical (earlier sittings all MC) is a first attempt, not capped.
* `sum(credit x grade point) / sum(credit)`, BigDecimal, rounded once to 2 decimals HALF_UP.
* Semester and year GPA group subjects by curriculum position (level + semester), so a repeat
  updates its own year.
* Ranking: ACTIVE students of the batch with published results; equal CGPAs share a rank (1, 1, 3);
  stream rankings need a minimum of stream credits; snapshots are stored and never recalculated on read.
* Dean's List per academic year: year GPA, every registered subject published (MC = pending),
  no grade below C, no repeat attempt, no MAJOR/SEVERE disciplinary record dated in the year,
  not SUSPENDED/WITHDRAWN. All failed rules are stored as reasons; regenerating keeps old versions.
* Transcripts: `TR-<year>-<6 digits>`, canonical JSON snapshot + SHA-256, QR to the verify URL,
  SUPERSEDED after a revision. The PDF is the latest issued copy, otherwise a watermarked provisional print.

| Key | Default |
|---|---|
| `app.deans-list.min-gpa` | 3.70 |
| `app.deans-list.min-grade` | C |
| `app.ranking.top-n` | 10 |
| `app.ranking.stream-min-credits` | 12 |
| `app.ranking.tie-breaker-enabled` | false |
| `app.repeat.grade-cap` | C |
| `app.degree-class.first-class` / `second-upper` / `second-lower` / `general-pass` | 3.70 / 3.30 / 3.00 / 2.00 |
| `app.transcript.university-name`, `faculty-name`, `number-prefix`, `verify-url-base` | see `AnalyticsProperties` |
| `app.storage.base-path` | ./uploads (PDFs go to `transcripts/`) |

## 7. Integration contract (send these to your teammates)

| Port (Member 04) | Teammate | Methods Member 04 needs from their service |
|---|---|---|
| `CurrentUserPort` | M1 | userId, role and linked studentId of the authenticated principal |
| `StudentDirectoryPort` | M1 `StudentService` | findById, findByIds, findByIntakeYear, findAll → id, userId, regNo, fullName, courseId, intakeYear, status |
| `DisciplinaryRecordPort` | M1 `DisciplinaryService` | findByStudentIds → studentId, incident date, severity, status |
| `NotificationPort` | M1 `NotificationService.send` | notify a list of students (type, title, message, link) |
| `AcademicCatalogPort` | M2 year/semester/subject/course services | academic years (dates, current), semesters (year, number), subjects (code, credits, level, semesterNo, stream, isGpaSubject), courses |
| `RegistrationPort` | M2 `RegistrationService` | CONFIRMED registered subjects for given semesters |
| `RepeatApplicationPort` | M2 `RepeatApplicationService` | APPROVED applications (student, subject, semester sat) |
| `PublishedResultPort` | M3 `StudentResultService.getPublishedResults` | PUBLISHED rows only: student, subject, semester, total marks, grade, publishedAt |

Member 04 offers: `lookup.service.GradingScaleService.gradeForMarks(int)` (for Member 03's grade
calculation) and `api.AnalyticsRefreshService` (Member 03 calls `onResultsPublished` /
`onResultRevised`). Member 01's `SecurityConfig` needs `@EnableMethodSecurity` and must permit
`/api/v1/analytics/transcripts/*/verify`.

At integration, per teammate: write the adapter in `integration/real` (calls their service, never
their repository), set `app.analytics.integration.memberN=real`, run the tests.

## 8. Golden students (mock data) and expected values

| Student | Case | Expected |
|---|---|---|
| SC/2022/001 | Section 9 worked example | Semester GPAs 3.45, 3.28; Year 1 3.37; Dean's List 2023/2024 LOW_GPA |
| SC/2022/004 | All A/A+ | CGPA 4.00, First Class, rank 1 of 26; listed 2023/2024, 2024/2025, 2025/2026 |
| SC/2022/005 | Year GPA 3.80 + MAJOR record (2025-02-10) | 2024/2025 DISCIPLINARY |
| SC/2022/006 | Year GPA exactly 3.70 | 2024/2025 listed |
| SC/2022/007 | Year GPA 3.66 | 2024/2025 LOW_GPA |
| SC/2022/008 | Year GPA 3.79 with one C- | 2024/2025 FAILED_SUBJECT |
| SC/2022/009 | CSC202 E, repeated with raw A | counted as C; 2024/2025 REPEAT_ATTEMPT |
| SC/2022/010 | ELE201 MC, re-sat with B+ | B+ not capped; 2023/2024 INCOMPLETE_RESULTS; 2024/2025 listed (3.92) |
| SC/2022/011 | MAT201 AB, repeated with raw B+ | counted as C |
| SC/2022/012 | E in non-GPA ENG101 | Year 1 GPA 4.00; 2023/2024 FAILED_SUBJECT |
| SC/2022/013, 014 | WITHDRAWN, SUSPENDED | not ranked; Dean's List INACTIVE |
| SC/2023/001, 002 | Identical results | CGPA 3.60, both rank 1; next student rank 3 |
| SC/2023/021 | CS-only programme | Electronics GPA not applicable |
| SC/2024/xxx | CSC202 scheduled for 2027-01-05 | hidden; 2025/2026 INCOMPLETE_RESULTS |
| SC/2025/001 | New student | no published results |

Worked example, Year 1 of SC/2022/001 (credits × points): semester 1 = 12.0 + 9.9 + 8.1 + 8.0 = 38.0 / 11
= 3.45; semester 2 = 12.0 + 9.0 + 11.1 + 4.0 = 36.1 / 11 = 3.28; year = 74.1 / 22 = 3.37.
ENG101 (non-GPA) is shown but not counted.

## 9. Assumptions to confirm with the faculty

1. "Latest valid attempt" counts (section 8.1), even if lower than an earlier one.
2. Dean's List "no grade below C" applies to non-GPA subjects too.
3. Dean's List `year` filter = year of study; an MC in the year counts as a pending result.
4. Without status history, only SUSPENDED/WITHDRAWN count as "not ACTIVE for the whole year".
5. Lecturers may view any subject's performance (no restriction to their own subjects).
