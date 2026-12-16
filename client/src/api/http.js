// Thin fetch wrapper for the results module.
// Backend wraps successes as { success, message, data, timestamp }
// and failures as { success:false, status, error, message, path, timestamp }.

const BASE_URL = import.meta.env.VITE_API_BASE_URL || '';

let currentUserId = null;

/** Called by SessionContext so every request carries the acting user. */
export function setRequestUser(userId) {
  currentUserId = userId;
}

export class ApiError extends Error {
  constructor(message, status) {
    super(message);
    this.status = status;
  }
}

function buildUrl(path, params) {
  const url = new URL(BASE_URL + path, window.location.origin);
  if (params) {
    Object.entries(params).forEach(([key, value]) => {
      if (value !== undefined && value !== null && value !== '') url.searchParams.set(key, value);
    });
  }
  return url.toString();
}

async function parseError(response) {
  try {
    const body = await response.json();
    return new ApiError(body.message || body.error || response.statusText, response.status);
  } catch {
    return new ApiError(response.statusText || 'Request failed', response.status);
  }
}

export async function request(path, { method = 'GET', params, body, formData, raw = false } = {}) {
  const headers = {};
  // Temporary identity header until the shared auth module (Member 01) is integrated.
  if (currentUserId != null) headers['X-SIS-User-Id'] = String(currentUserId);

  let payload;
  if (formData) {
    payload = formData;
  } else if (body !== undefined) {
    headers['Content-Type'] = 'application/json';
    payload = JSON.stringify(body);
  }

  let response;
  try {
    response = await fetch(buildUrl(path, params), { method, headers, body: payload });
  } catch {
    throw new ApiError('Cannot reach the server. Is the backend running on port 8080?', 0);
  }

  if (!response.ok) throw await parseError(response);
  if (raw) return response;

  const json = await response.json();
  return json.data;
}
