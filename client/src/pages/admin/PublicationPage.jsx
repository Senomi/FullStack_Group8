import { useState } from 'react';
import { Link } from 'react-router-dom';
import PageHeader from '../../components/PageHeader';
import Alert from '../../components/Alert';
import Spinner from '../../components/Spinner';
import EmptyState from '../../components/EmptyState';
import Modal from '../../components/Modal';
import { useAsync } from '../../hooks/useAsync';
import {
  cancelSchedule,
  getApprovedSubmissions,
  getSchedules,
  publishNow,
  reschedulePublication,
  reviewSubmission,
  schedulePublication,
} from '../../api/resultsApi';
import { formatDateTime, minDateTimeLocal, toDateTimeLocal } from '../../utils/format';

async function loadPublicationData() {
  const [approved, schedules] = await Promise.all([getApprovedSubmissions(), getSchedules()]);
  // Schedules only carry the submission id, so fetch the submission for display details.
  const scheduled = await Promise.all(
    schedules.map(async (schedule) => ({
      schedule,
      submission: await reviewSubmission(schedule.submissionId).catch(() => null),
    })),
  );
  scheduled.sort((a, b) => new Date(a.schedule.publishAt) - new Date(b.schedule.publishAt));
  return { approved, scheduled };
}

export default function PublicationPage() {
  const { data, loading, error, reload } = useAsync(loadPublicationData);
  const [message, setMessage] = useState(null);
  const [busyId, setBusyId] = useState(null);

  // Schedule dialog: { submission, mode: 'schedule' | 'reschedule', publishAt }
  const [dialog, setDialog] = useState(null);
  const [dialogError, setDialogError] = useState('');

  // Publish-now confirmation: submission
  const [confirmPublish, setConfirmPublish] = useState(null);

  async function act(id, fn, successText) {
    setBusyId(id);
    setMessage(null);
    try {
      await fn();
      setMessage({ variant: 'success', text: successText });
      await reload();
      return true;
    } catch (e) {
      setMessage({ variant: 'error', text: e.message });
      return false;
    } finally {
      setBusyId(null);
    }
  }

  async function saveSchedule() {
    const { submission, mode, publishAt } = dialog;
    if (!publishAt || new Date(publishAt) <= new Date()) {
      setDialogError('Choose a publication date and time in the future.');
      return;
    }
    setDialogError('');
    const fn = mode === 'schedule' ? schedulePublication : reschedulePublication;
    const ok = await act(submission.id, () => fn(submission.id, publishAt),
      `Subject ${submission.subjectId} results scheduled for ${formatDateTime(publishAt)}.`);
    if (ok) setDialog(null);
  }

  async function doPublish() {
    const s = confirmPublish;
    setConfirmPublish(null);
    await act(s.id, () => publishNow(s.id), `Subject ${s.subjectId} results are now published to students.`);
  }

  return (
    <div className="space-y-8">
      <PageHeader
        title="Result Publication"
        subtitle="Publish approved results immediately or schedule them for a specific date and time."
        actions={<button type="button" className="btn-secondary" onClick={reload}>Refresh</button>}
      />

      {message && <Alert variant={message.variant} onClose={() => setMessage(null)}>{message.text}</Alert>}
      {loading && !data && <Spinner />}
      {error && <Alert variant="error" title="Could not load publication data">{error.message}</Alert>}

      {data && (
        <>
          <section className="space-y-3">
            <h2 className="text-lg font-semibold text-slate-900">Approved – ready to publish</h2>
            {data.approved.length === 0 ? (
              <EmptyState title="No approved results waiting" description="Approved submissions will appear here." />
            ) : (
              <SubmissionTable
                rows={data.approved.map((s) => ({ submission: s }))}
                renderActions={({ submission: s }) => (
                  <>
                    <button type="button" className="btn-secondary py-1" disabled={busyId === s.id}
                      onClick={() => { setDialogError(''); setDialog({ submission: s, mode: 'schedule', publishAt: '' }); }}>
                      Schedule
                    </button>
                    <button type="button" className="btn-primary py-1" disabled={busyId === s.id}
                      onClick={() => setConfirmPublish(s)}>
                      Publish now
                    </button>
                  </>
                )}
              />
            )}
          </section>

          <section className="space-y-3">
            <h2 className="text-lg font-semibold text-slate-900">Scheduled publications</h2>
            {data.scheduled.length === 0 ? (
              <EmptyState title="No scheduled publications" />
            ) : (
              <SubmissionTable
                showPublishAt
                rows={data.scheduled.filter((r) => r.submission)}
                renderActions={({ submission: s, schedule }) => (
                  <>
                    <button type="button" className="btn-secondary py-1" disabled={busyId === s.id}
                      onClick={() => {
                        setDialogError('');
                        setDialog({ submission: s, mode: 'reschedule', publishAt: toDateTimeLocal(schedule.publishAt) });
                      }}>
                      Reschedule
                    </button>
                    <button type="button" className="btn-secondary py-1" disabled={busyId === s.id}
                      onClick={() => act(s.id, () => cancelSchedule(s.id), `Schedule for subject ${s.subjectId} cancelled; results returned to Approved.`)}>
                      Cancel
                    </button>
                    <button type="button" className="btn-primary py-1" disabled={busyId === s.id}
                      onClick={() => setConfirmPublish(s)}>
                      Publish now
                    </button>
                  </>
                )}
              />
            )}
          </section>
        </>
      )}

      <Modal
        open={!!dialog}
        title={dialog?.mode === 'reschedule' ? 'Reschedule publication' : 'Schedule publication'}
        onClose={() => setDialog(null)}
        footer={
          <>
            <button type="button" className="btn-secondary" onClick={() => setDialog(null)}>Cancel</button>
            <button type="button" className="btn-primary" onClick={saveSchedule} disabled={busyId === dialog?.submission.id}>
              Save schedule
            </button>
          </>
        }
      >
        {dialog && (
          <div className="space-y-3">
            {dialogError && <Alert variant="error">{dialogError}</Alert>}
            <p className="text-sm text-slate-600">
              Subject {dialog.submission.subjectId} · Semester {dialog.submission.semesterId} ·
              {' '}{dialog.submission.rows?.length ?? 0} records
            </p>
            <label className="label" htmlFor="publishAt">Publish at</label>
            <input id="publishAt" type="datetime-local" className="input" min={minDateTimeLocal()}
              value={dialog.publishAt} onChange={(e) => setDialog({ ...dialog, publishAt: e.target.value })} />
            <p className="text-xs text-slate-500">Results become visible to students automatically at this time.</p>
          </div>
        )}
      </Modal>

      <Modal
        open={!!confirmPublish}
        title="Publish results now?"
        onClose={() => setConfirmPublish(null)}
        footer={
          <>
            <button type="button" className="btn-secondary" onClick={() => setConfirmPublish(null)}>Cancel</button>
            <button type="button" className="btn-primary" onClick={doPublish}>Publish</button>
          </>
        }
      >
        {confirmPublish && (
          <p className="text-sm text-slate-600">
            Results for subject {confirmPublish.subjectId} (semester {confirmPublish.semesterId}) will become visible
            to {confirmPublish.rows?.length ?? 0} students immediately.
          </p>
        )}
      </Modal>
    </div>
  );
}

function SubmissionTable({ rows, renderActions, showPublishAt = false }) {
  return (
    <div className="overflow-x-auto rounded-lg border border-slate-200 bg-white">
      <table className="min-w-full divide-y divide-slate-200">
        <thead className="bg-slate-50">
          <tr>
            <th className="th">Subject</th>
            <th className="th">Semester</th>
            <th className="th">Lecturer</th>
            <th className="th">Version</th>
            <th className="th">Records</th>
            {showPublishAt ? <th className="th">Publishes at</th> : <th className="th">Submitted</th>}
            <th className="th" />
          </tr>
        </thead>
        <tbody className="divide-y divide-slate-100">
          {rows.map((row) => {
            const s = row.submission;
            return (
              <tr key={s.id}>
                <td className="td font-medium">
                  <Link to={`/admin/review/${s.id}`} className="text-indigo-700 hover:underline">{s.subjectId}</Link>
                </td>
                <td className="td">{s.semesterId}</td>
                <td className="td">{s.lecturerId}</td>
                <td className="td">v{s.version}</td>
                <td className="td">{s.rows?.length ?? 0}</td>
                <td className="td">{formatDateTime(showPublishAt ? row.schedule.publishAt : s.submittedAt)}</td>
                <td className="td">
                  <div className="flex justify-end gap-2">{renderActions(row)}</div>
                </td>
              </tr>
            );
          })}
        </tbody>
      </table>
    </div>
  );
}
