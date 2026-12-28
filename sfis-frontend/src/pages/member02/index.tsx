import { PagePlaceholder } from '../../components/PagePlaceholder'

export function AcademicYearsPage() {
  return (
    <PagePlaceholder
      title="Academic years"
      description="Maintain academic years and choose the single active year."
      owner="Member 02"
      endpoints={[
        'GET /academic-years',
        'POST /academic-years',
        'GET /academic-years/current',
        'PUT /academic-years/{id}',
        'PATCH /academic-years/{id}/activate',
        'DELETE /academic-years/{id}',
      ]}
    />
  )
}

export function SemestersPage() {
  return (
    <PagePlaceholder
      title="Semesters"
      description="Manage semester dates, registration windows and status."
      owner="Member 02"
      endpoints={[
        'GET /semesters',
        'POST /semesters',
        'GET /semesters/current',
        'PUT /semesters/{id}',
        'PATCH /semesters/{id}/status',
        'DELETE /semesters/{id}',
      ]}
    />
  )
}

export function CoursesPage() {
  return (
    <PagePlaceholder
      title="Courses"
      description="Maintain degree programmes and the subjects attached to each course."
      owner="Member 02"
      endpoints={[
        'GET /courses',
        'POST /courses',
        'GET /courses/{id}',
        'PUT /courses/{id}',
        'DELETE /courses/{id}',
      ]}
    />
  )
}

export function SubjectsPage() {
  return (
    <PagePlaceholder
      title="Subjects"
      description="Manage subject codes, credits, levels, streams and GPA flags."
      owner="Member 02"
      endpoints={[
        'GET /subjects',
        'POST /subjects',
        'GET /subjects/{id}',
        'GET /subjects/code/{subjectCode}',
        'PUT /subjects/{id}',
        'DELETE /subjects/{id}',
      ]}
    />
  )
}

export function SubjectAssignmentsPage() {
  return (
    <PagePlaceholder
      title="Subject assignments"
      description="Assign lecturers to subjects and semesters and review teaching loads."
      owner="Member 02"
      endpoints={[
        'GET /subject-assignments',
        'POST /subject-assignments',
        'PUT /subject-assignments/{id}',
        'DELETE /subject-assignments/{id}',
        'GET /subject-assignments/my',
        'GET /subjects/{subjectId}/lecturers',
      ]}
    />
  )
}

export function RegistrationsPage() {
  return (
    <PagePlaceholder
      title="Semester registrations"
      description="Students register for subjects while staff confirm or reject requests."
      owner="Member 02"
      endpoints={[
        'GET /registrations/available',
        'POST /registrations',
        'GET /registrations/my',
        'PUT /registrations/{id}',
        'DELETE /registrations/{id}',
        'GET /registrations',
        'PATCH /registrations/{id}/status',
      ]}
    />
  )
}

export function EligibilityPage() {
  return (
    <PagePlaceholder
      title="Examination eligibility"
      description="Calculate eligibility from registration, attendance, holds and medical approvals."
      owner="Member 02"
      endpoints={[
        'GET /eligibility/my',
        'GET /eligibility/student/{studentId}',
        'GET /eligibility',
        'POST /eligibility/calculate',
        'PUT /eligibility/{id}/override',
      ]}
    />
  )
}

export function ExamTimetablesPage() {
  return (
    <PagePlaceholder
      title="Exam timetables"
      description="Create exam entries, then publish schedules for students and lecturers."
      owner="Member 02"
      endpoints={[
        'GET /exam-timetables',
        'GET /exam-timetables/my',
        'POST /exam-timetables',
        'PUT /exam-timetables/{id}',
        'DELETE /exam-timetables/{id}',
        'PATCH /exam-timetables/{id}/publish',
      ]}
    />
  )
}

export function RepeatApplicationsPage() {
  return (
    <PagePlaceholder
      title="Repeat applications"
      description="Students apply to repeat subjects; administrators approve or reject with a reason."
      owner="Member 02"
      endpoints={[
        'POST /repeat-applications',
        'GET /repeat-applications/my',
        'GET /repeat-applications/{id}',
        'DELETE /repeat-applications/{id}',
        'GET /admin/repeat-applications',
        'POST /admin/repeat-applications/{id}/approve',
        'POST /admin/repeat-applications/{id}/reject',
      ]}
    />
  )
}

export function MedicalApplicationsPage() {
  return (
    <PagePlaceholder
      title="Medical applications"
      description="Upload medical certificates, track decisions and download submitted documents."
      owner="Member 02"
      endpoints={[
        'POST /medical-applications',
        'GET /medical-applications/my',
        'GET /medical-applications/{id}',
        'GET /medical-applications/{id}/document',
        'DELETE /medical-applications/{id}',
        'GET /admin/medical-applications',
        'POST /admin/medical-applications/{id}/approve',
        'POST /admin/medical-applications/{id}/reject',
      ]}
    />
  )
}
