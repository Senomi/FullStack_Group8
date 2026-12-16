export function formatDateTime(value) {
  if (!value) return '—';
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) return String(value);
  return date.toLocaleString(undefined, {
    year: 'numeric',
    month: 'short',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
  });
}

export function formatMark(value) {
  if (value === null || value === undefined || value === '') return '—';
  return Number(value).toString();
}

export function formatGradePoint(value) {
  if (value === null || value === undefined) return '—';
  return Number(value).toFixed(2);
}

/** Value for <input type="datetime-local"> min attribute: now + 1 minute, local time. */
export function minDateTimeLocal() {
  const d = new Date(Date.now() + 60_000);
  const pad = (n) => String(n).padStart(2, '0');
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}T${pad(d.getHours())}:${pad(d.getMinutes())}`;
}

/** Trims a backend LocalDateTime string so it fits a datetime-local input. */
export function toDateTimeLocal(value) {
  return value ? String(value).slice(0, 16) : '';
}

export function saveBlob(blob, fileName) {
  const url = URL.createObjectURL(blob);
  const link = document.createElement('a');
  link.href = url;
  link.download = fileName;
  document.body.appendChild(link);
  link.click();
  link.remove();
  URL.revokeObjectURL(url);
}

export const shortId = (id) => (id ? String(id).slice(0, 8) : '—');
