import { useState } from 'react';
import { ROLES, useSession } from '../context/SessionContext';

const ROLE_INFO = {
  [ROLES.LECTURER]: 'Upload marks, validate them and submit results for approval.',
  [ROLES.ADMIN]: 'Approve or reject submissions and publish results.',
  [ROLES.STUDENT]: 'View your published examination results.',
};

/**
 * Development sign-in for the results module.
 * Replace with the shared login page once authentication is integrated.
 */
export default function SignInPage() {
  const { signIn, defaultIdFor } = useSession();
  const [role, setRole] = useState(ROLES.LECTURER);
  const [userId, setUserId] = useState(String(defaultIdFor(ROLES.LECTURER)));

  function chooseRole(next) {
    setRole(next);
    setUserId(String(defaultIdFor(next)));
  }

  return (
    <div className="flex min-h-screen items-center justify-center p-4">
      <form className="card w-full max-w-md space-y-5"
        onSubmit={(e) => { e.preventDefault(); signIn(role, userId); }}>
        <div>
          <h1 className="text-xl font-semibold text-slate-900">Examination Results</h1>
          <p className="mt-1 text-sm text-slate-500">Choose a role to continue.</p>
        </div>

        <div className="space-y-2">
          {Object.values(ROLES).map((r) => (
            <label key={r}
              className={`flex cursor-pointer items-start gap-3 rounded-md border p-3 ${
                role === r ? 'border-indigo-500 bg-indigo-50' : 'border-slate-200 hover:bg-slate-50'
              }`}>
              <input type="radio" name="role" className="mt-1" checked={role === r} onChange={() => chooseRole(r)} />
              <span>
                <span className="block text-sm font-semibold text-slate-800">{r.charAt(0) + r.slice(1).toLowerCase()}</span>
                <span className="block text-xs text-slate-500">{ROLE_INFO[r]}</span>
              </span>
            </label>
          ))}
        </div>

        <div>
          <label className="label" htmlFor="userId">User ID</label>
          <input id="userId" type="number" min="1" className="input" value={userId}
            onChange={(e) => setUserId(e.target.value)} required />
        </div>

        <button type="submit" className="btn-primary w-full">Continue</button>
        <p className="text-center text-xs text-slate-400">
          Temporary sign-in until the shared authentication module is integrated.
        </p>
      </form>
    </div>
  );
}
