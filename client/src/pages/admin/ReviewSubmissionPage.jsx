import { useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import PageHeader from '../../components/PageHeader';
import Alert from '../../components/Alert';
import Spinner from '../../components/Spinner';
import Modal from '../../components/Modal';
import SubmissionInfo from '../../components/SubmissionInfo';
import SubmissionSummaryCards from '../../components/SubmissionSummaryCards';
import ResultRowsTable from '../../components/ResultRowsTable';
import { useAsync } from '../../hooks/useAsync';
import {
  approveSubmission,
  getSubmissionSummary,
  rejectSubmission,
  reviewSubmission,
} from '../../api/resultsApi';

export default function ReviewSubmissionPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const { data, loading, error } = useAsync(
    () => Promise.all([reviewSubmission(id), getSubmissionSummary(id)]),
    [id],
  );

  const [dialog, setDialog] = useState(null); // 'approve' | 'reject'
  const [text, setText] = useState('');
  const [busy, setBusy] = useState(false);
  const [actionError, setActionError] = useState('');

  const submission = data?.[0];
  const isPending = submission?.status === 'SUBMITTED';

  function open(kind) {
    setText('');
    setActionError('');
    setDialog(kind);
  }

  async function confirm() {
    if (dialog === 'reject' && !text.trim()) {
      setActionError('A rejection reason is required so the lecturer can correct the results.');
      return;
    }
    setBusy(true);
    setActionError('');
    try {
      if (dialog === 'approve') {
        await approveSubmission(id, text.trim() || null);
        navigate('/admin/pending', {
          state: { flash: { variant: 'success', text: `Subject ${submission.subjectId} results approved. Publish or schedule them from the Publication page.` } },
        });
      } else {
        await rejectSubmission(id, text.trim());
        navigate('/admin/pending', {
          state: { flash: { variant: 'info', text: `Subject ${submission.subjectId} results rejected and returned to the lecturer.` } },
        });
      }
    } catch (e) {
      setActionError(e.message);
      setBusy(false);
    }
  }

  return (
    <div className="space-y-6">
      <PageHeader
        title="Review Submission"
        actions={
          <>
            <Link to="/admin/pending" className="btn-secondary">Back</Link>
            {isPending && (
              <>
                <button type="button" className="btn-danger" onClick={() => open('reject')}>Reject</button>
                <button type="button" className="btn-success" onClick={() => open('approve')}>Approve</button>
              </>
            )}
          </>
        }
      />

      {loading && <Spinner />}
      {error && <Alert variant="error" title="Could not load submission">{error.message}</Alert>}
      {submission && !isPending && (
        <Alert variant="info">This submission has already been processed and is no longer awaiting approval.</Alert>
      )}
      {data && (
        <>
          <SubmissionInfo submission={submission} />
          <SubmissionSummaryCards summary={data[1]} />
          <ResultRowsTable rows={submission.rows} />
        </>
      )}

      <Modal
        open={!!dialog}
        title={dialog === 'approve' ? 'Approve results' : 'Reject results'}
        onClose={() => !busy && setDialog(null)}
        footer={
          <>
            <button type="button" className="btn-secondary" onClick={() => setDialog(null)} disabled={busy}>Cancel</button>
            <button type="button" className={dialog === 'approve' ? 'btn-success' : 'btn-danger'} onClick={confirm} disabled={busy}>
              {busy ? 'Saving…' : dialog === 'approve' ? 'Approve' : 'Reject'}
            </button>
          </>
        }
      >
        <div className="space-y-3">
          {actionError && <Alert variant="error">{actionError}</Alert>}
          <label className="label" htmlFor="decision-text">
            {dialog === 'approve' ? 'Note (optional)' : 'Reason for rejection (required)'}
          </label>
          <textarea id="decision-text" rows={4} className="input" value={text} onChange={(e) => setText(e.target.value)}
            placeholder={dialog === 'approve' ? 'Any remarks for the record…' : 'Explain what the lecturer must correct…'} />
        </div>
      </Modal>
    </div>
  );
}
