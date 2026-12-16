import { useState } from 'react';
import { Link } from 'react-router-dom';
import PageHeader from '../../components/PageHeader';
import Alert from '../../components/Alert';
import Spinner from '../../components/Spinner';
import EmptyState from '../../components/EmptyState';
import StatusBadge from '../../components/StatusBadge';
import { useAsync } from '../../hooks/useAsync';
import { getMySubmissions, resubmit } from '../../api/resultsApi';
import { formatDateTime } from '../../utils/format';

const STATUSES = ['ALL', 'SUBMITTED', 'REJECTED', 'APPROVED', 'SCHEDULED', 'PUBLISHED'];

export default function SubmissionHistoryPage() {
  const { data, loading, error, reload } = useAsync(getMySubmissions);
  const [filter, setFilter] = useState('ALL');
  const [busyId, setBusyId] = useState(null);
  const [message, setMessage] = useState(null);

  const submissions = [...(data || [])].sort((a, b) => new Date(b.submittedAt) - new Date(a.submittedAt));
  const visible = filter === 'ALL' ? submissions : submissions.filter((s) => s.status === filter);

  // Only the newest version of a subject/semester can be resubmitted.
  const latestVersion = {};
  submissions.forEach((s) => {
    const key = `${s.subjectId}-${s.semesterId}`;
    latestVersion[key] = Math.max(latestVersion[key] || 0, s.version);
  });
  const canResubmit = (s) => s.status === 'REJECTED' && latestVersion[`${s.subjectId}-${s.semesterId}`] === s.version;

  async function handleResubmit(s) {
    setBusyId(s.id);
    setMessage(null);
    try {
      const created = await resubmit(s.id);
      setMessage({ variant: 'success', text: `Resubmitted as version v${created.version}.` });
      await reload();
    } catch (e) {
      setMessage({ variant: 'error', text: e.message });
    } finally {
      setBusyId(null);
    }
  }

  return (
    <div className="space-y-6">
      <PageHeader
        title="Submission History"
        subtitle="Track every examination result submission and its approval status."
        actions={<Link to="/lecturer/upload" className="btn-primary">New upload</Link>}
      />

      {message && <Alert variant={message.variant} onClose={() => setMessage(null)}>{message.text}</Alert>}
      {submissions.some(canResubmit) && (
        <Alert variant="info">
          To correct marks on a rejected submission, fix the Excel file and use{' '}
          <Link to="/lecturer/upload" className="font-semibold underline">New upload</Link> — it is saved as the next
          version. <strong>Resubmit</strong> sends the same records again unchanged.
        </Alert>
      )}

      <div className="flex flex-wrap gap-2">
        {STATUSES.map((s) => (
          <button key={s} type="button" onClick={() => setFilter(s)}
            className={`rounded-full px-3 py-1 text-xs font-semibold ${
              filter === s ? 'bg-indigo-600 text-white' : 'bg-white text-slate-600 ring-1 ring-slate-200 hover:bg-slate-50'
            }`}>
            {s === 'ALL' ? 'All' : s === 'SUBMITTED' ? 'Pending' : s.charAt(0) + s.slice(1).toLowerCase()}
          </button>
        ))}
      </div>

      {loading && <Spinner />}
      {error && <Alert variant="error" title="Could not load submissions">{error.message}</Alert>}
      {!loading && !error && visible.length === 0 && (
        <EmptyState title="No submissions yet" description="Uploaded and submitted results will appear here." />
      )}

      {!loading && visible.length > 0 && (
        <div className="overflow-x-auto rounded-lg border border-slate-200 bg-white">
          <table className="min-w-full divide-y divide-slate-200">
            <thead className="bg-slate-50">
              <tr>
                <th className="th">Subject</th>
                <th className="th">Semester</th>
                <th className="th">Version</th>
                <th className="th">Submitted</th>
                <th className="th">Records</th>
                <th className="th">Status</th>
                <th className="th">Feedback</th>
                <th className="th" />
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {visible.map((s) => (
                <tr key={s.id}>
                  <td className="td font-medium">{s.subjectId}</td>
                  <td className="td">{s.semesterId}</td>
                  <td className="td">v{s.version}</td>
                  <td className="td">{formatDateTime(s.submittedAt)}</td>
                  <td className="td">{s.rows?.length ?? 0}</td>
                  <td className="td"><StatusBadge status={s.status} /></td>
                  <td className="td max-w-xs truncate text-rose-700" title={s.rejectionReason || ''}>
                    {s.status === 'REJECTED' ? s.rejectionReason : ''}
                  </td>
                  <td className="td text-right">
                    <div className="flex justify-end gap-2">
                      <Link to={`/lecturer/submissions/${s.id}`} className="btn-secondary py-1">View</Link>
                      {canResubmit(s) && (
                        <button type="button" className="btn-primary py-1" disabled={busyId === s.id}
                          onClick={() => handleResubmit(s)}>
                          {busyId === s.id ? 'Resubmitting…' : 'Resubmit'}
                        </button>
                      )}
                    </div>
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
