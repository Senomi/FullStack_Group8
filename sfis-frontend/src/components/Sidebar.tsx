import { NavLink } from 'react-router-dom'
import { navigation } from '../routes/navigation'

export function Sidebar() {
  return (
    <aside className="sidebar">
      <div className="brand">
        <span className="brand-mark">SF</span>
        <div>
          <strong>SFIS</strong>
          <small>Science Faculty</small>
        </div>
      </div>

      <nav className="nav" aria-label="Main navigation">
        {navigation.map((group) => (
          <div className="nav-group" key={group.title}>
            <p className="nav-group-title">
              <span>{group.title}</span>
              {group.owner ? <small>{group.owner}</small> : null}
            </p>
            {group.items.map((item) => (
              <NavLink
                key={item.to}
                to={item.to}
                className={({ isActive }) =>
                  isActive ? 'nav-link active' : 'nav-link'
                }
              >
                {item.label}
              </NavLink>
            ))}
          </div>
        ))}
      </nav>
    </aside>
  )
}
