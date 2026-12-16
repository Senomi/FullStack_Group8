import { Link, useParams } from 'react-router-dom';
import PageHeader from '../../components/PageHeader';
import Alert from '../../components/Alert';
import Spinner from '../../components/Spinner';
import SubmissionInfo from '../../components/SubmissionInfo';
import SubmissionSummaryCards from '../../components/SubmissionSummaryCards';
import ResultRowsTable from '../../components/ResultRowsTable';
import { useAsync } from '../../hooks/useAsync';
import { getSubmission, getSubmissionSummary } from '../../api/resultsApi';

export default function SubmissionDetailPage() {
  const { id } = useParams();
  const { data, loading, error } = useAsync(
    () => Promise.all([getSubmission(id), getSubmissionSummary(id)]),
    [id],
  );

  return (
    <div className="space-y-6">
      <PageHeader
        title="Submission"
        actions={<Link to="/lecturer/submissions" className="btn-secondary">Back to history</Link>}
      />
      {loading && <Spinner />}
      {error && <Alert variant="error" title="Could not load submission">{error.message}</Alert>}
      {data && (
        <>
          <SubmissionInfo submission={data[0]} />
          <SubmissionSummaryCards summary={data[1]} />
          <ResultRowsTable rows={data[0].rows} />
        </>
      )}
    </div>
  );
}
