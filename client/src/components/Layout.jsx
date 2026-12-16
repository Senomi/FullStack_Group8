import { NavLink, Outlet } from 'react-router-dom';
import { ROLES, useSession } from '../context/SessionContext';

const NAV = {
  [ROLES.LECTURER]: [
    { to: '/lecturer/upload', label: 'Upload Marks' },
    { to: '/lecturer/submissions', label: 'Submission History' },
  ],
  [ROLES.ADMIN]: [
    { to: '/admin/pending', label: 'Pending Approvals' },
    { to: '/admin/publication', label: 'Publication' },
  ],
  [ROLES.STUDENT]: [{ to: '/student/results', label: 'My Results' }],
};

export default function Layout() {
  const { session, signOut } = useSession();
  const links = NAV[session.role] || [];

  return (
    <div className="min-h-screen">
      <header className="border-b border-slate-200 bg-white">
        <div className="mx-auto flex max-w-7xl flex-wrap items-center justify-between gap-4 px-4 py-3">
          <div className="flex items-center gap-8">
            <span className="text-lg font-semibold text-indigo-700">SIS · Exam Results</span>
            <nav className="flex gap-1">
              {links.map((link) => (
                <NavLink
                  key={link.to}
                  to={link.to}
                  className={({ isActive }) =>
                    `rounded-md px-3 py-2 text-sm font-medium ${
                      isActive ? 'bg-indigo-50 text-indigo-700' : 'text-slate-600 hover:bg-slate-100'
                    }`
                  }
                >
                  {link.label}
                </NavLink>
              ))}
            </nav>
          </div>
          <div className="flex items-center gap-3 text-sm">
            <span className="text-slate-500">
              {session.role.charAt(0) + session.role.slice(1).toLowerCase()} · ID {session.userId}
            </span>
            <button type="button" className="btn-secondary py-1.5" onClick={signOut}>
              Switch user
            </button>
          </div>
        </div>
      </header>
      <main className="mx-auto max-w-7xl px-4 py-8">
        <Outlet />
      </main>
    </div>
  );
}
