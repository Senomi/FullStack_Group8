# Sample marks files

These example Excel sheets use the same layout as the template you download from the Upload page:
- Row 1: column headers.
- Row 2: hidden. It records which subject and semester the file is for.
- Row 3 onwards: one student per row.

On the Upload page, enter the Subject ID and Semester ID shown in the table below. Any other IDs are rejected.

| File | Subject ID | Semester ID | What it shows |
|---|---|---|---|
| `marks_subject10_sem1_valid.xlsx` | 10 | 1 | 14 students covering every grade from A+ to E, plus one ABSENT (AB) and one MEDICAL (MC). Student 1 has decimal marks (27.5 + 62.25 = 90). |
| `marks_subject10_sem1_with_errors.xlsx` | 10 | 1 | Fails validation. Each row breaks one rule (see below). |
| `marks_subject10_sem1_corrected.xlsx` | 10 | 1 | A corrected file to upload after an admin rejects subject 10. Student 3 goes from A- to A and student 12 from E to D. |
| `marks_subject11_sem1_valid.xlsx` | 11 | 1 | A second course in the same semester. Shows the "Unusually high pass rate" warning. |
| `marks_subject20_sem2_valid.xlsx` | 20 | 2 | A course in semester 2, so the student semester filter has something to filter. |

Student IDs 1–14 match registration numbers `EG/2021/001`–`EG/2021/014`. Sign in as **Student, ID 1** to see Nimal Perera's results across all three courses.

## Rows in the errors file

| Excel row | Problem | Error code |
|---|---|---|
| 4 | Registration number missing | `REGISTRATION_REQUIRED` |
| 5 | Registration number already used in row 3 | `DUPLICATE_REGISTRATION` |
| 6 | Attendance is `LATE` | `INVALID_ATTENDANCE` (also `MARKS_NOT_ALLOWED`, because only PRESENT rows may have marks) |
| 7 | Continuous assessment 35 (max 30) | `MARK_OUT_OF_RANGE` |
| 8 | Final exam −5 | `NEGATIVE_MARK` |
| 9 | Final exam 75 (max 70) | `MARK_OUT_OF_RANGE` |
| 10 | Final exam mark missing | `MARK_REQUIRED` |
| 11 | ABSENT student with marks | `MARKS_NOT_ALLOWED` |
| 12 | 20.125 has three decimal places | `TOO_MANY_DECIMALS` |
| 13 | Student ID missing | `STUDENT_ID_REQUIRED` |

## Walkthrough

1. **Lecturer (ID 1):** upload `marks_subject10_sem1_with_errors.xlsx`, click Validate, look at the errors, then Discard.
2. **Lecturer:** upload `marks_subject10_sem1_valid.xlsx`, validate it, and submit it.
3. **Admin (ID 2):** reject it with a reason.
4. **Lecturer:** the history page shows the admin's feedback. Upload `marks_subject10_sem1_corrected.xlsx` and submit it; it becomes version 2.
5. **Admin:** approve it, then Publish now. Do the same for the subject 11 and subject 20 files, or schedule one of them for a few minutes ahead.
6. **Student (ID 1):** My Results shows the published results, grouped by semester.
