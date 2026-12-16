const STYLES = {
  UPLOADED: 'bg-slate-100 text-slate-700',
  VALIDATION_FAILED: 'bg-rose-100 text-rose-700',
  VALIDATED: 'bg-sky-100 text-sky-700',
  SUBMITTED: 'bg-amber-100 text-amber-800',
  REJECTED: 'bg-rose-100 text-rose-700',
  APPROVED: 'bg-emerald-100 text-emerald-700',
  SCHEDULED: 'bg-violet-100 text-violet-700',
  PUBLISHED: 'bg-indigo-100 text-indigo-700',
  CANCELLED: 'bg-slate-100 text-slate-500',
  DONE: 'bg-indigo-100 text-indigo-700',
};

const LABELS = {
  SUBMITTED: 'Pending approval',
  VALIDATION_FAILED: 'Validation failed',
};

export default function StatusBadge({ status }) {
  if (!status) return null;
  return (
    <span className={`inline-flex rounded-full px-2.5 py-0.5 text-xs font-semibold ${STYLES[status] || STYLES.UPLOADED}`}>
      {LABELS[status] || status.charAt(0) + status.slice(1).toLowerCase()}
    </span>
  );
}
