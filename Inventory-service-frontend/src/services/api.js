/**
 * api.js — Axios instance with JWT auth, error handling, and token refresh.
 * Single source of truth for all backend communication.
 */
import axios from 'axios'

const BASE_URL = import.meta.env.VITE_API_URL || '/api'

const api = axios.create({
  baseURL: BASE_URL,
  timeout: 15000,
  headers: { 'Content-Type': 'application/json' },
})

// ── Request interceptor: attach JWT token ─────────────────────────────────
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) config.headers.Authorization = `Bearer ${token}`
    return config
  },
  (error) => Promise.reject(error),
)

// ── Response interceptor: unwrap data, handle 401, normalise errors ───────
api.interceptors.response.use(
  (response) => response.data,
  async (error) => {
    const status  = error.response?.status
    const message = error.response?.data?.message || error.message || 'Network error'

    if (status === 401) {
      const refreshToken = localStorage.getItem('refreshToken')
      if (refreshToken && !error.config._retry) {
        error.config._retry = true
        try {
          const res      = await axios.post(`${BASE_URL}/auth/refresh`, { refreshToken })
          const newToken = res.data?.data?.token
          if (newToken) {
            localStorage.setItem('token', newToken)
            error.config.headers.Authorization = `Bearer ${newToken}`
            return api(error.config)
          }
        } catch {
          // refresh failed — fall through to clear auth
        }
      }
      // Clear auth state and redirect to login
      localStorage.removeItem('token')
      localStorage.removeItem('refreshToken')
      localStorage.removeItem('user')
      window.location.href = '/login'
    }

    return Promise.reject({ message, status, data: error.response?.data })
  },
)

export default api
