import { Link, useLocation } from 'react-router-dom';
import { useState } from 'react';
import PageHeader from '../../components/PageHeader';
import Alert from '../../components/Alert';
import Spinner from '../../components/Spinner';
import EmptyState from '../../components/EmptyState';
import { useAsync } from '../../hooks/useAsync';
import { getPendingSubmissions } from '../../api/resultsApi';
import { formatDateTime } from '../../utils/format';

export default function PendingSubmissionsPage() {
  const location = useLocation();
  const [flash, setFlash] = useState(location.state?.flash || null);
  const { data, loading, error, reload } = useAsync(getPendingSubmissions);
  const pending = [...(data || [])].sort((a, b) => new Date(a.submittedAt) - new Date(b.submittedAt));

  return (
    <div className="space-y-6">
      <PageHeader
        title="Pending Result Approvals"
        subtitle="Review examination results submitted by lecturers and approve or reject them."
        actions={<button type="button" className="btn-secondary" onClick={reload}>Refresh</button>}
      />

      {flash && <Alert variant={flash.variant} onClose={() => setFlash(null)}>{flash.text}</Alert>}
      {loading && <Spinner />}
      {error && <Alert variant="error" title="Could not load pending submissions">{error.message}</Alert>}
      {!loading && !error && pending.length === 0 && (
        <EmptyState title="Nothing to review" description="All submitted results have been processed." />
      )}

      {!loading && pending.length > 0 && (
        <div className="overflow-x-auto rounded-lg border border-slate-200 bg-white">
          <table className="min-w-full divide-y divide-slate-200">
            <thead className="bg-slate-50">
              <tr>
                <th className="th">Subject</th>
                <th className="th">Semester</th>
                <th className="th">Lecturer</th>
                <th className="th">Version</th>
                <th className="th">Records</th>
                <th className="th">Submitted</th>
                <th className="th" />
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {pending.map((s) => (
                <tr key={s.id}>
                  <td className="td font-medium">{s.subjectId}</td>
                  <td className="td">{s.semesterId}</td>
                  <td className="td">{s.lecturerId}</td>
                  <td className="td">v{s.version}</td>
                  <td className="td">{s.rows?.length ?? 0}</td>
                  <td className="td">{formatDateTime(s.submittedAt)}</td>
                  <td className="td text-right">
                    <Link to={`/admin/review/${s.id}`} className="btn-primary py-1">Review</Link>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
