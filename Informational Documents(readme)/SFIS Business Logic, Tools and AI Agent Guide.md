# SFIS: Business Logic, Tools and AI Agent Guide

Science Faculty Information System | Java Spring Boot, MySQL, React | Version 1.0 | 5 December 2026

## 1. Purpose and how to read this document

This is the single reference for the whole SFIS project. It explains what the system must do (business logic), how the pieces fit together (diagrams), which tools the team uses, and what an AI coding agent needs in order to work on the codebase safely.

| Part | Sections | Read it if you are |
| --- | --- | --- |
| Business logic | 2 to 10 | a developer, tester or supervisor |
| Tools and setup | 11 | a developer preparing a machine |
| AI agent guide | 12 | an AI agent, or a developer prompting one |

Companion files: SFIS\_API\_Endpoints\_All\_Members.txt (every endpoint) and SFIS\_Backend\_Folder\_Structure.txt (package layout). Any rule marked (default) is an assumption the faculty must confirm. Such values live in configuration tables or application.yml, never hard-coded.

## 2. System at a glance

SFIS manages a science-faculty student's journey from account creation to official transcript. The work is split into four modules so that each member builds a full vertical slice: React pages, Spring Boot APIs and MySQL tables.

| Member | Module (Java package) | Owns | Main tables |
| --- | --- | --- | --- |
| 01 | user | Login, JWT, profiles, disciplinary records, complaints, chatbot, notifications | users, roles, students, lecturers, disciplinary\_records, complaints, notifications |
| 02 | academic | Academic calendar, subjects, assignments, semester registration, eligibility, timetable, repeat and medical applications | academic\_years, semesters, courses, subjects, student\_registrations, examination\_records |
| 03 | result | Excel upload, validation, submission, approval, scheduled publication, revisions | examination\_results, result\_uploads, result\_submissions, publication\_schedules |
| 04 | analytics | GPA and CGPA, rankings, Dean's List, transcripts, reports | transcript\_records, ranking\_records, deans\_list\_records, grading\_scale |

Architecture in one line: a React single-page app calls a REST API under /api/v1; a Spring Boot modular monolith (one deployable, four feature modules) applies the business rules and stores data in MySQL; uploaded files and generated PDFs live on disk; a scheduler publishes results automatically. Modules talk to each other only through service interfaces.

&#91;embedded content: architecture · 3 tiers, 4 modules\]

The React app talks only to the API. The four member modules run inside one Spring Boot service and share one MySQL schema.

## 3. Roles and access

There are three roles. Every endpoint is authenticated except login, token refresh, password reset and transcript verification.

| Capability | STUDENT | LECTURER | ADMIN |
| --- | --- | --- | --- |
| View and edit own profile (limited fields) | Yes | Yes | Yes |
| Create or edit any student or lecturer | No | No | Yes |
| Register for a semester, apply for repeat or medical | Yes | No | No |
| Submit a disciplinary report | No | Yes | Yes |
| Raise and track complaints | Yes | No | Manage all |
| Upload and submit marks for an assigned subject | No | Yes | No |
| Approve, reject, schedule and publish results | No | No | Yes |
| View own published results, GPA, rank, transcript | Yes | No | Yes |
| View batch rankings and Dean's List | Yes | Yes | Yes |
| University-wide analytics, generate rankings and Dean's List | No | No | Yes |

Golden rule: a student may only ever read their own data. The backend compares the studentId in the request with the logged-in user and refuses the call otherwise. The alias me is accepted in place of an id in analytics URLs.

## 4. Core data model

The relationships below drive almost every rule in the system.

- A User has exactly one Role and is linked to one Student or one Lecturer profile.
- A Student belongs to a Course (degree programme) and a Batch identified by intake year, for example 2022.
- An AcademicYear contains two Semesters. A Subject belongs to a Course and has a level (year 1 to 4), a semester number, credits and a stream: COMPUTER\_SCIENCE, ELECTRONICS or COMMON.
- A SubjectAssignment links a Lecturer to a Subject for one Semester.
- A StudentRegistration links a Student to a Semester and holds many registered Subjects.
- An ExaminationRecord stores one student's eligibility for one subject exam in one semester.
- A ResultSubmission (one lecturer, one subject, one semester) holds many ExaminationResult rows, one per student. Only results with status PUBLISHED feed analytics.
- Analytics tables (PerformanceSummary, RankingRecord, DeansListRecord, TranscriptRecord) are derived data. They can always be regenerated from published results.

&#91;embedded content: domain model · 12 entities, 4 modules\]

A lecturer assignment and a student registration both point at a subject in a semester. Results flow from that subject into the derived analytics tables. Each student also belongs to one course, which the diagram leaves out to keep the lines clear.

## 5. Member 01: user, profile and student support logic

### 5.1 Authentication and sessions

- Login with email or registration number plus password. Passwords are stored with BCrypt, never in plain text.
- Password policy (default): at least 8 characters with upper case, lower case, a digit and a symbol. A new password must differ from the last three.
- On success the API returns an access token (JWT, 30 minutes default) and a refresh token (7 days default). The JWT carries userId and role.
- After 5 failed logins the account is locked for 15 minutes (default) and the attempt is logged.
- Logout adds the token to a blacklist until it expires. A deactivated user (status INACTIVE) is rejected even if the token is still valid.
- Forgot password creates a single-use reset token valid for 30 minutes and emails a link. Resetting invalidates all earlier tokens.
- Only an ADMIN can create accounts (register). The student or lecturer profile row is created in the same transaction as the user row; if either fails, both roll back.

### 5.2 Student and lecturer profiles

- Registration number is unique and immutable, format by faculty (default: SC/2022/001, where 2022 is the intake year). The intake year drives batch ranking.
- Students may edit only phone, address and emergency contact. Name, registration number, course, batch and status are admin-only.
- Student status values: ACTIVE, SUSPENDED, WITHDRAWN, GRADUATED. Only ACTIVE students may register, sit exams or appear in rankings.
- Deleting is a soft delete (status change) because results and transcripts must remain valid.
- Search by registration number is case-insensitive and exact; the list endpoint supports batch, stream and status filters with pagination.

### 5.3 Disciplinary records

- A lecturer or admin submits a record for a student with: date, description, severity (MINOR, MAJOR, SEVERE) and proposed action (WARNING, SUSPENSION, NONE).
- Status flow: OPEN, UNDER\_REVIEW, RESOLVED. Only an admin can change status or edit the action.
- Effects on other modules:
  - An OPEN or UNDER\_REVIEW record of severity MAJOR or SEVERE, or a running SUSPENSION, places a hold on exam eligibility (Member 02).
  - Any MAJOR or SEVERE record dated inside an academic year excludes the student from that year's Dean's List (Member 04).
- A student can see their own records read-only. Records are never hard-deleted by lecturers.

### 5.4 Complaints and Help Desk

A complaint gets a reference number such as CMP-2026-00045 and moves through a fixed lifecycle. Only an admin changes status; the student can add comments while the complaint is not closed.

| From | To | Who | Condition |
| --- | --- | --- | --- |
| OPEN | IN\_PROGRESS | Admin | Admin accepts the complaint |
| IN\_PROGRESS | RESOLVED | Admin | Resolution note is mandatory |
| OPEN or IN\_PROGRESS | REJECTED | Admin | Rejection reason is mandatory |

Every status change creates a notification for the student. Categories (default): ACADEMIC, EXAMINATION, REGISTRATION, FACILITIES, FINANCIAL, OTHER.

### 5.5 Chatbot

1. The question is normalised (lower case, punctuation and stop words removed).
2. It is scored against the stored FAQ questions and keywords (keyword overlap or TF-IDF similarity).
3. If the best score is at least the threshold (default 0.5), the stored answer is returned with the matched FAQ id.
4. Otherwise the bot replies that it is unsure and offers a button to raise a complaint through the Help Desk.

An optional upgrade is to send the question and the top FAQ entries to an LLM API so the answer stays grounded in university text. The FAQ table remains the single source of truth, and admins manage it through the FAQ endpoints. The chatbot never reveals personal data of other users.

### 5.6 Notification events

NotificationService is the one shared service every module uses. Each notification has a recipient, type, title, message, link and read flag.

| Event | Raised by | Recipient |
| --- | --- | --- |
| Complaint status changed | Member 01 | Student |
| Registration confirmed or rejected | Member 02 | Student |
| Eligibility published or overridden | Member 02 | Student |
| Exam timetable published | Member 02 | Registered students and lecturers |
| Repeat or medical approved or rejected | Member 02 | Student |
| Result rejected | Member 03 | Lecturer |
| Result published or revised | Member 03 | Affected students |
| Dean's List generated | Member 04 | Listed students |

## 6. Member 02: academic, registration and examination logic

### 6.1 Academic calendar

- An academic year has a name (2025/2026), start date, end date and status UPCOMING, ACTIVE or CLOSED. Only one year may be ACTIVE; activating a new one closes the previous one.
- A semester belongs to one year, has a number (1 or 2), a registration window, a teaching period and an exam period. Only one semester may be ACTIVE at a time.
- Dates must be consistent: registration opens before teaching starts, and exams fall after teaching ends. A year or semester that already has registrations or results cannot be deleted, only closed.

### 6.2 Courses and subjects

- A course is a degree programme, for example BSc in Computer Science or BSc in Electronics.
- A subject has a unique code (for example CSC101), name, credits, level, semester number, stream and a flag isGpaSubject.
- The stream decides which GPA a subject feeds: COMPUTER\_SCIENCE subjects count toward the Computer Science GPA, ELECTRONICS toward the Electronics GPA, COMMON subjects only toward the overall CGPA. Every counted subject also feeds the overall CGPA.
- A subject that already has results cannot change its credits or stream.

### 6.3 Lecturer-subject assignment

- One lecturer can teach many subjects. A subject in a semester can have one or more lecturers, with one marked as the result coordinator.
- Only an assigned lecturer may download the marks template and upload results for that subject and semester. Member 03 calls this check before accepting any upload.

### 6.4 Semester registration

1. The student opens the registration page while the semester registration window is open.
2. The system lists available subjects: those for the student's course, level and semester, plus any approved repeat subjects.
3. The student selects subjects and submits.
4. Validation (default rules): window is open, student is ACTIVE, total credits do not exceed 24, no duplicate subject, and prerequisites are passed if defined.
5. If all rules pass, the registration becomes CONFIRMED automatically. An admin may still reject or modify it.
6. Changes and cancellations are allowed until the window closes.

A student can have only one registration per semester. The registered subject list is what Member 03 uses to confirm that a registration number in an Excel file really belongs in that subject.

### 6.5 Examination eligibility

Eligibility is calculated per student per subject per semester by a rule engine and stored in examination\_records. The student is ELIGIBLE only when every rule passes.

| Rule | Pass condition (default) |
| --- | --- |
| Registration | Registration is CONFIRMED for this subject |
| Attendance | Attendance is at least 80 percent, or the shortfall is covered by an approved medical |
| Discipline | No hold from an open MAJOR or SEVERE disciplinary record or active suspension |
| Student status | Student is ACTIVE |

If a rule fails, the record is NOT\_ELIGIBLE and stores the reason codes so the student can see why. An admin can override with a mandatory written reason, which is kept for audit. Running the calculation again never removes an override.

&#91;embedded content: eligibility check · 4 rules, 1 override\]

The diagram shows the order of the checks; the engine records every failed rule as a reason code. Only an admin can turn a NOT\_ELIGIBLE record into OVERRIDDEN.

### 6.6 Examination timetable

- An entry has subject, date, start time, end time, hall and semester. Entries stay in draft until an admin publishes them.
- Validation: the date lies inside the semester's exam period; the same hall cannot be used by two overlapping entries; and no two subjects that share registered students may overlap.
- Students see only the published entries for subjects they are registered in. Publishing notifies students and lecturers.

### 6.7 Repeat applications

- A student may apply to repeat a subject when the last published grade is below C (default). The subject must have a previous result.
- Maximum attempts per subject: 3 in total (default). Applications are open only in the repeat window of a semester.
- On approval the subject is added to the next registration list. The grade earned in a repeat attempt is capped at C (default) in GPA calculations unless the earlier attempt was covered by an approved medical.

### 6.8 Medical applications

- The student submits within 7 days of the exam date (default), choosing the subject and attaching a medical certificate (PDF or image, up to 5 MB).
- Status flow: PENDING, APPROVED or REJECTED. The admin must give a reason for rejection.
- Approved medical effects: the exam is treated as a first attempt, the result is recorded with grade MC (no GPA impact), the student may sit the next available exam with no grade cap, and any attendance shortfall linked to it is excused.

## 7. Member 03: results and publication logic

### 7.1 Workflow and statuses

A result moves through one controlled pipeline from the lecturer's Excel file to the student's screen. Nothing reaches a student before an admin approves it, and analytics only ever read PUBLISHED rows.

| Status | Meaning | Next step |
| --- | --- | --- |
| UPLOADED | File parsed, rows stored for preview | Validate |
| VALIDATION\_FAILED | One or more row errors found | Lecturer fixes the file and uploads again |
| VALIDATED | All rows clean | Lecturer submits |
| SUBMITTED | Waiting for admin review | Approve or reject |
| REJECTED | Admin gave a reason | Lecturer corrects and resubmits (new version) |
| APPROVED | Admin accepted the marks | Schedule or publish |
| SCHEDULED | Publication date and time set | Auto-publish at that time |
| PUBLISHED | Visible to students, feeds analytics | Revise only through a revision |

&#91;embedded content: result status flow · 8 states\]

Files with errors and rejected submissions return to the lecturer. After publication, every change goes through a tracked revision.

### 7.2 Excel template

The template is generated per subject with Apache POI. Student names and registration numbers are pre-filled from the registered list (Member 02), the sheet is protected except the entry columns, and a hidden cell stores subject code and semester id so a file cannot be uploaded against the wrong subject.

| Column | Content | Rule |
| --- | --- | --- |
| Registration No | Pre-filled | Read only; must match a registered student |
| Student Name | Pre-filled | Informational |
| Attendance Status | PRESENT, ABSENT or MEDICAL | Required |
| Continuous Assessment | Number 0 to CA maximum (default 30) | Required when PRESENT |
| Final Exam | Number 0 to final maximum (default 70) | Required when PRESENT |
| Total | Formula in Excel, recomputed by the server | Ignored on upload |

### 7.3 Validation rules

The server never trusts anything calculated in Excel. It re-reads raw marks and re-computes totals and grades.

1. File checks: extension .xlsx, size up to 10 MB, expected header row, hidden subject cell present.
2. Ownership: the logged-in lecturer is assigned to this subject in this semester.
3. Registration number: every number exists, belongs to an ACTIVE student, and is registered for this subject (Member 02).
4. Eligibility: students that are NOT\_ELIGIBLE must be flagged ABSENT; marks for them are an error.
5. Duplicates: the same registration number twice in the file is an error. A subject-semester that already has an APPROVED or PUBLISHED submission cannot be uploaded again (use a revision).
6. Marks: numeric, not negative, within the CA and final maximums, at most two decimals, no blanks for PRESENT students. ABSENT and MEDICAL rows must have empty marks.
7. Completeness: every registered and eligible student must appear exactly once.

The validation result lists every problem with row number, column, error code and message, so the lecturer can fix everything in one pass. Only a file with zero errors can be submitted. Warnings, such as an unusually high pass rate, do not block submission.

### 7.4 Automatic grade calculation

Total = Continuous Assessment + Final Exam, rounded to the nearest whole mark (half up). The grade and grade point come from the grading\_scale table, so the faculty can change boundaries without code changes. Default scale:

| Marks | Grade | Grade point |
| --- | --- | --- |
| 85 to 100 | A+ | 4.0 |
| 75 to 84 | A | 4.0 |
| 70 to 74 | A- | 3.7 |
| 65 to 69 | B+ | 3.3 |
| 60 to 64 | B | 3.0 |
| 55 to 59 | B- | 2.7 |
| 50 to 54 | C+ | 2.3 |
| 45 to 49 | C | 2.0 |
| 40 to 44 | C- | 1.7 |
| 35 to 39 | D+ | 1.3 |
| 30 to 34 | D | 1.0 |
| 0 to 29 | E | 0.0 |
| Absent | AB | 0.0 (counts as a failed attempt) |
| Medical | MC | Not counted in GPA until the subject is sat |

The pass mark is a grade of C- or better (default). Grades below that make the student eligible to repeat.

### 7.5 Submission and approval

- Submit locks the upload and creates a ResultSubmission with a version number. The lecturer can see its status in the submission history.
- The admin dashboard lists pending submissions with summary figures: students, pass rate, mean mark, grade spread and any warnings. The admin can open every row.
- Approve stores a ResultApproval record (admin, time, optional note). Reject requires a reason, notifies the lecturer and returns the submission to the lecturer for correction. A resubmission creates version 2, 3 and so on; old versions are kept.
- A lecturer cannot approve their own submission, and an admin cannot edit marks directly during approval; corrections always go back through the lecturer.

### 7.6 Scheduling and automatic publication

- Only APPROVED submissions can be scheduled. The admin picks a date and time in the future; changing or cancelling is allowed until the moment of publication.
- A Spring @Scheduled job runs every minute, finds schedules whose time has arrived, publishes them inside one database transaction and marks the schedule DONE. If publishing fails the transaction rolls back and the job retries on the next run.
- Publish now skips the schedule and does the same work immediately.
- On publication the examination\_results rows become visible, students receive a notification, and an event tells Member 04 to refresh GPA summaries for those students.

### 7.7 Revisions

A mistake found after publication is corrected through a revision, never by overwriting silently. A revision stores the old marks and grade, the new marks and grade, the reason, who made it and when. The published row is updated, the student is notified, and analytics, rankings and Dean's List are marked stale and recalculated. Issued transcripts keep their original snapshot but are flagged SUPERSEDED, and a new one can be generated.

## 8. Member 04: analytics, ranking and transcript logic

### 8.1 What counts toward GPA

- Only PUBLISHED results of subjects flagged isGpaSubject count. Subjects with grade MC are excluded until a real grade exists.
- A subject repeated by the student counts once: the latest valid attempt replaces earlier ones, with the grade capped at C (2.0) when it was a normal repeat (default). A repeat after an approved medical is not capped.
- Credits are the weights. A 3-credit subject moves the GPA three times as much as a 1-credit subject.

### 8.2 GPA formulas

All formulas use the same weighted average. Round only the final figure, to 2 decimals, half up.

| Measure | Formula | Subjects included |
| --- | --- | --- |
| Semester GPA | sum(credit x grade point) / sum(credit) | Counted subjects of that semester |
| Year GPA | same formula | All counted subjects of that level (year 1 to 4) |
| Computer Science GPA | same formula | Counted subjects with stream COMPUTER\_SCIENCE |
| Electronics GPA | same formula | Counted subjects with stream ELECTRONICS |
| Overall CGPA | same formula | All counted subjects to date |

The degree class from CGPA uses configurable bands (default): First Class 3.70 and above, Second Upper 3.30 to 3.69, Second Lower 3.00 to 3.29, General pass 2.00 to 2.99. Below 2.00 is a fail class.

### 8.3 Grade distribution

- Student view: the count of each grade across the student's counted subjects, shown as a bar or doughnut chart.
- Admin view: grade counts for a subject, batch, stream or academic year; plus pass rate, mean and median mark, and the highest and lowest marks. The subject performance endpoint returns these for one subject code.

### 8.4 Batch ranking and top performers

- A batch is all ACTIVE students with the same intake year. Ranking uses the overall CGPA and includes only students whose results are published up to the chosen point.
- Competition ranking is used: equal CGPAs (at 2 decimals) share a rank, and the next rank is skipped (1, 2, 2, 4). A configurable tie-breaker (default: higher total credits earned) can be switched on.
- Batch top identifies the top N students overall (default 10). Subject-stream top does the same using the Computer Science GPA or the Electronics GPA, but only for students with at least a minimum number of credits in that stream (default 12).
- Generate stores a snapshot in ranking\_records with the generation time and the user who ran it. Reading rankings returns the latest snapshot, so a student's rank does not change between two page loads.

### 8.5 Dean's List

Generated per academic year. A student is listed when all of these hold (default):

1. Year GPA is at least 3.70.
2. Every registered subject of that year has a published result, so nothing is pending.
3. No grade below C in that year, and no repeat attempt.
4. No MAJOR or SEVERE disciplinary record dated in that year.
5. The student was ACTIVE for the whole year.

Students who miss out go to the excluded list with a reason code: LOW\_GPA, FAILED\_SUBJECT, REPEAT\_ATTEMPT, DISCIPLINARY, INCOMPLETE\_RESULTS or INACTIVE. Entries are ordered by year GPA and the list can be regenerated, replacing the previous version while keeping history.

### 8.6 Transcripts

- A transcript contains: university and faculty header, student details, every semester with subject code, name, credits, grade and grade point, the semester GPA, each year GPA, stream GPAs, CGPA, degree class, issue date and a transcript number such as TR-2026-000123.
- Preview returns JSON for the React page. PDF export renders the same data to a PDF. Issuing an official copy stores a TranscriptRecord with a SHA-256 hash of the data snapshot and adds a line to the report history.
- A QR code on the PDF links to the public verify endpoint. Verification returns valid or invalid plus limited facts (name, programme, CGPA, issue date), never full marks.
- A student can only download their own transcript; an admin can issue any. Only published results appear, and a revised result marks earlier transcripts SUPERSEDED.

### 8.7 When figures are recalculated

Performance summaries are cached per student and semester. They are recomputed when a result batch is published, when a published mark is revised, when a repeat grade arrives and when an admin triggers a regeneration. Rankings and the Dean's List are not recomputed automatically; an admin generates them on purpose so published lists stay stable.

## 9. Worked example: one student, two semesters

Student SC/2022/001 has taken four subjects in each of two semesters. All results are published. This example is the reference test case for the GPA code.

| Semester | Subject | Stream | Credits | Marks | Grade | Grade point | Credit x point |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 1 | CSC101 Programming Fundamentals | Computer Science | 3 | 82 | A | 4.0 | 12.0 |
| 1 | ELE101 Basic Electronics | Electronics | 3 | 68 | B+ | 3.3 | 9.9 |
| 1 | MAT101 Calculus | Common | 3 | 58 | B- | 2.7 | 8.1 |
| 1 | CSC102 Discrete Mathematics | Computer Science | 2 | 91 | A+ | 4.0 | 8.0 |
| 2 | CSC201 Data Structures | Computer Science | 3 | 77 | A | 4.0 | 12.0 |
| 2 | ELE201 Digital Electronics | Electronics | 3 | 62 | B | 3.0 | 9.0 |
| 2 | MAT201 Linear Algebra | Common | 3 | 71 | A- | 3.7 | 11.1 |
| 2 | CSC202 Databases | Computer Science | 2 | 47 | C | 2.0 | 4.0 |

Results, step by step:

| Measure | Working | Result |
| --- | --- | --- |
| Semester 1 GPA | 38.0 / 11 credits | 3.45 |
| Semester 2 GPA | 36.1 / 11 credits | 3.28 |
| Year 1 GPA | (38.0 + 36.1) / 22 = 74.1 / 22 | 3.37 |
| Computer Science GPA | (12.0 + 8.0 + 12.0 + 4.0) / 10 credits = 36.0 / 10 | 3.60 |
| Electronics GPA | (9.9 + 9.0) / 6 credits = 18.9 / 6 | 3.15 |
| Overall CGPA | 74.1 / 22 | 3.37 (Second Upper) |

Grade distribution for the eight subjects: A+ x1, A x2, A- x1, B+ x1, B x1, B- x1, C x1.

Dean's List check for year 1: year GPA 3.37 is below 3.70, so the student is excluded with reason LOW\_GPA, even though there is no failure or discipline problem.

## 10. End-to-end flow across all four modules

This is the full life cycle that integration tests must cover.

1. Admin creates the academic year, semester, course and subjects, and assigns lecturers (Member 02).
2. Admin creates student and lecturer accounts (Member 01).
3. Students register for the semester; registrations are confirmed (Member 02).
4. Eligibility is calculated, taking attendance and disciplinary holds into account; the timetable is published (Members 01 and 02).
5. Exams are held. A student with a valid medical submits it for approval (Member 02).
6. The lecturer downloads the template, fills the marks, uploads, previews, validates and submits (Member 03).
7. The admin reviews, then approves or rejects with a reason (Member 03).
8. The admin schedules publication; the scheduler publishes at the set time; students are notified (Members 01 and 03).
9. GPA, CGPA, stream GPAs and grade distribution are recalculated from the new published results (Member 04).
10. The admin generates the batch ranking, the Dean's List and official transcripts (Member 04).
11. Failed students apply to repeat; approved repeats feed back into the next registration (Member 02).
12. Any correction later goes through a revision, which triggers recalculation and flags old transcripts (Members 03 and 04).

&#91;embedded content: end-to-end flow · 9 steps across 4 modules\]

Failed subjects loop back through repeat applications into the next registration. Corrections to published marks loop back through a revision into the recalculation step.

## 11. Tools, technologies and setup

Versions are recommendations. At project start, check the latest stable release of each tool, then pin the exact versions in pom.xml and package.json so every team member builds the same thing.

### 11.1 Technology stack

| Layer | Tool | Recommended version | Purpose |
| --- | --- | --- | --- |
| Language (backend) | Java | 21 LTS (17 minimum) | Spring Boot application |
| Framework | Spring Boot | Latest stable 3.x | REST API, dependency injection, scheduling |
| Build | Maven | 3.9 or newer (use the wrapper mvnw) | Dependencies and packaging |
| Database | MySQL | 8.0 or 8.4 LTS | Relational storage, utf8mb4 |
| Migrations | Flyway | Matches Spring Boot | Versioned schema scripts |
| Frontend | React with Vite | React 18 or newer, Node 20 or 22 LTS | Single-page application |
| Containers | Docker and Docker Compose | Latest | Local MySQL and repeatable runs |
| Version control | Git and GitHub | Latest | Branches and pull requests |

### 11.2 Backend libraries

| Library | Used by | Purpose |
| --- | --- | --- |
| spring-boot-starter-web | All | REST controllers |
| spring-boot-starter-data-jpa | All | Hibernate and repositories |
| spring-boot-starter-security and jjwt | Member 01 | Authentication, JWT, role checks (@PreAuthorize) |
| spring-boot-starter-validation | All | @Valid on request DTOs |
| spring-boot-starter-mail | Member 01 | Password reset and notification emails |
| poi and poi-ooxml (Apache POI) | Member 03 | Create the Excel template and read uploaded .xlsx files |
| openpdf, or flying-saucer with Thymeleaf | Member 04 | Transcript PDF generation |
| zxing (core, javase) | Member 04 | QR code for transcript verification |
| mapstruct and lombok | All | DTO mapping and less boilerplate |
| springdoc-openapi | All | Swagger UI at /swagger-ui.html |
| mysql-connector-j | All | JDBC driver |
| JUnit 5, Mockito, Testcontainers, JaCoCo | All | Unit tests, MySQL integration tests, coverage |

### 11.3 Frontend libraries

| Library | Purpose |
| --- | --- |
| React Router | Pages and role-protected routes |
| Axios | HTTP client with an interceptor that adds the JWT and refreshes it on 401 |
| TanStack Query | Server-state caching and loading states |
| React Hook Form and Zod | Forms with validation that mirrors backend rules |
| MUI, or Tailwind CSS with shadcn/ui | UI components |
| Recharts | GPA line charts, grade distribution bars and doughnuts, comparison charts |
| SheetJS (xlsx) | Client-side Excel preview before upload |
| react-pdf, or an iframe | Transcript PDF preview |
| date-fns | Date handling for schedules and timetables |
| Vitest and React Testing Library | Component tests |

### 11.4 Developer tools

- IntelliJ IDEA (backend) and VS Code (frontend), with the Lombok and MapStruct plugins enabled.
- MySQL Workbench or DBeaver to inspect data. Postman or Swagger UI to try endpoints.
- Draw.io or Mermaid for diagrams. ESLint and Prettier for frontend style; Checkstyle or Spotless for Java.

### 11.5 Configuration keys

Secrets come from environment variables (.env, never committed). Business rules come from application.yml or database tables so that the faculty can change them.

| Key | Default | Meaning |
| --- | --- | --- |
| DB\_URL, DB\_USER, DB\_PASS | local MySQL sfis\_db | Database connection |
| app.jwt.secret | from environment | Token signing key (at least 32 random characters) |
| app.jwt.expiration-ms | 1800000 | Access token life (30 minutes) |
| app.jwt.refresh-expiration-ms | 604800000 | Refresh token life (7 days) |
| app.security.max-failed-logins | 5 | Failed logins before a lock |
| app.security.lock-minutes | 15 | Lock duration |
| app.cors.allowed-origins | http://localhost:5173 | React dev server |
| app.storage.base-path | ./uploads | Excel, medical and PDF files |
| app.registration.max-credits | 24 | Credit limit per semester |
| app.eligibility.min-attendance | 80 | Attendance percent required |
| app.repeat.max-attempts | 3 | Attempts per subject |
| app.repeat.grade-cap | C | Highest grade for a normal repeat |
| app.medical.submit-days | 7 | Days allowed after the exam |
| app.result.ca-max / final-max | 30 / 70 | Marks split |
| app.deans-list.min-gpa | 3.70 | Dean's List threshold |
| app.ranking.top-n | 10 | Size of the top list |
| app.chatbot.min-score | 0.5 | FAQ match threshold |

### 11.6 Setup and daily commands

```
# 1. Database (Docker option)
docker compose up -d mysql

# 2. Backend
cd sfis-backend
cp .env.example .env            # fill DB and JWT values
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
# Flyway creates tables and seeds roles, an admin user, grading scale, FAQs

# 3. Frontend
cd sfis-frontend
npm install
npm run dev                     # http://localhost:5173

# 4. Tests
./mvnw test                     # backend
npm run test                    # frontend
```

Useful addresses: API at http://localhost:8080/api/v1, Swagger UI at http://localhost:8080/swagger-ui.html. Change the seeded admin password immediately on any shared machine.

### 11.7 API conventions

- Every JSON response uses the envelope { success, message, data, timestamp }. Errors use { success: false, status, error, message, path, timestamp }.
- Pagination parameters: page (from 0), size (default 20) and sort, for example sort=createdAt,desc. Lists return content plus totals.
- Dates use ISO 8601. File uploads use multipart/form-data. Money is not used in this system.

| Status | When |
| --- | --- |
| 400 | Validation of the request body failed |
| 401 | Missing, invalid or expired token |
| 403 | Role not allowed, or a student requested someone else's data |
| 404 | Resource does not exist |
| 409 | Duplicate or state conflict, for example registering twice |
| 422 | A business rule failed, for example credit limit exceeded; the message names the rule |
| 500 | Unexpected error; details are logged, never returned |

### 11.8 Main frontend pages by member

| Member | Pages |
| --- | --- |
| 01 | Login, student profile, admin student management, lecturer profile, disciplinary submission, Help Desk, complaint tracking, chatbot widget, notification bell |
| 02 | Course management, academic year and semester management, subject editor, lecturer assignment, semester registration, eligibility, exam timetable, repeat application, medical form, admin repeat and medical approvals |
| 03 | Result upload with template download, Excel preview and validation, submission history, admin approval dashboard, rejection dialog, publication scheduler, student published results |
| 04 | Student analytics dashboard, semester and year GPA, Computer Science and Electronics GPA, overall GPA, grade distribution charts, admin analytics, batch ranking, Dean's List, transcript preview and PDF download |

Routes are guarded by role: a student never sees admin pages, and the menu is built from the role in the JWT.

## 12. AI agent guide

This section is written for an AI coding agent (or a developer prompting one). Paste 12.1 into the agent's system prompt or project instructions, and keep the rest as reference material.

### 12.1 Project brief (paste-ready)

```
You are working on SFIS, a university science faculty information system.
Stack: Java 21, Spring Boot 3.x, Spring Data JPA, Spring Security with JWT,
MySQL 8, Flyway, Maven; frontend React with Vite. Base package
com.university.sfis. All APIs live under /api/v1.
Four modules, each owned by one team member: user (Member 01), academic
(Member 02), result (Member 03), analytics (Member 04). Roles: STUDENT,
LECTURER, ADMIN.
Rules: work only inside the module you are asked to change; call other
modules through their service interfaces; change the database only with a
new Flyway migration; keep controllers thin and put logic in services;
never return entities from controllers; never hard-code business constants.
Only PUBLISHED results feed GPA, ranking, Dean's List and transcripts.
If a requirement is unclear, ask before coding.
```

### 12.2 Ground rules

Do:

- Read the existing code of the module and the endpoint list before writing anything.
- Follow the layering: Controller, Service (interface and impl), Repository, Entity, DTO and MapStruct mapper.
- Add @PreAuthorize on every new endpoint using the role table in section 3.
- Check that a STUDENT can only access their own studentId.
- Write unit tests for every business rule, especially eligibility, marks validation, grade calculation and GPA formulas.
- Use BigDecimal with RoundingMode.HALF\_UP for marks, grade points and GPA. Never use float or double for these.
- Read thresholds from configuration or the grading\_scale table.

Do not:

- Edit another member's package, table or migration range without being told to.
- Edit a Flyway migration that has been merged; add a new file in your own range.
- Inject another module's repository. Use its service.
- Trust marks, totals or grades sent from Excel or from the browser; always recompute on the server.
- Hard-delete students, results, submissions or transcripts. Use status changes.
- Log passwords, tokens or personal data, or return stack traces to the client.

### 12.3 Where to change what

| You want to... | Edit |
| --- | --- |
| Add or change an endpoint | The controller, service and DTOs in the owning module, then update the endpoint list document |
| Change a table | A new Flyway file in your range (V100s Member 01, V200s Member 02, V300s Member 03, V400s Member 04) and the matching entity |
| Change grade boundaries or points | Rows in grading\_scale (a new migration or admin screen), not code |
| Change eligibility rules | EligibilityRuleEngine in academic/eligibility/logic and its tests |
| Add an Excel validation | A validator class in result/upload/validation and register it in ResultUploadService |
| Change GPA maths | The calculators in analytics/calculation, then update the worked example in section 9 |
| Send a notification | Call NotificationService.send(...) from your service |
| Add a public endpoint | SecurityConfig permit list, with a reason in the pull request |
| Add a configuration value | application.yml, a @ConfigurationProperties class, and the table in section 11.5 |

### 12.4 Task recipes

Add a new endpoint

1. Define the request and response DTOs and validation annotations.
2. Add the method to the service interface and implement it with the business rule.
3. Add the controller method with the right HTTP verb, path and @PreAuthorize.
4. Add unit tests for the service and a MockMvc test for the role checks.
5. Add the endpoint to the API document and Swagger annotations.

Add a business rule

1. Find the rule's home in sections 5 to 8 and read the current wording.
2. Make the threshold configurable.
3. Implement it in the service or rule engine, return a 422 with a clear message or reason code when it fails.
4. Add tests for the pass case, the fail case and the boundary value.
5. Update this document.

Add a database change

1. Create the next migration file in your range, for example V205\_\_m2\_add\_attendance\_records.sql.
2. Add the entity and repository. Keep hibernate ddl-auto set to validate.
3. Run the app against an empty database to prove all migrations apply in order.

Add a chart to an analytics page

1. Return the data from a Member 04 endpoint as a plain list of label and value pairs.
2. Render it with Recharts in a dashboard component.
3. Handle loading, empty and error states.

### 12.5 Definition of done

- The code compiles and all tests pass with ./mvnw test.
- Business rules have tests with boundary values.
- Role and ownership checks are tested (a student cannot read another student's data).
- Migrations apply on an empty database.
- The API and this document are updated if behaviour changed.
- No secrets, credentials or uploaded files are committed.

### 12.6 Machine-readable summary

```
{
  "system": "SFIS",
  "basePath": "/api/v1",
  "roles": ["STUDENT", "LECTURER", "ADMIN"],
  "modules": {
    "user":      {"owner": "Member 01", "migrations": "V100-V199"},
    "academic":  {"owner": "Member 02", "migrations": "V200-V299"},
    "result":    {"owner": "Member 03", "migrations": "V300-V399"},
    "analytics": {"owner": "Member 04", "migrations": "V400-V499"}
  },
  "enums": {
    "stream": ["COMPUTER_SCIENCE", "ELECTRONICS", "COMMON"],
    "studentStatus": ["ACTIVE", "SUSPENDED", "WITHDRAWN", "GRADUATED"],
    "complaintStatus": ["OPEN", "IN_PROGRESS", "RESOLVED", "REJECTED"],
    "disciplinarySeverity": ["MINOR", "MAJOR", "SEVERE"],
    "registrationStatus": ["PENDING", "CONFIRMED", "REJECTED", "CANCELLED"],
    "eligibility": ["ELIGIBLE", "NOT_ELIGIBLE", "OVERRIDDEN"],
    "approval": ["PENDING", "APPROVED", "REJECTED"],
    "attendance": ["PRESENT", "ABSENT", "MEDICAL"],
    "resultStatus": ["UPLOADED", "VALIDATION_FAILED", "VALIDATED", "SUBMITTED",
                     "REJECTED", "APPROVED", "SCHEDULED", "PUBLISHED"],
    "deansListExclusion": ["LOW_GPA", "FAILED_SUBJECT", "REPEAT_ATTEMPT",
                           "DISCIPLINARY", "INCOMPLETE_RESULTS", "INACTIVE"]
  },
  "gpa": {
    "formula": "sum(credit * gradePoint) / sum(credit)",
    "rounding": "2 decimals HALF_UP",
    "source": "PUBLISHED results only"
  },
  "dependencies": {
    "result":    ["academic.RegistrationService", "academic.SubjectAssignmentService",
                  "academic.EligibilityService", "user.NotificationService"],
    "analytics": ["result.StudentResultService", "academic.SubjectService",
                  "user.DisciplinaryService", "academic.RepeatApplicationService"],
    "academic":  ["user.DisciplinaryService", "user.StudentService",
                  "user.NotificationService"]
  }
}
```

### 12.7 Glossary

| Term | Meaning |
| --- | --- |
| Batch | All students with the same intake year |
| Stream | Subject group: Computer Science, Electronics or Common |
| GPA | Credit-weighted grade point average for a period or stream |
| CGPA | Cumulative GPA over all counted subjects to date |
| Dean's List | Yearly list of top-performing students meeting the criteria in section 8.5 |
| Eligibility | Permission to sit a subject's exam in a semester |
| Repeat | Sitting a subject again after a low grade |
| Medical | Approved absence from an exam, recorded as MC |
| Submission | One lecturer's validated marks for a subject and semester, sent for approval |
| Revision | A tracked correction of a published mark |
| Transcript | Official record of all results, GPAs and class, with a verification number |

### 12.8 Acceptance scenarios

These are the first tests to automate.

| Given | When | Then |
| --- | --- | --- |
| Marks 74 and 75 in the grading table | Grades are calculated | 74 is A- (3.7) and 75 is A (4.0) |
| The worked example in section 9 | GPA is calculated | Semester GPAs 3.45 and 3.28, CGPA 3.37, Computer Science GPA 3.60, Electronics GPA 3.15 |
| An Excel file with a repeated registration number | It is validated | Status VALIDATION\_FAILED with a duplicate error naming the row |
| A lecturer not assigned to the subject | They upload a file | 403 |
| A student 80 percent attended, an open MAJOR disciplinary record | Eligibility runs | NOT\_ELIGIBLE with reason DISCIPLINE |
| A submission APPROVED and scheduled for 10:00 | The scheduler runs at 10:01 | Results are PUBLISHED, the student is notified, the summaries refresh |
| A published mark is revised | The revision is saved | Revision row exists, old transcript is SUPERSEDED, GPA is recalculated |
| Student A calls analytics for student B | Request is made | 403 |
| Two students share CGPA 3.60 | The ranking is generated | Both have rank 1 and the next student has rank 3 |
| A student with year GPA 3.80 and a MAJOR disciplinary record that year | The Dean's List is generated | Excluded with reason DISCIPLINARY |

### 12.9 Open questions: ask a human before deciding

1. The real grade boundaries, pass mark and grade points of the faculty.
2. The real eligibility rules (attendance percentage, whether fees are checked) and whether attendance is captured in SFIS or imported.
3. Repeat rules: grade cap, maximum attempts and when repeats are allowed.
4. The Dean's List GPA threshold and any extra conditions.
5. Tie-break rules for ranking and the minimum credits for stream rankings.
6. Registration number format and the degree class bands.
7. Whether the chatbot should use an external LLM or only stored FAQs.
8. Whether registration needs manual admin confirmation or may be automatic.

### 12.10 Prompt templates

- Feature: In the result module, implement POST /results/validate. Follow section 7.3 for the rules. Return row-level errors. Add unit tests per rule. Do not touch the academic module; use RegistrationService.
- Bug: GPA for the worked example in section 9 returns 3.36. Find the rounding or weighting mistake in analytics/calculation, fix it and add a regression test.
- Review: Review this pull request against section 12.2 and 12.5. List any rule violations, missing role checks and missing tests.
- Migration: Add table attendance\_records for the academic module as V205 with a unique key on student, subject and semester. Add the entity and repository.

### 12.11 Common pitfalls

- Using double for marks or GPA and getting 3.4499999 instead of 3.45.
- Counting MC subjects or non-GPA subjects in the GPA, or counting a repeated subject twice.
- Letting a student read analytics, transcripts or disciplinary records of another student by changing the id in the URL.
- Publishing results from SUBMITTED or APPROVED rows, or letting analytics read unpublished rows.
- Forgetting that the scheduler must be idempotent: the same schedule must never publish twice.
- Editing an already merged migration, which breaks everyone's local database.
- Recomputing rankings on every page load so that a student's rank changes between refreshes.
- Hard-coding the grade scale or the 80 percent attendance figure inside the code.
