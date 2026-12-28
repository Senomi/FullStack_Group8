import type { ReactNode } from 'react'

interface PagePlaceholderProps {
  title: string
  description: string
  owner: string
  endpoints?: string[]
  children?: ReactNode
}

export function PagePlaceholder({
  title,
  description,
  owner,
  endpoints = [],
  children,
}: PagePlaceholderProps) {
  return (
    <section className="page">
      <header className="page-header">
        <div>
          <p className="page-eyebrow">{owner}</p>
          <h2>{title}</h2>
          <p className="page-description">{description}</p>
        </div>
        <span className="status-pill">Placeholder</span>
      </header>

      {children}

      <div className="placeholder-grid">
        <article className="card">
          <h3>What to build here</h3>
          <p>
            This screen is intentionally empty. Implement the UI, wire it to the
            shared API client and add tests inside this member's folder.
          </p>
          <ul className="checklist">
            <li>Replace this placeholder with the real page component.</li>
            <li>Use TanStack Query for server state and the shared API client.</li>
            <li>Keep role checks in sync with the backend @PreAuthorize rules.</li>
            <li>Add a Vitest test for the main user flow.</li>
          </ul>
        </article>

        <article className="card">
          <h3>Related endpoints</h3>
          {endpoints.length > 0 ? (
            <ul className="endpoint-list">
              {endpoints.map((endpoint) => (
                <li key={endpoint}>
                  <code>{endpoint}</code>
                </li>
              ))}
            </ul>
          ) : (
            <p>See the API contract for the routes used by this page.</p>
          )}
        </article>
      </div>
    </section>
  )
}
