import { PagePlaceholder } from '../../components/PagePlaceholder'

export function StudentAnalyticsPage() {
  return (
    <PagePlaceholder
      title="Student analytics"
      description="Show CGPA, semester and year GPA, stream GPA and grade distribution charts."
      owner="Member 04"
      endpoints={[
        'GET /analytics/students/{studentId}/summary',
        'GET /analytics/students/{studentId}/gpa/semesters',
        'GET /analytics/students/{studentId}/gpa/years',
        'GET /analytics/students/{studentId}/gpa/streams/{stream}',
        'GET /analytics/students/{studentId}/gpa/overall',
        'GET /analytics/students/{studentId}/grade-distribution',
      ]}
    />
  )
}

export function AdminAnalyticsPage() {
  return (
    <PagePlaceholder
      title="Admin analytics"
      description="University KPIs, grade distribution filters and subject performance."
      owner="Member 04"
      endpoints={[
        'GET /analytics/admin/overview',
        'GET /analytics/admin/grade-distribution',
        'GET /analytics/admin/subjects/{subjectCode}/performance',
      ]}
    />
  )
}

export function RankingsPage() {
  return (
    <PagePlaceholder
      title="Rankings"
      description="Generate batch and stream rankings and expose a student's own rank."
      owner="Member 04"
      endpoints={[
        'GET /analytics/rankings/batches/{intakeYear}',
        'GET /analytics/rankings/batches/{intakeYear}/top',
        'GET /analytics/rankings/batches/{intakeYear}/streams/{stream}/top',
        'POST /analytics/rankings/batches/{intakeYear}/generate',
        'GET /analytics/rankings/my',
      ]}
    />
  )
}

export function DeansListPage() {
  return (
    <PagePlaceholder
      title="Dean's List"
      description="Generate year-wise Dean's List records and explain excluded students."
      owner="Member 04"
      endpoints={[
        'GET /analytics/deans-list',
        'POST /analytics/deans-list/generate',
        'GET /analytics/deans-list/{academicYearId}/excluded',
        'GET /analytics/deans-list/my',
      ]}
    />
  )
}

export function TranscriptsPage() {
  return (
    <PagePlaceholder
      title="Transcripts"
      description="Preview, generate and download transcripts, verify them publicly and review report history."
      owner="Member 04"
      endpoints={[
        'GET /analytics/students/{studentId}/transcript',
        'GET /analytics/students/{studentId}/transcript/pdf',
        'POST /analytics/students/{studentId}/transcript/generate',
        'GET /analytics/transcripts/{transcriptNo}/verify',
        'GET /analytics/reports/history',
      ]}
    />
  )
}

export function LookupsPage() {
  return (
    <PagePlaceholder
      title="Lookups"
      description="Shared dropdown data for grading scale, batches, academic years and students."
      owner="Member 04"
      endpoints={[
        'GET /analytics/lookups/grading-scale',
        'GET /analytics/lookups/batches',
        'GET /analytics/lookups/academic-years',
        'GET /analytics/lookups/students',
      ]}
    />
  )
}
