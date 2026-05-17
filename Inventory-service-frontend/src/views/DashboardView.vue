<script setup>
import { ref, onMounted } from 'vue'
import {
  Package, Boxes, Users, ShoppingCart,
  AlertTriangle, ArrowUpRight, BarChart3, Activity, Clock,
  CheckCircle2, DollarSign, FileText, Bell,
} from 'lucide-vue-next'
import StatCard    from '@/components/ui/StatCard.vue'
import StatusBadge from '@/components/ui/StatusBadge.vue'
import LoadingState from '@/components/ui/LoadingState.vue'
import { dashboardService } from '@/services/inventory.service.js'

const loaded  = ref(false)
const loading = ref(true)
const error   = ref(null)

const stats              = ref([])
const lowStockItems      = ref([])
const recentTransactions = ref([])
const monthlyTrend       = ref([])
const categoryStock      = ref([])

async function loadDashboard() {
  loading.value = true
  error.value   = null
  try {
    const [statsRes, lowStockRes, txRes, trendRes, catRes] = await Promise.all([
      dashboardService.stats(),
      dashboardService.lowStockAlerts(),
      dashboardService.recentTransactions(6),
      dashboardService.monthlyTrend(12),
      dashboardService.categoryStock(),
    ])

    if (statsRes?.success) {
      const d = statsRes.data
      stats.value = [
        { title: 'Total Items',      value: d.inventory?.totalItems    ?? 0, change: 'Inventory master',                                                    changeType: 'up',      icon: Package,       iconBg: 'from-indigo-500 to-indigo-600'  },
        { title: 'Stock Value',      value: `₹${formatNum(d.inventory?.totalValue)}`, change: 'Current valuation',                                          changeType: 'up',      icon: DollarSign,    iconBg: 'from-emerald-500 to-emerald-600' },
        { title: 'Active Vendors',   value: d.vendors?.total           ?? 0, change: 'Registered vendors',                                                  changeType: 'up',      icon: Users,         iconBg: 'from-violet-500 to-violet-600'   },
        { title: 'Pending Orders',   value: d.procurement?.pendingPOs  ?? 0, change: 'Awaiting approval',                                                   changeType: 'neutral', icon: ShoppingCart,  iconBg: 'from-amber-500 to-amber-600'     },
        { title: 'Low Stock Items',  value: d.inventory?.lowStockItems ?? 0, change: 'Needs attention', changeType: (d.inventory?.lowStockItems > 0) ? 'down' : 'up', icon: AlertTriangle, iconBg: 'from-red-500 to-red-600'          },
        { title: 'Pending Invoices', value: d.procurement?.pendingInvoices ?? 0, change: `₹${formatNum(d.procurement?.pendingPayments)} outstanding`,       changeType: 'neutral', icon: FileText,      iconBg: 'from-pink-500 to-pink-600'       },
        { title: 'Categories',       value: d.inventory?.totalCategories ?? 0, change: 'Item categories',                                                   changeType: 'up',      icon: BarChart3,     iconBg: 'from-cyan-500 to-cyan-600'       },
        { title: 'Pending Bills',    value: d.procurement?.pendingBills ?? 0, change: 'Unpaid bills',                                                       changeType: 'neutral', icon: FileText,      iconBg: 'from-slate-500 to-slate-600'     },
      ]
    }

    if (lowStockRes?.success)  lowStockItems.value      = lowStockRes.data  || []
    if (txRes?.success)        recentTransactions.value = txRes.data        || []
    if (trendRes?.success)     monthlyTrend.value       = trendRes.data     || []
    if (catRes?.success)       categoryStock.value      = catRes.data       || []

    // Small delay so CSS transitions play after mount
    setTimeout(() => (loaded.value = true), 100)
  } catch (err) {
    error.value = err.message || 'Failed to load dashboard'
  } finally {
    loading.value = false
  }
}

function formatNum(n) {
  if (!n) return '0'
  if (n >= 100000) return (n / 100000).toFixed(1) + 'L'
  if (n >= 1000)   return (n / 1000).toFixed(1) + 'K'
  return String(Math.round(n))
}

const txTypeColor = (type) => ({
  INWARD:     'text-emerald-600 bg-emerald-50',
  OUTWARD:    'text-red-600 bg-red-50',
  ADJUSTMENT: 'text-amber-600 bg-amber-50',
  TRANSFER:   'text-indigo-600 bg-indigo-50',
}[type] || 'text-slate-600 bg-slate-50')

const modules = [
  { name: 'Inventory Master',  icon: Package,      route: '/inventory',      color: 'from-indigo-500 to-indigo-600'  },
  { name: 'Stock Management',  icon: Boxes,        route: '/stock',          color: 'from-violet-500 to-violet-600'  },
  { name: 'Vendor Management', icon: Users,        route: '/vendors',        color: 'from-emerald-500 to-emerald-600'},
  { name: 'Purchase Orders',   icon: ShoppingCart, route: '/purchase-orders',color: 'from-amber-500 to-amber-600'    },
  { name: 'Reports',           icon: BarChart3,    route: '/reports',        color: 'from-cyan-500 to-cyan-600'      },
  { name: 'Notifications',     icon: Bell,         route: '/notifications',  color: 'from-pink-500 to-pink-600'      },
]

const maxTrend    = (arr) => Math.max(...arr.map(b => b.total || 1), 1)
const maxCategory = (arr) => Math.max(...arr.map(c => c.itemCount || 1), 1)

onMounted(loadDashboard)
</script>

<template>
  <div class="space-y-6">
    <!-- Loading / Error -->
    <div v-if="loading" class="flex items-center justify-center py-20">
      <svg class="w-8 h-8 text-indigo-500 animate-spin" fill="none" viewBox="0 0 24 24">
        <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"/>
        <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8v8z"/>
      </svg>
      <span class="ml-3 text-slate-500">Loading dashboard...</span>
    </div>

    <div v-else-if="error" class="bg-red-50 border border-red-200 rounded-2xl p-6 text-center">
      <p class="text-red-700 font-medium">{{ error }}</p>
      <button @click="loadDashboard" class="mt-3 px-4 py-2 bg-red-600 text-white rounded-xl text-sm hover:bg-red-700 transition-colors">
        Retry
      </button>
    </div>

    <template v-else>
      <!-- Welcome banner -->
      <div class="bg-gradient-to-r from-indigo-600 via-indigo-700 to-purple-700 rounded-2xl p-6 text-white shadow-xl relative overflow-hidden">
        <div class="absolute inset-0 opacity-10">
          <div class="absolute top-0 right-0 w-64 h-64 rounded-full bg-white -translate-y-1/2 translate-x-1/4" />
          <div class="absolute bottom-0 left-1/3 w-48 h-48 rounded-full bg-white translate-y-1/2" />
        </div>
        <div class="relative flex items-center justify-between">
          <div>
            <p class="text-indigo-200 text-sm font-medium mb-1">Welcome back 👋</p>
            <h2 class="text-2xl font-bold mb-1">EduPlus Inventory Dashboard</h2>
            <p class="text-indigo-200 text-sm">Live data from MySQL database</p>
          </div>
          <div class="hidden md:flex items-center gap-4">
            <div class="text-center">
              <p class="text-3xl font-bold">{{ stats[4]?.value ?? 0 }}</p>
              <p class="text-indigo-200 text-xs">Low Stock Alerts</p>
            </div>
            <div class="w-px h-12 bg-indigo-500" />
            <div class="text-center">
              <p class="text-3xl font-bold">{{ stats[3]?.value ?? 0 }}</p>
              <p class="text-indigo-200 text-xs">Pending Orders</p>
            </div>
            <div class="w-px h-12 bg-indigo-500" />
            <div class="text-center">
              <p class="text-3xl font-bold">{{ stats[0]?.value ?? 0 }}</p>
              <p class="text-indigo-200 text-xs">Total Items</p>
            </div>
          </div>
        </div>
      </div>

      <!-- Stats grid -->
      <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        <StatCard
          v-for="(stat, i) in stats"
          :key="i"
          v-bind="stat"
          :style="{ animationDelay: `${i * 50}ms` }"
          class="animate-fade-in"
        />
      </div>

      <!-- Quick access modules -->
      <div>
        <h2 class="text-lg font-semibold text-slate-800 mb-4">Quick Access</h2>
        <div class="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-6 gap-3">
          <router-link
            v-for="mod in modules"
            :key="mod.route"
            :to="mod.route"
            class="bg-white rounded-2xl p-4 shadow-sm border border-slate-100 flex flex-col items-center gap-3 text-center group hover:shadow-md transition-shadow"
          >
            <div :class="['w-12 h-12 rounded-2xl bg-gradient-to-br flex items-center justify-center shadow-md group-hover:scale-110 transition-transform duration-300', mod.color]">
              <component :is="mod.icon" class="w-6 h-6 text-white" />
            </div>
            <p class="text-sm font-semibold text-slate-700 leading-tight">{{ mod.name }}</p>
          </router-link>
        </div>
      </div>

      <!-- Charts + Transactions -->
      <div class="grid grid-cols-1 lg:grid-cols-3 gap-6">
        <!-- Monthly trend chart -->
        <div class="lg:col-span-2 bg-white rounded-2xl p-5 shadow-sm border border-slate-100">
          <div class="mb-5">
            <h3 class="font-semibold text-slate-800">Monthly Purchase Trend</h3>
            <p class="text-xs text-slate-500 mt-0.5">Purchase order values by month</p>
          </div>
          <div v-if="monthlyTrend.length" class="flex items-end gap-2 h-40">
            <div v-for="(bar, i) in monthlyTrend" :key="i" class="flex-1 flex flex-col items-center gap-1">
              <div class="w-full flex flex-col items-center">
                <div
                  class="w-full rounded-t-md bg-indigo-500 transition-all duration-700 ease-out"
                  :style="{
                    height: loaded ? `${Math.min((bar.total / maxTrend(monthlyTrend)) * 120, 120)}px` : '0px',
                    transitionDelay: `${i * 40}ms`,
                  }"
                />
              </div>
              <span class="text-xs text-slate-400">{{ bar.label?.slice(-5) }}</span>
            </div>
          </div>
          <div v-else class="flex items-center justify-center h-40 text-slate-400 text-sm">
            No purchase data yet. Create purchase orders to see trends.
          </div>
        </div>

        <!-- Category stock -->
        <div class="bg-white rounded-2xl p-5 shadow-sm border border-slate-100">
          <h3 class="font-semibold text-slate-800 mb-1">Stock by Category</h3>
          <p class="text-xs text-slate-500 mb-5">Distribution across categories</p>
          <div v-if="categoryStock.length" class="space-y-3">
            <div v-for="cat in categoryStock.slice(0, 5)" :key="cat.categoryId">
              <div class="flex items-center justify-between mb-1">
                <span class="text-sm text-slate-700 font-medium truncate">{{ cat.categoryName }}</span>
                <span class="text-xs text-slate-500 ml-2 shrink-0">{{ cat.itemCount }} items</span>
              </div>
              <div class="h-2 bg-slate-100 rounded-full overflow-hidden">
                <div
                  class="h-full rounded-full bg-indigo-500 transition-all duration-1000 ease-out"
                  :style="{
                    width: loaded ? `${Math.min((cat.itemCount / maxCategory(categoryStock)) * 100, 100)}%` : '0%',
                  }"
                />
              </div>
            </div>
          </div>
          <div v-else class="text-center text-slate-400 text-sm py-8">
            No categories yet. Add inventory items to see distribution.
          </div>
        </div>
      </div>

      <!-- Recent Transactions + Low Stock -->
      <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <!-- Recent transactions -->
        <div class="bg-white rounded-2xl shadow-sm border border-slate-100 overflow-hidden">
          <div class="flex items-center justify-between px-5 py-4 border-b border-slate-100">
            <h3 class="font-semibold text-slate-800">Recent Stock Transactions</h3>
            <Activity class="w-4 h-4 text-slate-400" />
          </div>
          <div v-if="recentTransactions.length" class="divide-y divide-slate-50">
            <div v-for="tx in recentTransactions" :key="tx.id" class="px-5 py-3 flex items-center gap-3">
              <span :class="['px-2 py-0.5 rounded-lg text-xs font-semibold', txTypeColor(tx.transactionType)]">
                {{ tx.transactionType }}
              </span>
              <div class="flex-1 min-w-0">
                <p class="text-sm text-slate-700 truncate">{{ tx.itemName || tx.itemCode }}</p>
                <p class="text-xs text-slate-400 flex items-center gap-1">
                  <Clock class="w-3 h-3" />
                  {{ tx.referenceNumber || 'Manual' }}
                </p>
              </div>
              <span class="text-sm font-semibold text-slate-800">{{ tx.quantity }}</span>
            </div>
          </div>
          <div v-else class="px-5 py-10 text-center text-slate-400 text-sm">
            No transactions yet. Adjust stock to see activity here.
          </div>
        </div>

        <!-- Low stock alerts -->
        <div class="bg-white rounded-2xl shadow-sm border border-slate-100 overflow-hidden">
          <div class="flex items-center justify-between px-5 py-4 border-b border-slate-100">
            <div class="flex items-center gap-2">
              <div class="w-7 h-7 rounded-lg bg-red-100 flex items-center justify-center">
                <AlertTriangle class="w-4 h-4 text-red-600" />
              </div>
              <h3 class="font-semibold text-slate-800">Low Stock Alerts</h3>
            </div>
            <router-link to="/stock" class="text-xs text-indigo-600 font-medium hover:underline flex items-center gap-1">
              Manage <ArrowUpRight class="w-3 h-3" />
            </router-link>
          </div>
          <div v-if="lowStockItems.length" class="divide-y divide-slate-50">
            <div v-for="item in lowStockItems.slice(0, 6)" :key="item.itemId" class="px-5 py-3 flex items-center gap-3">
              <div class="flex-1 min-w-0">
                <p class="text-sm font-medium text-slate-800 truncate">{{ item.itemName }}</p>
                <p class="text-xs text-slate-500">{{ item.itemCode }}</p>
              </div>
              <div class="text-right">
                <p class="text-sm font-bold text-red-600">{{ item.currentStock }} {{ item.unit }}</p>
                <p class="text-xs text-slate-400">Min: {{ item.reorderLevel }}</p>
              </div>
            </div>
          </div>
          <div v-else class="px-5 py-10 text-center">
            <CheckCircle2 class="w-8 h-8 text-emerald-400 mx-auto mb-2" />
            <p class="text-sm text-slate-500">All stock levels are healthy!</p>
          </div>
        </div>
      </div>
    </template>
  </div>
</template>
