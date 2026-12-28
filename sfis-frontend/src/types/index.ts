export type Role = 'STUDENT' | 'LECTURER' | 'ADMIN'

export interface ApiResponse<T> {
  success: boolean
  message: string
  data: T
  timestamp: string
}

export interface ErrorResponse {
  success: false
  status: number
  error: string
  message: string
  path: string
  timestamp: string
}

export interface PageResponse<T> {
  content: T[]
  page: number
  size: number
  totalElements: number
  totalPages: number
  last: boolean
}

export interface PageQuery {
  page?: number
  size?: number
  sort?: string
}

export interface AuthUser {
  id: number
  email: string
  fullName: string
  role: Role
  status: string
}

export interface LoginRequest {
  email: string
  password: string
}

export interface AuthResult {
  accessToken: string
  tokenType: string
  expiresInMs: number
  user: AuthUser
}

export interface HealthStatus {
  status: string
  application: string
  time: string
}
