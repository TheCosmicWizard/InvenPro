import api from './api.js'

export const authService = {
  async login(username, password) {
    const res = await api.post('/auth/login', { username, password })
    if (res.success) {
      localStorage.setItem('token',        res.data.token)
      localStorage.setItem('refreshToken', res.data.refreshToken)
      localStorage.setItem('user',         JSON.stringify(res.data.user))
    }
    return res
  },

  async logout() {
    try { await api.post('/auth/logout') } catch {}
    localStorage.removeItem('token')
    localStorage.removeItem('refreshToken')
    localStorage.removeItem('user')
  },

  async getMe() {
    return api.get('/auth/me')
  },

  async changePassword(currentPassword, newPassword) {
    return api.post('/auth/change-password', { currentPassword, newPassword })
  },

  getUser() {
    try { return JSON.parse(localStorage.getItem('user')) } catch { return null }
  },

  isLoggedIn() {
    return !!localStorage.getItem('token')
  },
}
