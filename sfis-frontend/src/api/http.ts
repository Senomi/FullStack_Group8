import axios, { AxiosError } from 'axios'
import type { ErrorResponse } from '../types'
import { UNAUTHORIZED_EVENT, clearAuth, getToken } from '../auth/storage'

export const API_BASE_URL = import.meta.env.VITE_API_BASE_URL ?? '/api/v1'

export const http = axios.create({
  baseURL: API_BASE_URL,
  headers: { 'Content-Type': 'application/json' },
  timeout: 20000,
})

http.interceptors.request.use((config) => {
  const token = getToken()
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

http.interceptors.response.use(
  (response) => response,
  (error: AxiosError<ErrorResponse>) => {
    if (error.response?.status === 401) {
      clearAuth()
      window.dispatchEvent(new Event(UNAUTHORIZED_EVENT))
    }
    const message =
      error.response?.data?.message ?? error.message ?? 'The request failed'
    return Promise.reject(new Error(message, { cause: error }))
  },
)
