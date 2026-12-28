# Contributing to SFIS

## Branch model

```
main
└─ develop
   ├─ feature/m1-auth
   ├─ feature/m2-registration
   ├─ feature/m3-excel-validation
   └─ feature/m4-gpa
```

- `main` is stable and only receives reviewed merges from `develop`.
- `develop` integrates completed feature work.
- Branch from `develop` using `feature/m<member>-<short-description>` or `fix/m<member>-<...>`.
- One feature (or one coherent fix) per pull request.

## Commit messages

```
feat(m3): add excel marks validation
fix(m4): correct CGPA rounding for repeated subjects
chore(m1): add auth integration test
docs: update endpoint list
```

## Ownership rules

- Work only inside your module package:
  - Member 01 → `user/`
  - Member 02 → `academic/`
  - Member 03 → `result/`
  - Member 04 → `analytics/`
- Cross-module access uses the other module's **service interface**, never its repository or table.
- Shared packages (`common`, `config`, `security`, `exception`) require review from at least one
  other member.
- Never edit a Flyway migration that has already been merged; add a new file.

## Database migrations

| Member | Version range |
| --- | --- |
| Member 01 | `V100`–`V199` |
| Member 02 | `V200`–`V299` |
| Member 03 | `V300`–`V399` |
| Member 04 | `V400`–`V499` |

Use snake_case plural table names and keep `spring.jpa.hibernate.ddl-auto=validate` in the `dev`
and `prod` profiles. Flyway owns the schema.

## Layering

```
Controller  → HTTP only, @Valid, @PreAuthorize
Service     → business logic (interface + impl)
Repository  → Spring Data JPA interfaces only
Entity      → maps 1:1 to a table, never returned by a controller
DTO         → request/response objects, mapped with MapStruct
```

Business constants (grade scale, attendance threshold, credit limit) live in `application.yml` or
database tables, never hard-coded.

## Pull request checklist

- [ ] `.\scripts\verify.ps1` passes (backend build + tests, frontend build).
- [ ] New endpoints have `@PreAuthorize` with the correct role.
- [ ] A student cannot read another student's data (ownership check tested).
- [ ] New business rules have unit tests, including boundary values.
- [ ] New/changed tables use a new migration in your version range.
- [ ] No secrets, `.env` files, uploads or generated build output committed.
- [ ] The API document and this repository's docs are updated when behaviour changes.

## Definition of done

- The code compiles and all tests pass.
- Role and ownership checks are covered by tests.
- Migrations apply cleanly on an empty database.
- No stack traces or personal data are returned to clients.
