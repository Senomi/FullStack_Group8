import { useEffect, useMemo, useRef, useState } from 'react';
import { Link } from 'react-router-dom';
import PageHeader from '../../components/PageHeader';
import Alert from '../../components/Alert';
import StatusBadge from '../../components/StatusBadge';
import ResultRowsTable from '../../components/ResultRowsTable';
import Spinner from '../../components/Spinner';
import {
  discardUpload,
  downloadTemplate,
  getUpload,
  submitUpload,
  uploadMarks,
  validateUpload,
} from '../../api/resultsApi';
import { formatDateTime, saveBlob } from '../../utils/format';

const ACTIVE_UPLOAD_KEY = 'sis.results.activeUpload';

export default function UploadResultsPage() {
  const [subjectId, setSubjectId] = useState('');
  const [semesterId, setSemesterId] = useState('');
  const [file, setFile] = useState(null);
  const fileInput = useRef(null);

  const [upload, setUpload] = useState(null);
  const [validation, setValidation] = useState(null);
  const [busy, setBusy] = useState('');
  const [restoring, setRestoring] = useState(true);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState(null);

  // Restore an in-progress upload after a page refresh.
  useEffect(() => {
    const savedId = sessionStorage.getItem(ACTIVE_UPLOAD_KEY);
    if (!savedId) {
      setRestoring(false);
      return;
    }
    getUpload(savedId)
      .then((u) => {
        if (['UPLOADED', 'VALIDATED', 'VALIDATION_FAILED'].includes(u.status)) {
          setUpload(u);
          setSubjectId(String(u.subjectId));
          setSemesterId(String(u.semesterId));
        } else {
          sessionStorage.removeItem(ACTIVE_UPLOAD_KEY);
        }
      })
      .catch(() => sessionStorage.removeItem(ACTIVE_UPLOAD_KEY))
      .finally(() => setRestoring(false));
  }, []);

  const errorsByRow = useMemo(() => {
    const map = {};
    (validation?.errors || []).forEach((issue) => {
      (map[issue.rowNumber] ||= []).push(issue);
    });
    return map;
  }, [validation]);

  const idsValid = Number(subjectId) > 0 && Number(semesterId) > 0;

  async function run(label, fn) {
    setBusy(label);
    setError('');
    try {
      await fn();
    } catch (e) {
      setError(e.message);
    } finally {
      setBusy('');
    }
  }

  function resetUpload() {
    sessionStorage.removeItem(ACTIVE_UPLOAD_KEY);
    setUpload(null);
    setValidation(null);
    setFile(null);
    if (fileInput.current) fileInput.current.value = '';
  }

  const handleTemplate = () =>
    run('template', async () => {
      const blob = await downloadTemplate(subjectId, semesterId);
      saveBlob(blob, `marks_template_subject${subjectId}_sem${semesterId}.xlsx`);
    });

  const handleUpload = (e) => {
    e.preventDefault();
    if (!file) return setError('Choose an .xlsx file to upload.');
    if (!file.name.toLowerCase().endsWith('.xlsx')) return setError('Only .xlsx files are supported.');
    if (file.size > 10 * 1024 * 1024) return setError('Excel file exceeds 10 MB.');
    return run('upload', async () => {
      setSuccess(null);
      setValidation(null);
      const created = await uploadMarks(subjectId, semesterId, file);
      sessionStorage.setItem(ACTIVE_UPLOAD_KEY, created.id);
      setUpload(created);
    });
  };

  const handleValidate = () =>
    run('validate', async () => {
      const result = await validateUpload(upload.id);
      setValidation(result);
      setUpload((u) => ({ ...u, rows: result.rows, status: result.valid ? 'VALIDATED' : 'VALIDATION_FAILED' }));
    });

  const handleDiscard = () =>
    run('discard', async () => {
      await discardUpload(upload.id);
      resetUpload();
    });

  const handleSubmit = () =>
    run('submit', async () => {
      const submission = await submitUpload(upload.id);
      resetUpload();
      setSuccess(submission);
    });

  if (restoring) return <Spinner />;

  const validated = upload?.status === 'VALIDATED';

  return (
    <div className="space-y-6">
      <PageHeader
        title="Upload Examination Marks"
        subtitle="Upload the marks Excel sheet, review the extracted records and submit them for administrative approval."
      />

      {error && <Alert variant="error" title="Something went wrong" onClose={() => setError('')}>{error}</Alert>}
      {success && (
        <Alert variant="success" title="Results submitted for approval" onClose={() => setSuccess(null)}>
          Version v{success.version} for subject {success.subjectId} is now pending administrative review.{' '}
          <Link to={`/lecturer/submissions/${success.id}`} className="font-semibold underline">
            View submission
          </Link>
        </Alert>
      )}

      {!upload && (
        <form onSubmit={handleUpload} className="card space-y-5">
          <div className="grid gap-4 sm:grid-cols-2">
            <div>
              <label className="label" htmlFor="subjectId">Subject / Course ID</label>
              <input id="subjectId" type="number" min="1" className="input" value={subjectId}
                onChange={(e) => setSubjectId(e.target.value)} required />
            </div>
            <div>
              <label className="label" htmlFor="semesterId">Semester ID</label>
              <input id="semesterId" type="number" min="1" className="input" value={semesterId}
                onChange={(e) => setSemesterId(e.target.value)} required />
            </div>
          </div>

          <div>
            <label className="label" htmlFor="file">Marks file (.xlsx, max 10 MB)</label>
            <input id="file" ref={fileInput} type="file"
              accept=".xlsx,application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
              onChange={(e) => setFile(e.target.files?.[0] || null)}
              className="block w-full text-sm text-slate-600 file:mr-4 file:rounded-md file:border-0 file:bg-indigo-50 file:px-4 file:py-2 file:text-sm file:font-medium file:text-indigo-700 hover:file:bg-indigo-100" />
            <p className="mt-2 text-xs text-slate-500">
              Columns: Registration No · Student Name · Attendance Status (PRESENT / ABSENT / MEDICAL) ·
              Continuous Assessment (max 30) · Final Exam (max 70) · Student ID
            </p>
          </div>

          <div className="flex flex-wrap gap-2">
            <button type="submit" className="btn-primary" disabled={!idsValid || !file || !!busy}>
              {busy === 'upload' ? 'Uploading…' : 'Upload & extract'}
            </button>
            <button type="button" className="btn-secondary" onClick={handleTemplate} disabled={!idsValid || !!busy}>
              {busy === 'template' ? 'Preparing…' : 'Download template'}
            </button>
          </div>
        </form>
      )}

      {!upload && <SampleFiles onPick={(s) => { setSubjectId(String(s.subjectId)); setSemesterId(String(s.semesterId)); }} />}

      {upload && (
        <>
          <div className="card flex flex-wrap items-center justify-between gap-4">
            <div className="space-y-1 text-sm">
              <p className="font-semibold text-slate-900">{upload.fileName}</p>
              <p className="text-slate-500">
                Subject {upload.subjectId} · Semester {upload.semesterId} · {upload.rows?.length ?? 0} records ·
                uploaded {formatDateTime(upload.uploadedAt)}
              </p>
            </div>
            <div className="flex items-center gap-3">
              <StatusBadge status={upload.status} />
              <button type="button" className="btn-secondary" onClick={handleDiscard} disabled={!!busy}>
                {busy === 'discard' ? 'Discarding…' : 'Discard'}
              </button>
              {!validated && (
                <button type="button" className="btn-primary" onClick={handleValidate} disabled={!!busy}>
                  {busy === 'validate' ? 'Validating…' : 'Validate & calculate grades'}
                </button>
              )}
              {validated && (
                <button type="button" className="btn-success" onClick={handleSubmit} disabled={!!busy}>
                  {busy === 'submit' ? 'Submitting…' : 'Submit for approval'}
                </button>
              )}
            </div>
          </div>

          {validation && !validation.valid && (
            <Alert variant="error" title={`${validation.errors.length} validation issue(s) found`}>
              <ul className="list-inside list-disc space-y-0.5">
                {validation.errors.slice(0, 15).map((issue, i) => (
                  <li key={i}>
                    Row {issue.rowNumber} · {issue.column}: {issue.message}
                  </li>
                ))}
              </ul>
              {validation.errors.length > 15 && <p className="mt-1">…and {validation.errors.length - 15} more.</p>}
              <p className="mt-2">Correct the Excel file, discard this upload and upload it again.</p>
            </Alert>
          )}
          {validation?.warnings?.length > 0 && (
            <Alert variant="warning" title="Warnings">
              <ul className="list-inside list-disc">
                {validation.warnings.map((w) => <li key={w}>{w}</li>)}
              </ul>
            </Alert>
          )}
          {validated && (
            <Alert variant="success">
              All records are valid and grades have been calculated. Review the preview below, then submit for approval.
            </Alert>
          )}

          <ResultRowsTable rows={upload.rows} errorsByRow={errorsByRow} showCalculated={validated} />
        </>
      )}
    </div>
  );
}

const SAMPLES = [
  { file: 'marks_subject10_sem1_valid.xlsx', subjectId: 10, semesterId: 1, note: 'All grade bands, ABSENT and MEDICAL' },
  { file: 'marks_subject10_sem1_with_errors.xlsx', subjectId: 10, semesterId: 1, note: 'One validation error per row' },
  { file: 'marks_subject10_sem1_corrected.xlsx', subjectId: 10, semesterId: 1, note: 'Re-upload after a rejection' },
  { file: 'marks_subject11_sem1_valid.xlsx', subjectId: 11, semesterId: 1, note: 'Second course, same semester' },
  { file: 'marks_subject20_sem2_valid.xlsx', subjectId: 20, semesterId: 2, note: 'Course in semester 2' },
];

function SampleFiles({ onPick }) {
  return (
    <div className="card">
      <p className="text-sm font-semibold text-slate-800">Example Excel files</p>
      <p className="mt-1 text-xs text-slate-500">
        Download a sample, then click its row to fill in the matching Subject and Semester IDs.
      </p>
      <ul className="mt-3 divide-y divide-slate-100">
        {SAMPLES.map((s) => (
          <li key={s.file} className="flex flex-wrap items-center justify-between gap-3 py-2">
            <button type="button" onClick={() => onPick(s)} className="text-left">
              <span className="block text-sm font-medium text-slate-800 hover:text-indigo-700">{s.file}</span>
              <span className="block text-xs text-slate-500">
                Subject {s.subjectId} · Semester {s.semesterId} · {s.note}
              </span>
            </button>
            <a href={`/samples/${s.file}`} download className="btn-secondary py-1">Download</a>
          </li>
        ))}
      </ul>
    </div>
  );
}
