export default function SubmissionSummaryCards({ summary }) {
  if (!summary) return null;
  const spread = Object.entries(summary.gradeSpread || {});
  return (
    <div className="space-y-4">
      <div className="grid gap-4 sm:grid-cols-3">
        <Stat label="Students" value={summary.students} />
        <Stat label="Pass rate" value={`${Number(summary.passRate).toFixed(2)}%`} />
        <Stat label="Mean mark" value={Number(summary.meanMark).toFixed(2)} />
      </div>
      {spread.length > 0 && (
        <div className="card">
          <p className="mb-3 text-sm font-medium text-slate-700">Grade spread</p>
          <div className="flex flex-wrap gap-2">
            {spread.map(([grade, count]) => (
              <span key={grade} className="rounded-md border border-slate-200 bg-slate-50 px-3 py-1 text-sm">
                <span className="font-semibold">{grade}</span>
                <span className="ml-2 text-slate-500">{count}</span>
              </span>
            ))}
          </div>
        </div>
      )}
    </div>
  );
}

function Stat({ label, value }) {
  return (
    <div className="card">
      <p className="text-xs font-medium uppercase tracking-wide text-slate-500">{label}</p>
      <p className="mt-1 text-2xl font-semibold text-slate-900">{value}</p>
    </div>
  );
}
