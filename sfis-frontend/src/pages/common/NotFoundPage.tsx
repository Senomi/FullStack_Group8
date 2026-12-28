import { Link } from 'react-router-dom'

export function NotFoundPage() {
  return (
    <div className="center-shell">
      <p className="page-eyebrow">404</p>
      <h1>Page not found</h1>
      <p className="page-description">
        The page you requested does not exist or has moved.
      </p>
      <Link className="button button-primary" to="/dashboard">
        Back to dashboard
      </Link>
    </div>
  )
}
