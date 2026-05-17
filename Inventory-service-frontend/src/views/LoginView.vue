<script setup>
import { ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useAuth } from '@/stores/auth.js'
import { Package, Eye, EyeOff, Loader2 } from 'lucide-vue-next'

const router = useRouter()
const route  = useRoute()
const { login, state } = useAuth()

const form         = ref({ username: '', password: '' })
const showPassword = ref(false)
const error        = ref('')

async function handleLogin() {
  error.value = ''
  if (!form.value.username || !form.value.password) {
    error.value = 'Username and password are required'
    return
  }
  try {
    await login(form.value.username, form.value.password)
    const redirect = route.query.redirect || '/'
    router.push(redirect)
  } catch (err) {
    error.value = err.message || 'Invalid credentials. Please try again.'
  }
}
</script>

<template>
  <div class="min-h-screen bg-gradient-to-br from-indigo-50 via-white to-purple-50 flex items-center justify-center p-4">
    <div class="w-full max-w-md">
      <!-- Logo -->
      <div class="text-center mb-8">
        <div class="w-16 h-16 bg-gradient-to-br from-indigo-600 to-purple-600 rounded-2xl flex items-center justify-center mx-auto mb-4 shadow-xl shadow-indigo-200">
          <Package class="w-8 h-8 text-white" />
        </div>
        <h1 class="text-2xl font-bold text-slate-800">EduPlus Inventory</h1>
        <p class="text-slate-500 text-sm mt-1">Sign in to your account</p>
      </div>

      <!-- Card -->
      <div class="bg-white rounded-2xl shadow-xl border border-slate-100 p-8">
        <form @submit.prevent="handleLogin" class="space-y-5">
          <!-- Error -->
          <div v-if="error" class="p-3 bg-red-50 border border-red-200 rounded-xl text-sm text-red-700">
            {{ error }}
          </div>

          <!-- Username -->
          <div>
            <label class="block text-sm font-medium text-slate-700 mb-1.5">Username or Email</label>
            <input
              v-model="form.username"
              type="text"
              required
              autocomplete="username"
              placeholder="Enter your username"
              class="w-full px-4 py-3 border border-slate-200 rounded-xl text-sm focus:outline-none focus:border-indigo-400 focus:ring-2 focus:ring-indigo-100 transition-all"
            />
          </div>

          <!-- Password -->
          <div>
            <label class="block text-sm font-medium text-slate-700 mb-1.5">Password</label>
            <div class="relative">
              <input
                v-model="form.password"
                :type="showPassword ? 'text' : 'password'"
                required
                autocomplete="current-password"
                placeholder="Enter your password"
                class="w-full px-4 py-3 border border-slate-200 rounded-xl text-sm focus:outline-none focus:border-indigo-400 focus:ring-2 focus:ring-indigo-100 transition-all pr-12"
              />
              <button
                type="button"
                class="absolute right-3 top-1/2 -translate-y-1/2 text-slate-400 hover:text-slate-600"
                @click="showPassword = !showPassword"
              >
                <Eye v-if="!showPassword" class="w-5 h-5" />
                <EyeOff v-else class="w-5 h-5" />
              </button>
            </div>
          </div>

          <!-- Submit -->
          <button
            type="submit"
            :disabled="state.loading"
            class="w-full py-3 bg-gradient-to-r from-indigo-600 to-indigo-500 text-white rounded-xl font-medium text-sm hover:from-indigo-700 hover:to-indigo-600 transition-all shadow-lg shadow-indigo-200 disabled:opacity-60 disabled:cursor-not-allowed flex items-center justify-center gap-2"
          >
            <Loader2 v-if="state.loading" class="w-4 h-4 animate-spin" />
            {{ state.loading ? 'Signing in...' : 'Sign In' }}
          </button>
        </form>
      </div>
    </div>
  </div>
</template>
