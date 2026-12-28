import { useQuery } from '@tanstack/react-query'
import { Link } from 'react-router-dom'
import { healthApi } from '../../api/endpoints'
import { useAuth } from '../../auth/AuthContext'

const modules = [
  {
    owner: 'Member 01',
    title: 'User & support',
    to: '/users',
    description:
      'Authentication, users, students, lecturers, disciplinary records, complaints, chatbot and notifications.',
  },
  {
    owner: 'Member 02',
    title: 'Academic management',
    to: '/academic/years',
    description:
      'Academic years, semesters, courses, subjects, registrations, eligibility, timetables, repeats and medical.',
  },
  {
    owner: 'Member 03',
    title: 'Results & publication',
    to: '/results/upload',
    description:
      'Excel upload, validation, submission, approval, scheduling, publication and revisions.',
  },
  {
    owner: 'Member 04',
    title: 'Analytics & transcripts',
    to: '/analytics/students',
    description:
      'GPA/CGPA, rankings, Dean\u2019s List, transcripts, reports and lookup data.',
  },
]

export function DashboardPage() {
  const { user } = useAuth()
  const health = useQuery({
    queryKey: ['health'],
    queryFn: healthApi.check,
    retry: false,
    refetchInterval: 30000,
  })

  const healthLabel = health.isPending
    ? 'checking'
    : health.isError
      ? 'offline'
      : (health.data?.status.toLowerCase() ?? 'unknown')

  return (
    <section className="page">
      <header className="page-header">
        <div>
          <p className="page-eyebrow">Overview</p>
          <h2>Welcome back, {user?.fullName ?? 'team member'}</h2>
          <p className="page-description">
            This is the shared starting point. Each module below is owned by one
            team member and currently shows placeholders.
          </p>
        </div>
        <span
          className={
            health.isError ? 'status-pill danger' : 'status-pill success'
          }
        >
          API {healthLabel}
        </span>
      </header>

      <div className="module-grid">
        {modules.map((module) => (
          <Link className="card module-card" key={module.to} to={module.to}>
            <span className="page-eyebrow">{module.owner}</span>
            <h3>{module.title}</h3>
            <p>{module.description}</p>
            <span className="module-link">Open module</span>
          </Link>
        ))}
      </div>
    </section>
  )
}
