import StatusBadge from './StatusBadge';
import { formatDateTime, shortId } from '../utils/format';

export default function SubmissionInfo({ submission }) {
  const items = [
    ['Submission', shortId(submission.id)],
    ['Subject ID', submission.subjectId],
    ['Semester ID', submission.semesterId],
    ['Lecturer ID', submission.lecturerId],
    ['Version', `v${submission.version}`],
    ['Submitted', formatDateTime(submission.submittedAt)],
    ['Records', submission.rows?.length ?? 0],
  ];
  return (
    <div className="card">
      <div className="mb-4 flex items-center justify-between">
        <h2 className="font-semibold text-slate-900">Submission details</h2>
        <StatusBadge status={submission.status} />
      </div>
      <dl className="grid grid-cols-2 gap-x-6 gap-y-3 sm:grid-cols-4">
        {items.map(([label, value]) => (
          <div key={label}>
            <dt className="text-xs uppercase tracking-wide text-slate-500">{label}</dt>
            <dd className="text-sm font-medium text-slate-800">{value}</dd>
          </div>
        ))}
      </dl>
      {submission.status === 'REJECTED' && submission.rejectionReason && (
        <div className="mt-4 rounded-md border border-rose-200 bg-rose-50 p-3 text-sm text-rose-800">
          <p className="font-semibold">Administrator feedback</p>
          <p className="mt-1">{submission.rejectionReason}</p>
        </div>
      )}
    </div>
  );
}
