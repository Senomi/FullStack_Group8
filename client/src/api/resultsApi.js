import { request } from './http';

// ---------- Lecturer: upload & validation ----------
export async function downloadTemplate(subjectId, semesterId) {
  const response = await request('/api/v1/results/template', {
    params: { subjectId, semesterId },
    raw: true,
  });
  return response.blob();
}

export function uploadMarks(subjectId, semesterId, file) {
  const formData = new FormData();
  formData.append('file', file);
  return request('/api/v1/results/upload', {
    method: 'POST',
    params: { subjectId, semesterId },
    formData,
  });
}

export const getUpload = (uploadId) => request(`/api/v1/results/uploads/${uploadId}`);

export const validateUpload = (uploadId) =>
  request('/api/v1/results/validate', { method: 'POST', params: { uploadId } });

export const discardUpload = (uploadId) =>
  request(`/api/v1/results/uploads/${uploadId}`, { method: 'DELETE' });

// ---------- Lecturer: submissions ----------
export const submitUpload = (uploadId) =>
  request('/api/v1/results/submit', { method: 'POST', params: { uploadId } });

export const getMySubmissions = () => request('/api/v1/results/submissions');

export const getSubmission = (id) => request(`/api/v1/results/submissions/${id}`);

export const getSubmissionSummary = (id) => request(`/api/v1/results/submissions/${id}/summary`);

export const resubmit = (id) =>
  request(`/api/v1/results/submissions/${id}/resubmit`, { method: 'POST' });

// ---------- Admin: approval ----------
export const getPendingSubmissions = () => request('/api/v1/admin/results/pending');

export const getApprovedSubmissions = () => request('/api/v1/admin/results/approved');

export const reviewSubmission = (id) => request(`/api/v1/admin/results/${id}`);

export const approveSubmission = (id, note) =>
  request(`/api/v1/admin/results/${id}/approve`, { method: 'POST', body: { note } });

export const rejectSubmission = (id, reason) =>
  request(`/api/v1/admin/results/${id}/reject`, { method: 'POST', body: { reason } });

// ---------- Admin: publication ----------
export const getSchedules = () => request('/api/v1/admin/results/schedules');

/** publishAt must be ISO local date-time, e.g. "2026-12-20T09:00" */
export const schedulePublication = (id, publishAt) =>
  request(`/api/v1/admin/results/${id}/schedule`, { method: 'POST', body: { publishAt } });

export const reschedulePublication = (id, publishAt) =>
  request(`/api/v1/admin/results/${id}/schedule`, { method: 'PUT', body: { publishAt } });

export const cancelSchedule = (id) =>
  request(`/api/v1/admin/results/${id}/schedule`, { method: 'DELETE' });

export const publishNow = (id) =>
  request(`/api/v1/admin/results/${id}/publish`, { method: 'POST' });

// ---------- Student ----------
export const getMyResults = (semesterId) =>
  request('/api/v1/student/results', { params: { semesterId } });
