import { formatGradePoint, formatMark } from '../utils/format';

/**
 * Renders ResultUploadRow records (upload preview, validation, submission review).
 * `errorsByRow` maps rowNumber -> ValidationIssue[] to highlight invalid rows.
 */
export default function ResultRowsTable({ rows = [], errorsByRow = {}, showCalculated = true }) {
  if (!rows.length) {
    return <p className="py-6 text-center text-sm text-slate-500">No records found in this sheet.</p>;
  }

  return (
    <div className="overflow-x-auto rounded-lg border border-slate-200">
      <table className="min-w-full divide-y divide-slate-200 bg-white">
        <thead className="bg-slate-50">
          <tr>
            <th className="th">Row</th>
            <th className="th">Registration No</th>
            <th className="th">Student</th>
            <th className="th">Attendance</th>
            <th className="th text-right">CA (30)</th>
            <th className="th text-right">Final (70)</th>
            {showCalculated && (
              <>
                <th className="th text-right">Total</th>
                <th className="th">Grade</th>
                <th className="th text-right">GP</th>
              </>
            )}
            {Object.keys(errorsByRow).length > 0 && <th className="th">Issues</th>}
          </tr>
        </thead>
        <tbody className="divide-y divide-slate-100">
          {rows.map((row) => {
            const issues = errorsByRow[row.rowNumber] || [];
            return (
              <tr key={row.rowNumber ?? row.registrationNo} className={issues.length ? 'bg-rose-50' : ''}>
                <td className="td text-slate-400">{row.rowNumber}</td>
                <td className="td font-medium">{row.registrationNo || <em className="text-rose-600">missing</em>}</td>
                <td className="td">{row.studentName || '—'}</td>
                <td className="td">{row.attendanceStatus || '—'}</td>
                <td className="td text-right">{formatMark(row.continuousAssessment)}</td>
                <td className="td text-right">{formatMark(row.finalExam)}</td>
                {showCalculated && (
                  <>
                    <td className="td text-right font-medium">{formatMark(row.totalMarks)}</td>
                    <td className="td font-semibold">{row.grade || '—'}</td>
                    <td className="td text-right">{formatGradePoint(row.gradePoint)}</td>
                  </>
                )}
                {Object.keys(errorsByRow).length > 0 && (
                  <td className="td whitespace-normal text-xs text-rose-700">
                    {issues.map((i) => i.message).join('; ')}
                  </td>
                )}
              </tr>
            );
          })}
        </tbody>
      </table>
    </div>
  );
}
