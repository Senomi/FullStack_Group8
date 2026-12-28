import { useNavigate } from 'react-router-dom'
import { useAuth } from '../auth/AuthContext'

export function Navbar() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()

  const handleLogout = () => {
    logout()
    navigate('/login', { replace: true })
  }

  return (
    <header className="navbar">
      <div>
        <p className="navbar-eyebrow">Science Faculty Information System</p>
        <h1 className="navbar-title">Academic operations console</h1>
      </div>

      <div className="navbar-user">
        <div className="navbar-user-text">
          <strong>{user?.fullName ?? 'Unknown user'}</strong>
          <span>{user?.email}</span>
        </div>
        {user ? <span className="role-badge">{user.role}</span> : null}
        <button
          type="button"
          className="button button-ghost"
          onClick={handleLogout}
        >
          Sign out
        </button>
      </div>
    </header>
  )
}
