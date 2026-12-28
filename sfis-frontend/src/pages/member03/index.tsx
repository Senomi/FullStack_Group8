import { PagePlaceholder } from '../../components/PagePlaceholder'

export function ResultUploadPage() {
  return (
    <PagePlaceholder
      title="Upload results"
      description="Download the Excel template, upload marks and validate before submitting."
      owner="Member 03"
      endpoints={[
        'GET /results/template',
        'POST /results/upload',
        'GET /results/uploads/{uploadId}',
        'POST /results/validate',
        'DELETE /results/uploads/{uploadId}',
      ]}
    />
  )
}

export function ResultSubmissionsPage() {
  return (
    <PagePlaceholder
      title="Result submissions"
      description="Submit validated results to the administrator and track submission history."
      owner="Member 03"
      endpoints={[
        'POST /results/submit',
        'GET /results/submissions',
        'GET /results/submissions/{id}',
        'POST /results/submissions/{id}/resubmit',
      ]}
    />
  )
}

export function ResultApprovalsPage() {
  return (
    <PagePlaceholder
      title="Result approvals"
      description="Review pending submissions and approve or reject them with a reason."
      owner="Member 03"
      endpoints={[
        'GET /admin/results/pending',
        'GET /admin/results/{id}',
        'POST /admin/results/{id}/approve',
        'POST /admin/results/{id}/reject',
        'GET /admin/results/approved',
      ]}
    />
  )
}

export function ResultPublicationsPage() {
  return (
    <PagePlaceholder
      title="Result publication"
      description="Schedule, reschedule or publish approved results and review pending schedules."
      owner="Member 03"
      endpoints={[
        'POST /admin/results/{id}/schedule',
        'PUT /admin/results/{id}/schedule',
        'DELETE /admin/results/{id}/schedule',
        'GET /admin/results/schedules',
        'POST /admin/results/{id}/publish',
      ]}
    />
  )
}

export function StudentResultsPage() {
  return (
    <PagePlaceholder
      title="Student results"
      description="Students view their published results overall or for a single semester."
      owner="Member 03"
      endpoints={[
        'GET /student/results',
        'GET /student/results/{semesterId}',
      ]}
    />
  )
}

export function ResultRevisionsPage() {
  return (
    <PagePlaceholder
      title="Result revisions"
      description="Review revision history and correct a published mark with a required reason."
      owner="Member 03"
      endpoints={[
        'GET /admin/results/{id}/revisions',
        'POST /admin/results/{id}/revise',
      ]}
    />
  )
}
