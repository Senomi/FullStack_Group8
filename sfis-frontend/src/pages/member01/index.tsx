import { PagePlaceholder } from '../../components/PagePlaceholder'
import { useAuth } from '../../auth/AuthContext'

export function UsersPage() {
  return (
    <PagePlaceholder
      title="Users"
      description="Search accounts, change roles and activate or deactivate access."
      owner="Member 01"
      endpoints={[
        'GET /users',
        'GET /users/{id}',
        'PATCH /users/{id}/status',
        'PUT /users/{id}/role',
        'GET /roles',
      ]}
    />
  )
}

export function StudentsPage() {
  return (
    <PagePlaceholder
      title="Students"
      description="Browse student profiles with filters for batch, stream and status."
      owner="Member 01"
      endpoints={[
        'GET /students',
        'POST /students',
        'GET /students/{id}',
        'PUT /students/{id}',
        'DELETE /students/{id}',
        'GET /students/search',
      ]}
    />
  )
}

export function LecturersPage() {
  return (
    <PagePlaceholder
      title="Lecturers"
      description="Manage lecturer profiles and their contact information."
      owner="Member 01"
      endpoints={[
        'GET /lecturers',
        'POST /lecturers',
        'GET /lecturers/{id}',
        'PUT /lecturers/{id}',
        'DELETE /lecturers/{id}',
      ]}
    />
  )
}

export function DisciplinaryPage() {
  return (
    <PagePlaceholder
      title="Disciplinary records"
      description="Submit and track disciplinary cases, including resolve and close actions."
      owner="Member 01"
      endpoints={[
        'POST /disciplinary',
        'GET /disciplinary',
        'GET /disciplinary/student/{studentId}',
        'PATCH /disciplinary/{id}/status',
      ]}
    />
  )
}

export function ComplaintsPage() {
  return (
    <PagePlaceholder
      title="Complaints help desk"
      description="Students raise complaints while staff triage, reply and resolve cases."
      owner="Member 01"
      endpoints={[
        'POST /complaints',
        'GET /complaints/my',
        'GET /complaints/all',
        'PATCH /complaints/{id}/status',
        'GET /complaints/{id}/comments',
        'POST /complaints/{id}/comments',
      ]}
    />
  )
}

export function ChatbotPage() {
  return (
    <PagePlaceholder
      title="Chatbot and FAQs"
      description="Ask university questions and maintain the FAQ knowledge base."
      owner="Member 01"
      endpoints={[
        'POST /chatbot/ask',
        'GET /chatbot/faqs',
        'POST /chatbot/faqs',
        'PUT /chatbot/faqs/{id}',
        'DELETE /chatbot/faqs/{id}',
      ]}
    />
  )
}

export function NotificationsPage() {
  return (
    <PagePlaceholder
      title="Notifications"
      description="Read personal notifications and send announcements to users or roles."
      owner="Member 01"
      endpoints={[
        'GET /notifications/my',
        'GET /notifications/my/unread-count',
        'PATCH /notifications/{id}/read',
        'PATCH /notifications/read-all',
        'POST /notifications',
      ]}
    />
  )
}

export function ProfilePage() {
  const { user } = useAuth()

  return (
    <PagePlaceholder
      title="My profile"
      description="View your account details and maintain your contact information."
      owner="Member 01"
      endpoints={[
        'GET /auth/me',
        'POST /auth/change-password',
        'GET /students/me',
        'PUT /students/me',
        'GET /lecturers/me',
        'PUT /lecturers/me',
      ]}
    >
      <article className="card profile-card">
        <dl className="profile-grid">
          <div>
            <dt>Full name</dt>
            <dd>{user?.fullName ?? 'Not available'}</dd>
          </div>
          <div>
            <dt>Email</dt>
            <dd>{user?.email ?? 'Not available'}</dd>
          </div>
          <div>
            <dt>Role</dt>
            <dd>{user?.role ?? 'Not available'}</dd>
          </div>
          <div>
            <dt>Status</dt>
            <dd>{user?.status ?? 'Not available'}</dd>
          </div>
        </dl>
      </article>
    </PagePlaceholder>
  )
}
