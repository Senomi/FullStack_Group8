import { Link } from 'react-router-dom'

export function ForbiddenPage() {
  return (
    <div className="center-shell">
      <p className="page-eyebrow">403</p>
      <h1>Access denied</h1>
      <p className="page-description">
        Your role does not allow access to this screen.
      </p>
      <Link className="button button-primary" to="/dashboard">
        Back to dashboard
      </Link>
    </div>
  )
}
