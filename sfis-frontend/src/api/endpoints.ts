import type { AxiosRequestConfig } from 'axios'
import { http } from './http'
import type {
  ApiResponse,
  AuthResult,
  AuthUser,
  HealthStatus,
  LoginRequest,
  PageQuery,
  PageResponse,
} from '../types'

export type Id = number | string
export type Resource = Record<string, unknown>
export type ListQuery = PageQuery & Record<string, unknown>

async function get<T>(url: string, config?: AxiosRequestConfig): Promise<T> {
  const response = await http.get<ApiResponse<T>>(url, config)
  return response.data.data
}

async function post<T>(
  url: string,
  body?: unknown,
  config?: AxiosRequestConfig,
): Promise<T> {
  const response = await http.post<ApiResponse<T>>(url, body, config)
  return response.data.data
}

async function put<T>(
  url: string,
  body?: unknown,
  config?: AxiosRequestConfig,
): Promise<T> {
  const response = await http.put<ApiResponse<T>>(url, body, config)
  return response.data.data
}

async function patch<T>(
  url: string,
  body?: unknown,
  config?: AxiosRequestConfig,
): Promise<T> {
  const response = await http.patch<ApiResponse<T>>(url, body, config)
  return response.data.data
}

async function del<T>(url: string, config?: AxiosRequestConfig): Promise<T> {
  const response = await http.delete<ApiResponse<T>>(url, config)
  return response.data.data
}

async function download(url: string, config?: AxiosRequestConfig): Promise<Blob> {
  const response = await http.get<Blob>(url, { ...config, responseType: 'blob' })
  return response.data
}

export const healthApi = {
  check: () => get<HealthStatus>('/health'),
}

export const authApi = {
  login: (body: LoginRequest) => post<AuthResult>('/auth/login', body),
  me: () => get<AuthUser>('/auth/me'),
  logout: () => post<void>('/auth/logout'),
  changePassword: (body: Resource) => post<void>('/auth/change-password', body),
  register: (body: Resource) => post<void>('/auth/register', body),
  refreshToken: (body: Resource) => post<AuthResult>('/auth/refresh-token', body),
  forgotPassword: (body: Resource) => post<void>('/auth/forgot-password', body),
  resetPassword: (body: Resource) => post<void>('/auth/reset-password', body),
}

export const usersApi = {
  list: (params?: ListQuery) => get<PageResponse<AuthUser>>('/users', { params }),
  get: (id: Id) => get<AuthUser>(`/users/${id}`),
  updateStatus: (id: Id, status: string) =>
    patch<AuthUser>(`/users/${id}/status`, { status }),
  updateRole: (id: Id, role: string) => put<AuthUser>(`/users/${id}/role`, { role }),
  roles: () => get<string[]>('/roles'),
}

export const studentsApi = {
  list: (params?: ListQuery) =>
    get<PageResponse<Resource>>('/students', { params }),
  create: (body: Resource) => post<Resource>('/students', body),
  get: (id: Id) => get<Resource>(`/students/${id}`),
  update: (id: Id, body: Resource) => put<Resource>(`/students/${id}`, body),
  remove: (id: Id) => del<void>(`/students/${id}`),
  me: () => get<Resource>('/students/me'),
  updateMe: (body: Resource) => put<Resource>('/students/me', body),
  search: (regNo: string) =>
    get<Resource>('/students/search', { params: { regNo } }),
}

export const lecturersApi = {
  list: (params?: ListQuery) =>
    get<PageResponse<Resource>>('/lecturers', { params }),
  create: (body: Resource) => post<Resource>('/lecturers', body),
  get: (id: Id) => get<Resource>(`/lecturers/${id}`),
  update: (id: Id, body: Resource) => put<Resource>(`/lecturers/${id}`, body),
  remove: (id: Id) => del<void>(`/lecturers/${id}`),
  me: () => get<Resource>('/lecturers/me'),
  updateMe: (body: Resource) => put<Resource>('/lecturers/me', body),
}

export const disciplinaryApi = {
  submit: (body: Resource) => post<Resource>('/disciplinary', body),
  list: (params?: ListQuery) =>
    get<PageResponse<Resource>>('/disciplinary', { params }),
  byStudent: (studentId: Id, params?: ListQuery) =>
    get<PageResponse<Resource>>(`/disciplinary/student/${studentId}`, { params }),
  get: (id: Id) => get<Resource>(`/disciplinary/${id}`),
  update: (id: Id, body: Resource) => put<Resource>(`/disciplinary/${id}`, body),
  updateStatus: (id: Id, status: string) =>
    patch<Resource>(`/disciplinary/${id}/status`, { status }),
  remove: (id: Id) => del<void>(`/disciplinary/${id}`),
}

export const complaintsApi = {
  create: (body: Resource) => post<Resource>('/complaints', body),
  my: (params?: ListQuery) => get<PageResponse<Resource>>('/complaints/my', { params }),
  all: (params?: ListQuery) =>
    get<PageResponse<Resource>>('/complaints/all', { params }),
  get: (id: Id) => get<Resource>(`/complaints/${id}`),
  updateStatus: (id: Id, status: string) =>
    patch<Resource>(`/complaints/${id}/status`, { status }),
  comments: (id: Id) => get<Resource[]>(`/complaints/${id}/comments`),
  addComment: (id: Id, body: Resource) =>
    post<Resource>(`/complaints/${id}/comments`, body),
  categories: () => get<string[]>('/complaints/categories'),
}

export const chatbotApi = {
  ask: (body: Resource) => post<Resource>('/chatbot/ask', body),
  faqs: () => get<Resource[]>('/chatbot/faqs'),
  addFaq: (body: Resource) => post<Resource>('/chatbot/faqs', body),
  updateFaq: (id: Id, body: Resource) => put<Resource>(`/chatbot/faqs/${id}`, body),
  removeFaq: (id: Id) => del<void>(`/chatbot/faqs/${id}`),
}

export const notificationsApi = {
  my: (params?: ListQuery) =>
    get<PageResponse<Resource>>('/notifications/my', { params }),
  unreadCount: () => get<{ count: number }>('/notifications/my/unread-count'),
  markRead: (id: Id) => patch<void>(`/notifications/${id}/read`),
  markAllRead: () => patch<void>('/notifications/read-all'),
  send: (body: Resource) => post<Resource>('/notifications', body),
  remove: (id: Id) => del<void>(`/notifications/${id}`),
}

export const academicYearsApi = {
  list: (params?: ListQuery) =>
    get<PageResponse<Resource>>('/academic-years', { params }),
  create: (body: Resource) => post<Resource>('/academic-years', body),
  current: () => get<Resource>('/academic-years/current'),
  get: (id: Id) => get<Resource>(`/academic-years/${id}`),
  update: (id: Id, body: Resource) =>
    put<Resource>(`/academic-years/${id}`, body),
  activate: (id: Id) => patch<Resource>(`/academic-years/${id}/activate`),
  remove: (id: Id) => del<void>(`/academic-years/${id}`),
}

export const semestersApi = {
  list: (params?: ListQuery) => get<PageResponse<Resource>>('/semesters', { params }),
  create: (body: Resource) => post<Resource>('/semesters', body),
  current: () => get<Resource>('/semesters/current'),
  get: (id: Id) => get<Resource>(`/semesters/${id}`),
  update: (id: Id, body: Resource) => put<Resource>(`/semesters/${id}`, body),
  updateStatus: (id: Id, status: string) =>
    patch<Resource>(`/semesters/${id}/status`, { status }),
  remove: (id: Id) => del<void>(`/semesters/${id}`),
}

export const coursesApi = {
  list: (params?: ListQuery) => get<PageResponse<Resource>>('/courses', { params }),
  create: (body: Resource) => post<Resource>('/courses', body),
  get: (id: Id) => get<Resource>(`/courses/${id}`),
  update: (id: Id, body: Resource) => put<Resource>(`/courses/${id}`, body),
  remove: (id: Id) => del<void>(`/courses/${id}`),
}

export const subjectsApi = {
  list: (params?: ListQuery) => get<PageResponse<Resource>>('/subjects', { params }),
  create: (body: Resource) => post<Resource>('/subjects', body),
  get: (id: Id) => get<Resource>(`/subjects/${id}`),
  byCode: (subjectCode: string) => get<Resource>(`/subjects/code/${subjectCode}`),
  update: (id: Id, body: Resource) => put<Resource>(`/subjects/${id}`, body),
  remove: (id: Id) => del<void>(`/subjects/${id}`),
  lecturers: (subjectId: Id) =>
    get<Resource[]>(`/subjects/${subjectId}/lecturers`),
  registrations: (subjectId: Id, params?: ListQuery) =>
    get<PageResponse<Resource>>(`/subjects/${subjectId}/registrations`, { params }),
}

export const subjectAssignmentsApi = {
  list: (params?: ListQuery) =>
    get<PageResponse<Resource>>('/subject-assignments', { params }),
  create: (body: Resource) => post<Resource>('/subject-assignments', body),
  get: (id: Id) => get<Resource>(`/subject-assignments/${id}`),
  update: (id: Id, body: Resource) =>
    put<Resource>(`/subject-assignments/${id}`, body),
  remove: (id: Id) => del<void>(`/subject-assignments/${id}`),
  my: () => get<Resource[]>('/subject-assignments/my'),
}

export const registrationsApi = {
  available: () => get<Resource[]>('/registrations/available'),
  create: (body: Resource) => post<Resource>('/registrations', body),
  my: (params?: ListQuery) =>
    get<PageResponse<Resource>>('/registrations/my', { params }),
  update: (id: Id, body: Resource) => put<Resource>(`/registrations/${id}`, body),
  remove: (id: Id) => del<void>(`/registrations/${id}`),
  all: (params?: ListQuery) =>
    get<PageResponse<Resource>>('/registrations', { params }),
  updateStatus: (id: Id, status: string) =>
    patch<Resource>(`/registrations/${id}/status`, { status }),
}

export const eligibilityApi = {
  my: (semesterId: Id) =>
    get<Resource>('/eligibility/my', { params: { semesterId } }),
  byStudent: (studentId: Id) => get<Resource>(`/eligibility/student/${studentId}`),
  list: (params?: ListQuery) => get<PageResponse<Resource>>('/eligibility', { params }),
  calculate: (body: Resource) => post<Resource>('/eligibility/calculate', body),
  override: (id: Id, body: Resource) =>
    put<Resource>(`/eligibility/${id}/override`, body),
}

export const examTimetablesApi = {
  list: (params?: ListQuery) =>
    get<PageResponse<Resource>>('/exam-timetables', { params }),
  my: () => get<Resource[]>('/exam-timetables/my'),
  create: (body: Resource) => post<Resource>('/exam-timetables', body),
  get: (id: Id) => get<Resource>(`/exam-timetables/${id}`),
  update: (id: Id, body: Resource) =>
    put<Resource>(`/exam-timetables/${id}`, body),
  remove: (id: Id) => del<void>(`/exam-timetables/${id}`),
  publish: (id: Id) => patch<Resource>(`/exam-timetables/${id}/publish`),
}

export const repeatApplicationsApi = {
  create: (body: Resource) => post<Resource>('/repeat-applications', body),
  my: (params?: ListQuery) =>
    get<PageResponse<Resource>>('/repeat-applications/my', { params }),
  get: (id: Id) => get<Resource>(`/repeat-applications/${id}`),
  remove: (id: Id) => del<void>(`/repeat-applications/${id}`),
  all: (params?: ListQuery) =>
    get<PageResponse<Resource>>('/admin/repeat-applications', { params }),
  approve: (id: Id) =>
    post<Resource>(`/admin/repeat-applications/${id}/approve`),
  reject: (id: Id, body: Resource) =>
    post<Resource>(`/admin/repeat-applications/${id}/reject`, body),
}

export const medicalApplicationsApi = {
  create: (form: FormData) => post<Resource>('/medical-applications', form),
  my: (params?: ListQuery) =>
    get<PageResponse<Resource>>('/medical-applications/my', { params }),
  get: (id: Id) => get<Resource>(`/medical-applications/${id}`),
  document: (id: Id) => download(`/medical-applications/${id}/document`),
  remove: (id: Id) => del<void>(`/medical-applications/${id}`),
  all: (params?: ListQuery) =>
    get<PageResponse<Resource>>('/admin/medical-applications', { params }),
  approve: (id: Id) =>
    post<Resource>(`/admin/medical-applications/${id}/approve`),
  reject: (id: Id, body: Resource) =>
    post<Resource>(`/admin/medical-applications/${id}/reject`, body),
}

export const resultUploadApi = {
  template: (subjectId: Id) => download('/results/template', { params: { subjectId } }),
  upload: (form: FormData) => post<Resource>('/results/upload', form),
  uploadById: (uploadId: Id) => get<Resource>(`/results/uploads/${uploadId}`),
  validate: (body: Resource) => post<Resource>('/results/validate', body),
  discard: (uploadId: Id) => del<void>(`/results/uploads/${uploadId}`),
}

export const resultSubmissionApi = {
  submit: (body: Resource) => post<Resource>('/results/submit', body),
  submissions: (params?: ListQuery) =>
    get<PageResponse<Resource>>('/results/submissions', { params }),
  submission: (id: Id) => get<Resource>(`/results/submissions/${id}`),
  resubmit: (id: Id, body: Resource) =>
    post<Resource>(`/results/submissions/${id}/resubmit`, body),
}

export const resultApprovalApi = {
  pending: (params?: ListQuery) =>
    get<PageResponse<Resource>>('/admin/results/pending', { params }),
  get: (id: Id) => get<Resource>(`/admin/results/${id}`),
  approve: (id: Id) => post<Resource>(`/admin/results/${id}/approve`),
  reject: (id: Id, body: Resource) =>
    post<Resource>(`/admin/results/${id}/reject`, body),
  approved: (params?: ListQuery) =>
    get<PageResponse<Resource>>('/admin/results/approved', { params }),
}

export const resultPublicationApi = {
  schedule: (id: Id, body: Resource) =>
    post<Resource>(`/admin/results/${id}/schedule`, body),
  reschedule: (id: Id, body: Resource) =>
    put<Resource>(`/admin/results/${id}/schedule`, body),
  cancelSchedule: (id: Id) => del<void>(`/admin/results/${id}/schedule`),
  schedules: (params?: ListQuery) =>
    get<PageResponse<Resource>>('/admin/results/schedules', { params }),
  publish: (id: Id) => post<Resource>(`/admin/results/${id}/publish`),
}

export const studentResultApi = {
  mine: (params?: ListQuery) =>
    get<PageResponse<Resource>>('/student/results', { params }),
  bySemester: (semesterId: Id) =>
    get<Resource>(`/student/results/${semesterId}`),
}

export const resultRevisionApi = {
  revisions: (id: Id) => get<Resource[]>(`/admin/results/${id}/revisions`),
  revise: (id: Id, body: Resource) =>
    post<Resource>(`/admin/results/${id}/revise`, body),
}

export const studentAnalyticsApi = {
  summary: (studentId: Id) =>
    get<Resource>(`/analytics/students/${studentId}/summary`),
  gpaSemesters: (studentId: Id) =>
    get<Resource[]>(`/analytics/students/${studentId}/gpa/semesters`),
  gpaYears: (studentId: Id) =>
    get<Resource[]>(`/analytics/students/${studentId}/gpa/years`),
  gpaStream: (studentId: Id, stream: string) =>
    get<Resource>(`/analytics/students/${studentId}/gpa/streams/${stream}`),
  gpaOverall: (studentId: Id) =>
    get<Resource>(`/analytics/students/${studentId}/gpa/overall`),
  gradeDistribution: (studentId: Id) =>
    get<Resource>(`/analytics/students/${studentId}/grade-distribution`),
}

export const adminAnalyticsApi = {
  overview: () => get<Resource>('/analytics/admin/overview'),
  gradeDistribution: (params?: ListQuery) =>
    get<Resource>('/analytics/admin/grade-distribution', { params }),
  subjectPerformance: (subjectCode: string) =>
    get<Resource>(`/analytics/admin/subjects/${subjectCode}/performance`),
}

export const rankingsApi = {
  batch: (intakeYear: number, params?: ListQuery) =>
    get<PageResponse<Resource>>(`/analytics/rankings/batches/${intakeYear}`, {
      params,
    }),
  top: (intakeYear: number) =>
    get<Resource[]>(`/analytics/rankings/batches/${intakeYear}/top`),
  streamTop: (intakeYear: number, stream: string) =>
    get<Resource[]>(
      `/analytics/rankings/batches/${intakeYear}/streams/${stream}/top`,
    ),
  generate: (intakeYear: number) =>
    post<Resource>(`/analytics/rankings/batches/${intakeYear}/generate`),
  mine: () => get<Resource>('/analytics/rankings/my'),
}

export const deansListApi = {
  list: (params?: ListQuery) =>
    get<PageResponse<Resource>>('/analytics/deans-list', { params }),
  generate: (body: Resource) =>
    post<Resource>('/analytics/deans-list/generate', body),
  excluded: (academicYearId: Id) =>
    get<Resource[]>(`/analytics/deans-list/${academicYearId}/excluded`),
  mine: () => get<Resource>('/analytics/deans-list/my'),
}

export const transcriptApi = {
  preview: (studentId: Id) =>
    get<Resource>(`/analytics/students/${studentId}/transcript`),
  pdf: (studentId: Id) =>
    download(`/analytics/students/${studentId}/transcript/pdf`),
  generate: (studentId: Id) =>
    post<Resource>(`/analytics/students/${studentId}/transcript/generate`),
  verify: (transcriptNo: string) =>
    get<Resource>(`/analytics/transcripts/${transcriptNo}/verify`),
  reports: (params?: ListQuery) =>
    get<PageResponse<Resource>>('/analytics/reports/history', { params }),
}

export const lookupApi = {
  gradingScale: () => get<Resource[]>('/analytics/lookups/grading-scale'),
  batches: () => get<number[]>('/analytics/lookups/batches'),
  academicYears: () => get<Resource[]>('/analytics/lookups/academic-years'),
  students: () => get<Resource[]>('/analytics/lookups/students'),
}
