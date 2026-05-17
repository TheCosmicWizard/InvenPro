/**
 * auth.js — lightweight reactive auth store (no Pinia needed)
 */
import { reactive, computed } from 'vue'
import { authService } from '@/services/auth.service.js'

const state = reactive({
  user: authService.getUser(),
  token: localStorage.getItem('token'),
  loading: false,
  error: null,
})

export const useAuth = () => {
  const isLoggedIn = computed(() => !!state.token)
  const user = computed(() => state.user)
  const isAdmin = computed(() => state.user?.roles?.includes('ROLE_ADMIN'))

  async function login(username, password) {
    state.loading = true
    state.error = null
    try {
      const res = await authService.login(username, password)
      state.user = res.data.user
      state.token = res.data.token
      return res
    } catch (err) {
      state.error = err.message || 'Login failed'
      throw err
    } finally {
      state.loading = false
    }
  }

  async function logout() {
    await authService.logout()
    state.user = null
    state.token = null
  }

  return { state, isLoggedIn, user, isAdmin, login, logout }
}
