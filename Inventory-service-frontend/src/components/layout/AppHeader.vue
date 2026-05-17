<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Menu, Search, Bell, ChevronDown, X } from 'lucide-vue-next'
import { useAuth } from '@/stores/auth.js'
import { notificationService } from '@/services/inventory.service.js'

defineProps({ collapsed: Boolean })
const emit = defineEmits(['toggleSidebar', 'openMobile'])

const route  = useRoute()
const router = useRouter()
const { logout, user } = useAuth()

const searchQuery       = ref('')
const showNotifications = ref(false)
const showProfile       = ref(false)
const notifications     = ref([])
const unreadCount       = ref(0)

const pageTitle = computed(() => {
  const map = {
    '/':                     'Dashboard',
    '/inventory':            'Inventory Master',
    '/stock':                'Stock Management',
    '/stock-verification':   'Stock Verification',
    '/material-inward':      'Material Inward',
    '/material-maintenance': 'Material Maintenance',
    '/vendors':              'Vendor Management',
    '/purchase-requisition': 'Purchase Requisition',
    '/purchase-orders':      'Purchase Orders',
    '/quotations':           'Quotations',
    '/advance-request':      'Advance Request',
    '/budget':               'Budget',
    '/invoice':              'Invoice',
    '/bills':                'Bills',
    '/reports':              'Reports & Analytics',
    '/notifications':        'Notifications',
    '/users':                'User & Role Management',
    '/settings':             'Settings',
  }
  return map[route.path] || 'Dashboard'
})

const notifColors = {
  WARNING: 'bg-amber-100 text-amber-600',
  INFO:    'bg-blue-100 text-blue-600',
  SUCCESS: 'bg-emerald-100 text-emerald-600',
  ERROR:   'bg-red-100 text-red-600',
  ALERT:   'bg-red-100 text-red-600',
}

const notifIcon = (type) => {
  const icons = { WARNING: '!', SUCCESS: '✓', ERROR: '✕', ALERT: '✕' }
  return icons[type] || 'i'
}

async function loadNotifications() {
  try {
    const res = await notificationService.list({ pageSize: 5, page: 1 })
    if (res?.success) {
      notifications.value = res.data || []
      unreadCount.value   = notifications.value.filter(n => !n.isRead).length
    }
  } catch {
    // silently fail — header notifications are non-critical
  }
}

async function handleMarkAllRead() {
  try {
    await notificationService.markAllRead()
    notifications.value.forEach(n => (n.isRead = true))
    unreadCount.value = 0
  } catch {}
}

async function handleLogout() {
  showProfile.value = false
  await logout()
  router.push('/login')
}

const toggleNotifications = () => {
  showNotifications.value = !showNotifications.value
  showProfile.value = false
  if (showNotifications.value) loadNotifications()
}

const toggleProfile = () => {
  showProfile.value       = !showProfile.value
  showNotifications.value = false
}

const closeAll = () => {
  showNotifications.value = false
  showProfile.value       = false
}

const userInitials = computed(() => {
  const name = user.value?.fullName || user.value?.username || 'AD'
  return name.split(' ').map(n => n[0]).join('').toUpperCase().slice(0, 2)
})

onMounted(loadNotifications)
</script>

<template>
  <header
    class="fixed top-0 right-0 z-20 h-16 bg-white/90 backdrop-blur-md border-b border-slate-200/80 shadow-sm flex items-center px-4 gap-4 transition-all duration-300"
    :style="{ left: collapsed ? '4rem' : '16rem' }"
  >
    <!-- Mobile menu button -->
    <button
      class="lg:hidden p-2 rounded-xl text-slate-500 hover:text-slate-700 hover:bg-slate-100 transition-colors"
      @click="emit('openMobile')"
    >
      <Menu class="w-5 h-5" />
    </button>

    <!-- Desktop collapse toggle -->
    <button
      class="hidden lg:flex p-2 rounded-xl text-slate-500 hover:text-slate-700 hover:bg-slate-100 transition-colors"
      @click="emit('toggleSidebar')"
    >
      <Menu class="w-5 h-5" />
    </button>

    <!-- Page title -->
    <div class="hidden sm:block">
      <h1 class="text-lg font-semibold text-slate-800">{{ pageTitle }}</h1>
    </div>

    <!-- Search -->
    <div class="flex-1 max-w-md mx-auto hidden md:block">
      <div class="relative">
        <svg class="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-slate-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" />
        </svg>
        <input
          v-model="searchQuery"
          type="text"
          placeholder="Search items, orders, vendors..."
          class="w-full pl-9 pr-4 py-2 bg-slate-100 border border-transparent rounded-xl text-sm text-slate-700 placeholder-slate-400 focus:outline-none focus:bg-white focus:border-indigo-300 focus:ring-2 focus:ring-indigo-100 transition-all"
        />
      </div>
    </div>

    <div class="ml-auto flex items-center gap-2">
      <!-- Notifications -->
      <div class="relative">
        <button
          class="relative p-2 rounded-xl text-slate-500 hover:text-slate-700 hover:bg-slate-100 transition-colors"
          @click="toggleNotifications"
        >
          <Bell class="w-5 h-5" />
          <span
            v-if="unreadCount > 0"
            class="absolute top-1 right-1 w-4 h-4 bg-red-500 text-white text-xs rounded-full flex items-center justify-center font-bold"
          >
            {{ unreadCount > 9 ? '9+' : unreadCount }}
          </span>
        </button>

        <Transition name="dropdown">
          <div
            v-if="showNotifications"
            class="absolute right-0 top-12 w-80 bg-white rounded-2xl shadow-2xl border border-slate-200/80 overflow-hidden z-50"
          >
            <div class="flex items-center justify-between px-4 py-3 border-b border-slate-100">
              <h3 class="font-semibold text-slate-800">Notifications</h3>
              <div class="flex items-center gap-2">
                <button
                  class="text-xs text-indigo-600 font-medium hover:underline"
                  @click="handleMarkAllRead"
                >
                  Mark all read
                </button>
                <button @click="showNotifications = false" class="text-slate-400 hover:text-slate-600">
                  <X class="w-4 h-4" />
                </button>
              </div>
            </div>
            <div class="max-h-72 overflow-y-auto">
              <div v-if="notifications.length === 0" class="px-4 py-8 text-center text-slate-400 text-sm">
                No notifications
              </div>
              <div
                v-for="notif in notifications"
                :key="notif.id"
                :class="[
                  'flex gap-3 px-4 py-3 hover:bg-slate-50 cursor-pointer transition-colors border-b border-slate-50',
                  !notif.isRead ? 'bg-indigo-50/40' : '',
                ]"
              >
                <div
                  :class="[
                    'w-8 h-8 rounded-full flex items-center justify-center shrink-0 text-xs font-bold',
                    notifColors[notif.type] || 'bg-slate-100 text-slate-600',
                  ]"
                >
                  {{ notifIcon(notif.type) }}
                </div>
                <div class="flex-1 min-w-0">
                  <p class="text-sm font-medium text-slate-800">{{ notif.title }}</p>
                  <p class="text-xs text-slate-500 truncate">{{ notif.message }}</p>
                </div>
                <div v-if="!notif.isRead" class="w-2 h-2 rounded-full bg-indigo-500 mt-1.5 shrink-0" />
              </div>
            </div>
            <div class="px-4 py-2.5 text-center border-t border-slate-100">
              <router-link
                to="/notifications"
                class="text-sm text-indigo-600 font-medium hover:underline"
                @click="showNotifications = false"
              >
                View all notifications
              </router-link>
            </div>
          </div>
        </Transition>
      </div>

      <!-- Profile -->
      <div class="relative">
        <button
          class="flex items-center gap-2 pl-2 pr-3 py-1.5 rounded-xl hover:bg-slate-100 transition-colors"
          @click="toggleProfile"
        >
          <div class="w-8 h-8 rounded-full bg-gradient-to-br from-indigo-400 to-purple-500 flex items-center justify-center text-white text-xs font-bold">
            {{ userInitials }}
          </div>
          <div class="hidden sm:block text-left">
            <p class="text-sm font-medium text-slate-700 leading-tight">{{ user?.fullName || 'Admin' }}</p>
            <p class="text-xs text-slate-400 leading-tight">{{ user?.roles?.[0]?.replace('ROLE_', '') || 'User' }}</p>
          </div>
          <ChevronDown class="w-4 h-4 text-slate-400 hidden sm:block" />
        </button>

        <Transition name="dropdown">
          <div
            v-if="showProfile"
            class="absolute right-0 top-12 w-52 bg-white rounded-2xl shadow-2xl border border-slate-200/80 overflow-hidden z-50"
          >
            <div class="px-4 py-3 border-b border-slate-100">
              <p class="font-semibold text-slate-800 text-sm">{{ user?.fullName || 'Admin' }}</p>
              <p class="text-xs text-slate-500">{{ user?.email || '' }}</p>
            </div>
            <div class="py-1">
              <router-link
                to="/settings"
                class="flex items-center gap-2 px-4 py-2 text-sm text-slate-700 hover:bg-slate-50 transition-colors"
                @click="showProfile = false"
              >
                Profile Settings
              </router-link>
              <router-link
                to="/users"
                class="flex items-center gap-2 px-4 py-2 text-sm text-slate-700 hover:bg-slate-50 transition-colors"
                @click="showProfile = false"
              >
                User Management
              </router-link>
            </div>
            <div class="border-t border-slate-100 py-1">
              <button
                @click="handleLogout"
                class="flex items-center gap-2 px-4 py-2 text-sm text-red-600 hover:bg-red-50 transition-colors w-full"
              >
                Sign Out
              </button>
            </div>
          </div>
        </Transition>
      </div>
    </div>
  </header>

  <!-- Click outside to close dropdowns -->
  <div v-if="showNotifications || showProfile" class="fixed inset-0 z-10" @click="closeAll" />
</template>

<style scoped>
.dropdown-enter-active,
.dropdown-leave-active {
  transition: all 0.2s cubic-bezier(0.4, 0, 0.2, 1);
}
.dropdown-enter-from,
.dropdown-leave-to {
  opacity: 0;
  transform: translateY(-8px) scale(0.96);
}
</style>
