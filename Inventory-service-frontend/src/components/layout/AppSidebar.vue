<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  LayoutDashboard, Package, Boxes, ShoppingCart, TrendingUp,
  BarChart3, Bell, Shield, Settings, ChevronLeft, ChevronRight, LogOut,
  Building2, FileText, Receipt, ClipboardList, ArrowUpCircle, DollarSign,
  Wrench, CheckSquare, X,
} from 'lucide-vue-next'
import { useAuth } from '@/stores/auth.js'

defineProps({ collapsed: Boolean, mobileOpen: Boolean })
const emit = defineEmits(['toggle', 'closeMobile'])

const route  = useRoute()
const router = useRouter()
const { user, logout } = useAuth()

const userInitials = computed(() => {
  const name = user.value?.fullName || user.value?.username || 'AD'
  return name.split(' ').map(n => n[0]).join('').toUpperCase().slice(0, 2)
})

const navGroups = [
  {
    label: 'Main',
    items: [{ name: 'Dashboard', icon: LayoutDashboard, route: '/' }],
  },
  {
    label: 'Inventory',
    items: [
      { name: 'Inventory Master',    icon: Package,       route: '/inventory'            },
      { name: 'Stock Management',    icon: Boxes,         route: '/stock'                },
      { name: 'Stock Verification',  icon: CheckSquare,   route: '/stock-verification'   },
      { name: 'Material Inward',     icon: ArrowUpCircle, route: '/material-inward'      },
      { name: 'Material Maintenance',icon: Wrench,        route: '/material-maintenance' },
    ],
  },
  {
    label: 'Procurement',
    items: [
      { name: 'Vendor Management',   icon: Building2,    route: '/vendors'               },
      { name: 'Purchase Requisition',icon: ClipboardList,route: '/purchase-requisition'  },
      { name: 'Purchase Orders',     icon: ShoppingCart, route: '/purchase-orders'       },
      { name: 'Quotations',          icon: FileText,     route: '/quotations'            },
      { name: 'Advance Request',     icon: DollarSign,   route: '/advance-request'       },
    ],
  },
  {
    label: 'Finance',
    items: [
      { name: 'Budget',  icon: TrendingUp, route: '/budget'  },
      { name: 'Invoice', icon: Receipt,    route: '/invoice'  },
      { name: 'Bills',   icon: FileText,   route: '/bills'    },
    ],
  },
  {
    label: 'System',
    items: [
      { name: 'Reports',       icon: BarChart3, route: '/reports'       },
      { name: 'Notifications', icon: Bell,      route: '/notifications' },
      { name: 'User & Roles',  icon: Shield,    route: '/users'         },
      { name: 'Settings',      icon: Settings,  route: '/settings'      },
    ],
  },
]

const isActive = (r) => {
  if (r === '/') return route.path === '/'
  return route.path.startsWith(r)
}

async function handleLogout() {
  await logout()
  router.push('/login')
}
</script>

<template>
  <!-- Mobile overlay -->
  <Transition name="fade-overlay">
    <div
      v-if="mobileOpen"
      class="fixed inset-0 bg-black/50 z-30 lg:hidden"
      @click="emit('closeMobile')"
    />
  </Transition>

  <!-- Sidebar -->
  <aside
    :class="[
      'fixed top-0 left-0 h-full z-40 flex flex-col bg-gradient-to-b from-slate-900 via-slate-800 to-slate-900 shadow-2xl sidebar-transition',
      collapsed ? 'w-16' : 'w-64',
      mobileOpen ? 'translate-x-0' : '-translate-x-full lg:translate-x-0',
    ]"
  >
    <!-- Logo -->
    <div class="flex items-center h-16 px-4 border-b border-slate-700/50 shrink-0">
      <div class="flex items-center gap-3 overflow-hidden">
        <div class="w-8 h-8 rounded-lg bg-gradient-to-br from-indigo-500 to-purple-600 flex items-center justify-center shrink-0 shadow-lg">
          <Boxes class="w-4 h-4 text-white" />
        </div>
        <Transition name="label-fade">
          <div v-if="!collapsed" class="overflow-hidden">
            <p class="text-white font-bold text-sm leading-tight whitespace-nowrap">InvenPro</p>
            <p class="text-slate-400 text-xs whitespace-nowrap">Management System</p>
          </div>
        </Transition>
      </div>
      <button
        class="ml-auto lg:hidden text-slate-400 hover:text-white transition-colors"
        @click="emit('closeMobile')"
      >
        <X class="w-5 h-5" />
      </button>
    </div>

    <!-- Nav -->
    <nav class="flex-1 overflow-y-auto py-4 px-2 space-y-1">
      <template v-for="group in navGroups" :key="group.label">
        <Transition name="label-fade">
          <p
            v-if="!collapsed"
            class="text-slate-500 text-xs font-semibold uppercase tracking-wider px-3 pt-4 pb-1 first:pt-1"
          >
            {{ group.label }}
          </p>
        </Transition>
        <div v-if="collapsed" class="border-t border-slate-700/40 my-2 first:hidden" />

        <router-link
          v-for="item in group.items"
          :key="item.route"
          :to="item.route"
          :title="collapsed ? item.name : ''"
          :class="[
            'flex items-center gap-3 px-3 py-2.5 rounded-xl text-sm font-medium transition-all duration-200 group relative',
            isActive(item.route)
              ? 'bg-gradient-to-r from-indigo-600 to-indigo-500 text-white shadow-lg shadow-indigo-500/25'
              : 'text-slate-400 hover:text-white hover:bg-slate-700/60',
          ]"
          @click="emit('closeMobile')"
        >
          <component :is="item.icon" class="w-5 h-5 shrink-0" />
          <Transition name="label-fade">
            <span v-if="!collapsed" class="whitespace-nowrap overflow-hidden">{{ item.name }}</span>
          </Transition>
          <!-- Tooltip when collapsed -->
          <div
            v-if="collapsed"
            class="absolute left-full ml-3 px-2 py-1 bg-slate-800 text-white text-xs rounded-lg whitespace-nowrap opacity-0 group-hover:opacity-100 pointer-events-none transition-opacity z-50 shadow-xl"
          >
            {{ item.name }}
          </div>
        </router-link>
      </template>
    </nav>

    <!-- Footer: user info + logout -->
    <div class="border-t border-slate-700/50 p-3 shrink-0">
      <div
        :class="[
          'flex items-center gap-3 px-2 py-2 rounded-xl hover:bg-slate-700/60 transition-colors',
          collapsed ? 'justify-center' : '',
        ]"
      >
        <div class="w-8 h-8 rounded-full bg-gradient-to-br from-indigo-400 to-purple-500 flex items-center justify-center shrink-0 text-white text-xs font-bold">
          {{ userInitials }}
        </div>
        <Transition name="label-fade">
          <div v-if="!collapsed" class="flex-1 overflow-hidden">
            <p class="text-white text-sm font-medium whitespace-nowrap">{{ user?.fullName || 'Admin' }}</p>
            <p class="text-slate-400 text-xs whitespace-nowrap truncate">{{ user?.email || '' }}</p>
          </div>
        </Transition>
        <Transition name="label-fade">
          <button
            v-if="!collapsed"
            @click="handleLogout"
            class="text-slate-400 hover:text-red-400 transition-colors shrink-0"
            title="Logout"
          >
            <LogOut class="w-4 h-4" />
          </button>
        </Transition>
      </div>

      <!-- Collapse toggle (desktop only) -->
      <button
        class="hidden lg:flex w-full items-center justify-center mt-2 p-2 rounded-xl text-slate-400 hover:text-white hover:bg-slate-700/60 transition-all"
        @click="emit('toggle')"
      >
        <ChevronLeft v-if="!collapsed" class="w-4 h-4" />
        <ChevronRight v-else class="w-4 h-4" />
      </button>
    </div>
  </aside>
</template>

<style scoped>
.fade-overlay-enter-active,
.fade-overlay-leave-active {
  transition: opacity 0.3s ease;
}
.fade-overlay-enter-from,
.fade-overlay-leave-to {
  opacity: 0;
}

.label-fade-enter-active,
.label-fade-leave-active {
  transition: opacity 0.2s ease, width 0.3s ease;
}
.label-fade-enter-from,
.label-fade-leave-to {
  opacity: 0;
}
</style>
