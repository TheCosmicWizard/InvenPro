<script setup>
import { ref, computed, onMounted } from 'vue'
import { Bell, AlertTriangle, CheckCircle2, Info, XCircle, Trash2, Check, Loader2 } from 'lucide-vue-next'
import PageHeader from '@/components/ui/PageHeader.vue'
import LoadingState from '@/components/ui/LoadingState.vue'
import { notificationService } from '@/services/inventory.service.js'

const activeFilter  = ref('all')
const notifications = ref([])
const loading       = ref(false)
const error         = ref(null)

const filters = [
  { key: 'all',       label: 'All'       },
  { key: 'unread',    label: 'Unread'    },
  { key: 'inventory', label: 'Inventory' },
  { key: 'orders',    label: 'Orders'    },
  { key: 'finance',   label: 'Finance'   },
  { key: 'vendors',   label: 'Vendors'   },
]

const typeConfig = {
  WARNING: { icon: AlertTriangle, bg: 'bg-amber-100',  color: 'text-amber-600',  border: 'border-amber-200'  },
  INFO:    { icon: Info,          bg: 'bg-blue-100',   color: 'text-blue-600',   border: 'border-blue-200'   },
  SUCCESS: { icon: CheckCircle2,  bg: 'bg-emerald-100',color: 'text-emerald-600',border: 'border-emerald-200'},
  ERROR:   { icon: XCircle,       bg: 'bg-red-100',    color: 'text-red-600',    border: 'border-red-200'    },
  ALERT:   { icon: XCircle,       bg: 'bg-red-100',    color: 'text-red-600',    border: 'border-red-200'    },
}

// Computed filtered list — no duplicate functions
const filteredNotifications = computed(() => {
  if (activeFilter.value === 'all')    return notifications.value
  if (activeFilter.value === 'unread') return notifications.value.filter(n => !n.isRead)
  return notifications.value.filter(n =>
    n.module?.toLowerCase() === activeFilter.value
  )
})

const unreadCount = computed(() => notifications.value.filter(n => !n.isRead).length)

async function loadNotifications() {
  loading.value = true
  error.value   = null
  try {
    const res = await notificationService.list({ pageSize: 50 })
    if (res?.success) {
      notifications.value = res.data || []
    }
  } catch (err) {
    error.value = err.message || 'Failed to load notifications'
  } finally {
    loading.value = false
  }
}

async function markRead(id) {
  try {
    await notificationService.markRead(id)
    const n = notifications.value.find(n => n.id === id)
    if (n) n.isRead = true
  } catch {}
}

async function markAllRead() {
  try {
    await notificationService.markAllRead()
    notifications.value.forEach(n => (n.isRead = true))
  } catch {}
}

async function deleteNotif(id) {
  try {
    await notificationService.delete(id)
    notifications.value = notifications.value.filter(n => n.id !== id)
  } catch {}
}

function getTypeConfig(type) {
  return typeConfig[type] || typeConfig.INFO
}

onMounted(loadNotifications)
</script>

<template>
  <div class="space-y-6">
    <PageHeader
      title="Notifications"
      subtitle="Stay updated with system alerts, order updates, and inventory changes"
      :icon="Bell"
      icon-bg="from-pink-500 to-pink-600"
    >
      <button
        class="flex items-center gap-2 px-4 py-2 bg-slate-100 text-slate-700 rounded-xl text-sm font-medium hover:bg-slate-200 transition-colors"
        @click="markAllRead"
      >
        <Check class="w-4 h-4" /> Mark All Read
      </button>
    </PageHeader>

    <LoadingState :loading="loading" :error="error" label="Loading notifications..." @retry="loadNotifications" />

    <template v-if="!loading && !error">
      <!-- Summary cards -->
      <div class="grid grid-cols-2 lg:grid-cols-4 gap-4">
        <div
          v-for="(cfg, key) in typeConfig"
          :key="key"
          class="bg-white rounded-2xl p-4 shadow-sm border border-slate-100"
        >
          <div class="flex items-center gap-3">
            <div :class="['w-10 h-10 rounded-xl flex items-center justify-center', cfg.bg]">
              <component :is="cfg.icon" :class="['w-5 h-5', cfg.color]" />
            </div>
            <div>
              <p class="text-xl font-bold text-slate-800">
                {{ notifications.filter(n => n.type === key).length }}
              </p>
              <p class="text-xs text-slate-500 capitalize">{{ key.toLowerCase() }} alerts</p>
            </div>
          </div>
        </div>
      </div>

      <!-- Filter tabs -->
      <div class="flex gap-2 flex-wrap">
        <button
          v-for="f in filters"
          :key="f.key"
          :class="[
            'px-4 py-2 rounded-xl text-sm font-medium transition-all',
            activeFilter === f.key
              ? 'bg-gradient-to-r from-indigo-600 to-indigo-500 text-white shadow-lg shadow-indigo-200'
              : 'bg-white text-slate-600 border border-slate-200 hover:border-indigo-300',
          ]"
          @click="activeFilter = f.key"
        >
          {{ f.label }}
          <span
            v-if="f.key === 'unread' && unreadCount > 0"
            class="ml-1.5 bg-red-500 text-white text-xs rounded-full px-1.5 py-0.5"
          >
            {{ unreadCount }}
          </span>
        </button>
      </div>

      <!-- Notifications list -->
      <div class="space-y-3">
        <TransitionGroup name="notif-list">
          <div
            v-for="notif in filteredNotifications"
            :key="notif.id"
            :class="[
              'bg-white rounded-2xl p-4 shadow-sm border transition-all',
              !notif.isRead ? 'border-indigo-200 bg-indigo-50/30' : 'border-slate-100',
            ]"
          >
            <div class="flex gap-4">
              <div
                :class="[
                  'w-10 h-10 rounded-xl flex items-center justify-center shrink-0',
                  getTypeConfig(notif.type).bg,
                ]"
              >
                <component
                  :is="getTypeConfig(notif.type).icon"
                  :class="['w-5 h-5', getTypeConfig(notif.type).color]"
                />
              </div>
              <div class="flex-1 min-w-0">
                <div class="flex items-start justify-between gap-2">
                  <div class="flex items-center gap-2">
                    <h3 class="font-semibold text-slate-800 text-sm">{{ notif.title }}</h3>
                    <span v-if="!notif.isRead" class="w-2 h-2 rounded-full bg-indigo-500 shrink-0" />
                  </div>
                  <span class="text-xs text-slate-400 shrink-0">
                    {{ notif.dateCreated ? new Date(notif.dateCreated).toLocaleDateString('en-IN') : '' }}
                  </span>
                </div>
                <p class="text-sm text-slate-600 mt-1 leading-relaxed">{{ notif.message }}</p>
                <div class="flex items-center gap-3 mt-2">
                  <span
                    v-if="notif.module"
                    class="text-xs bg-slate-100 text-slate-600 px-2 py-0.5 rounded-full capitalize"
                  >
                    {{ notif.module.toLowerCase() }}
                  </span>
                  <button
                    v-if="!notif.isRead"
                    class="text-xs text-indigo-600 font-medium hover:underline"
                    @click="markRead(notif.id)"
                  >
                    Mark as read
                  </button>
                  <button
                    class="text-xs text-red-500 font-medium hover:underline ml-auto flex items-center gap-1"
                    @click="deleteNotif(notif.id)"
                  >
                    <Trash2 class="w-3 h-3" /> Delete
                  </button>
                </div>
              </div>
            </div>
          </div>
        </TransitionGroup>

        <div
          v-if="filteredNotifications.length === 0"
          class="bg-white rounded-2xl p-12 shadow-sm border border-slate-100 text-center"
        >
          <div class="w-16 h-16 rounded-full bg-slate-100 flex items-center justify-center mx-auto mb-3">
            <Bell class="w-8 h-8 text-slate-300" />
          </div>
          <p class="font-medium text-slate-600">No notifications</p>
          <p class="text-sm text-slate-400 mt-1">You're all caught up!</p>
        </div>
      </div>
    </template>
  </div>
</template>

<style scoped>
.notif-list-enter-active,
.notif-list-leave-active {
  transition: all 0.3s ease;
}
.notif-list-enter-from,
.notif-list-leave-to {
  opacity: 0;
  transform: translateX(-20px);
}
</style>
