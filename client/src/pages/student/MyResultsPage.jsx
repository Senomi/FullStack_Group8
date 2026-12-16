import { useMemo, useState } from 'react';
import PageHeader from '../../components/PageHeader';
import Alert from '../../components/Alert';
import Spinner from '../../components/Spinner';
import EmptyState from '../../components/EmptyState';
import { useAsync } from '../../hooks/useAsync';
import { getMyResults } from '../../api/resultsApi';
import { formatDateTime, formatGradePoint, formatMark } from '../../utils/format';

const GRADE_STYLE = (grade) => {
  if (!grade) return 'text-slate-500';
  if (grade === 'E') return 'text-rose-700';
  if (grade === 'AB' || grade === 'MC') return 'text-amber-700';
  if (grade.startsWith('A')) return 'text-emerald-700';
  return 'text-slate-900';
};

export default function MyResultsPage() {
  // The backend only returns this student's published results (scoped by the caller's ID).
  const { data, loading, error } = useAsync(() => getMyResults());
  const [semester, setSemester] = useState('ALL');
  const [subject, setSubject] = useState('ALL');

  // Defensive: only show results whose publication time has passed.
  const results = useMemo(
    () => (data || []).filter((r) => r.publishedAt && new Date(r.publishedAt) <= new Date()),
    [data],
  );

  const semesters = useMemo(() => [...new Set(results.map((r) => r.semesterId))].sort((a, b) => a - b), [results]);
  const subjects = useMemo(
    () => [...new Set(results.filter((r) => semester === 'ALL' || String(r.semesterId) === semester).map((r) => r.subjectId))]
      .sort((a, b) => a - b),
    [results, semester],
  );

  const filtered = results.filter(
    (r) => (semester === 'ALL' || String(r.semesterId) === semester) && (subject === 'ALL' || String(r.subjectId) === subject),
  );

  const bySemester = useMemo(() => {
    const groups = {};
    filtered.forEach((r) => (groups[r.semesterId] ||= []).push(r));
    Object.values(groups).forEach((list) => list.sort((a, b) => a.subjectId - b.subjectId));
    return Object.entries(groups).sort(([a], [b]) => Number(a) - Number(b));
  }, [filtered]);

  return (
    <div className="space-y-6">
      <PageHeader title="My Examination Results" subtitle="Officially published results for your registered courses." />

      {loading && <Spinner />}
      {error && <Alert variant="error" title="Could not load your results">{error.message}</Alert>}

      {!loading && !error && results.length === 0 && (
        <EmptyState title="No published results yet"
          description="Your results will appear here once they have been approved and published by the examinations office." />
      )}

      {results.length > 0 && (
        <>
          <div className="card flex flex-wrap items-end gap-4">
            <div className="w-48">
              <label className="label" htmlFor="semester">Semester</label>
              <select id="semester" className="input" value={semester}
                onChange={(e) => { setSemester(e.target.value); setSubject('ALL'); }}>
                <option value="ALL">All semesters</option>
                {semesters.map((s) => <option key={s} value={s}>Semester {s}</option>)}
              </select>
            </div>
            <div className="w-48">
              <label className="label" htmlFor="subject">Course / Module</label>
              <select id="subject" className="input" value={subject} onChange={(e) => setSubject(e.target.value)}>
                <option value="ALL">All courses</option>
                {subjects.map((s) => <option key={s} value={s}>Subject {s}</option>)}
              </select>
            </div>
            <p className="ml-auto text-sm text-slate-500">{filtered.length} result(s)</p>
          </div>

          {bySemester.map(([semesterId, list]) => (
            <section key={semesterId} className="space-y-3">
              <h2 className="text-lg font-semibold text-slate-900">Semester {semesterId}</h2>
              <div className="overflow-x-auto rounded-lg border border-slate-200 bg-white">
                <table className="min-w-full divide-y divide-slate-200">
                  <thead className="bg-slate-50">
                    <tr>
                      <th className="th">Course / Module</th>
                      <th className="th">Attendance</th>
                      <th className="th text-right">CA</th>
                      <th className="th text-right">Final</th>
                      <th className="th text-right">Total</th>
                      <th className="th">Grade</th>
                      <th className="th text-right">Grade point</th>
                      <th className="th">Published</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-100">
                    {list.map((r) => (
                      <tr key={r.id}>
                        <td className="td font-medium">Subject {r.subjectId}</td>
                        <td className="td">{r.attendanceStatus}</td>
                        <td className="td text-right">{formatMark(r.continuousAssessment)}</td>
                        <td className="td text-right">{formatMark(r.finalExam)}</td>
                        <td className="td text-right font-medium">{formatMark(r.totalMarks)}</td>
                        <td className={`td text-base font-bold ${GRADE_STYLE(r.grade)}`}>{r.grade || '—'}</td>
                        <td className="td text-right">{formatGradePoint(r.gradePoint)}</td>
                        <td className="td text-slate-500">{formatDateTime(r.publishedAt)}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </section>
          ))}

          <p className="text-xs text-slate-500">AB – Absent · MC – Medical · E – Fail</p>
        </>
      )}
    </div>
  );
}
