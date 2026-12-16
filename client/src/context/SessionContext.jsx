import { createContext, useContext, useEffect, useMemo, useState } from 'react';
import { setRequestUser } from '../api/http';

/*
 * Placeholder session until the shared authentication module is merged.
 * The backend identifies the caller with the X-SIS-User-Id header; here the
 * user picks a role and an ID. Replace this provider with the real auth
 * context (JWT / Spring Security) when it becomes available.
 */

export const ROLES = {
  LECTURER: 'LECTURER',
  ADMIN: 'ADMIN',
  STUDENT: 'STUDENT',
};

// Backend defaults: lecturer 1, admin 2 (an admin cannot approve their own submission).
const DEFAULT_IDS = { LECTURER: 1, ADMIN: 2, STUDENT: 1 };
const STORAGE_KEY = 'sis.results.session';

const SessionContext = createContext(null);

function loadSession() {
  try {
    const saved = JSON.parse(localStorage.getItem(STORAGE_KEY));
    if (saved && ROLES[saved.role] && saved.userId) return saved;
  } catch {
    /* ignore */
  }
  return null;
}

export function SessionProvider({ children }) {
  const [session, setSession] = useState(loadSession);

  // Set synchronously so the very first requests already carry the header.
  setRequestUser(session?.userId ?? null);

  useEffect(() => {
    if (session) localStorage.setItem(STORAGE_KEY, JSON.stringify(session));
    else localStorage.removeItem(STORAGE_KEY);
  }, [session]);

  const value = useMemo(
    () => ({
      session,
      signIn: (role, userId) => setSession({ role, userId: Number(userId) || DEFAULT_IDS[role] }),
      signOut: () => setSession(null),
      defaultIdFor: (role) => DEFAULT_IDS[role],
    }),
    [session],
  );

  return <SessionContext.Provider value={value}>{children}</SessionContext.Provider>;
}

export function useSession() {
  const ctx = useContext(SessionContext);
  if (!ctx) throw new Error('useSession must be used inside SessionProvider');
  return ctx;
}
