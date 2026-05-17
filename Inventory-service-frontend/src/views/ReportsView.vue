<script setup>
import { ref, onMounted } from 'vue'
import { BarChart3, Download, TrendingUp, Package, ShoppingCart, DollarSign, RefreshCw } from 'lucide-vue-next'
import PageHeader   from '@/components/ui/PageHeader.vue'
import StatCard     from '@/components/ui/StatCard.vue'
import StatusBadge  from '@/components/ui/StatusBadge.vue'
import LoadingState from '@/components/ui/LoadingState.vue'
import { reportService } from '@/services/inventory.service.js'

const activeReport = ref('stock')
const loading      = ref(false)
const error        = ref(null)

const reportTypes = [
  { key: 'stock',    label: 'Stock Report',     icon: Package      },
  { key: 'purchase', label: 'Purchase Report',  icon: ShoppingCart },
  { key: 'financial',label: 'Financial Report', icon: DollarSign   },
  { key: 'vendor',   label: 'Vendor Report',    icon: TrendingUp   },
]

// Report data
const stockReport    = ref(null)
const purchaseReport = ref(null)
const vendorReport   = ref(null)

const stats = ref([
  { title: 'Total Transactions', value: 0,    change: '',                  changeType: 'up', icon: BarChart3,  iconBg: 'from-indigo-500 to-indigo-600'  },
  { title: 'Stock Value',        value: '₹0', change: 'Current valuation', changeType: 'up', icon: TrendingUp, iconBg: 'from-emerald-500 to-emerald-600' },
  { title: 'Avg. Order Value',   value: '₹0', change: '',                  changeType: 'up', icon: DollarSign, iconBg: 'from-violet-500 to-violet-600'   },
  { title: 'Active Vendors',     value: 0,    change: '',                  changeType: 'up', icon: TrendingUp, iconBg: 'from-amber-500 to-amber-600'     },
])

function formatCurrency(n) {
  if (!n) return '₹0'
  if (n >= 10000000) return `₹${(n / 10000000).toFixed(1)}Cr`
  if (n >= 100000)   return `₹${(n / 100000).toFixed(1)}L`
  if (n >= 1000)     return `₹${(n / 1000).toFixed(1)}K`
  return `₹${Math.round(n)}`
}

function formatDate(d) {
  if (!d) return '—'
  return new Date(d).toLocaleDateString('en-IN', { day: '2-digit', month: 'short', year: 'numeric' })
}

async function loadReports() {
  loading.value = true
  error.value   = null
  try {
    const [stockRes, purchaseRes, vendorRes] = await Promise.all([
      reportService.stock(),
      reportService.purchaseOrders(),
      reportService.vendors(),
    ])

    if (stockRes?.success) {
      stockReport.value = stockRes.data
      stats.value[1].value = formatCurrency(stockRes.data?.summary?.totalValue)
    }
    if (purchaseRes?.success) {
      purchaseReport.value = purchaseRes.data
      const orders = purchaseRes.data?.data || []
      const total  = purchaseRes.data?.summary?.total || 0
      const value  = purchaseRes.data?.summary?.totalValue || 0
      stats.value[0].value = total
      stats.value[2].value = total > 0 ? formatCurrency(value / total) : '₹0'
    }
    if (vendorRes?.success) {
      vendorReport.value = vendorRes.data
      stats.value[3].value = vendorRes.data?.summary?.totalVendors || 0
    }
  } catch (err) {
    error.value = err.message || 'Failed to load reports'
  } finally {
    loading.value = false
  }
}

function exportReport() {
  // Build CSV from current report data
  let csv = ''
  let filename = 'report.csv'

  if (activeReport.value === 'stock' && stockReport.value?.data) {
    filename = 'stock-report.csv'
    const rows = stockReport.value.data
    csv = 'Item Code,Item Name,Category,Unit,Current Stock,Reorder Level,Unit Price,Total Value\n'
    csv += rows.map(r =>
      `"${r.itemCode}","${r.itemName}","${r.category || ''}","${r.unit}",${r.currentStock},${r.reorderLevel || ''},${r.unitPrice || ''},${r.totalValue || ''}`
    ).join('\n')
  } else if (activeReport.value === 'purchase' && purchaseReport.value?.data) {
    filename = 'purchase-orders-report.csv'
    const rows = purchaseReport.value.data
    csv = 'PO Number,Date,Vendor,Status,Total Amount\n'
    csv += rows.map(r =>
      `"${r.poNumber}","${formatDate(r.poDate)}","${r.vendorName}","${r.status}",${r.totalAmount || ''}`
    ).join('\n')
  } else if (activeReport.value === 'vendor' && vendorReport.value?.data) {
    filename = 'vendor-report.csv'
    const rows = vendorReport.value.data
    csv = 'Vendor Code,Vendor Name,Type,Total POs,Total Value,Pending Invoices\n'
    csv += rows.map(r =>
      `"${r.vendorCode}","${r.vendorName}","${r.vendorType}",${r.totalPOs},${r.totalPOValue || ''},${r.pendingInvoices}`
    ).join('\n')
  }

  if (!csv) return
  const blob = new Blob([csv], { type: 'text/csv' })
  const url  = URL.createObjectURL(blob)
  const a    = document.createElement('a')
  a.href     = url
  a.download = filename
  a.click()
  URL.revokeObjectURL(url)
}

onMounted(loadReports)
</script>

<template>
  <div class="space-y-6">
    <PageHeader
      title="Reports & Analytics"
      subtitle="Comprehensive insights into inventory, procurement, and financial performance"
      :icon="BarChart3"
      icon-bg="from-cyan-500 to-cyan-600"
    >
      <button @click="loadReports" class="p-2 text-slate-500 hover:text-cyan-600 hover:bg-cyan-50 rounded-xl transition-colors">
        <RefreshCw class="w-4 h-4" :class="{ 'animate-spin': loading }" />
      </button>
      <button
        @click="exportReport"
        class="flex items-center gap-2 px-4 py-2 bg-gradient-to-r from-cyan-600 to-cyan-500 text-white rounded-xl text-sm font-medium hover:from-cyan-700 hover:to-cyan-600 transition-all shadow-lg shadow-cyan-200"
      >
        <Download class="w-4 h-4" /> Export CSV
      </button>
    </PageHeader>

    <div class="grid grid-cols-2 lg:grid-cols-4 gap-4">
      <StatCard v-for="(s, i) in stats" :key="i" v-bind="s" />
    </div>

    <!-- Report type tabs -->
    <div class="flex gap-2 flex-wrap">
      <button
        v-for="rt in reportTypes"
        :key="rt.key"
        :class="[
          'flex items-center gap-2 px-4 py-2 rounded-xl text-sm font-medium transition-all',
          activeReport === rt.key
            ? 'bg-gradient-to-r from-indigo-600 to-indigo-500 text-white shadow-lg shadow-indigo-200'
            : 'bg-white text-slate-600 border border-slate-200 hover:border-indigo-300 hover:text-indigo-600',
        ]"
        @click="activeReport = rt.key"
      >
        <component :is="rt.icon" class="w-4 h-4" />
        {{ rt.label }}
      </button>
    </div>

    <LoadingState :loading="loading" :error="error" label="Loading reports..." @retry="loadReports" />

    <template v-if="!loading && !error">
      <!-- Stock Report -->
      <div v-if="activeReport === 'stock'" class="bg-white rounded-2xl shadow-sm border border-slate-100 overflow-hidden">
        <div class="px-5 py-4 border-b border-slate-100 flex items-center justify-between">
          <div>
            <h3 class="font-semibold text-slate-800">Stock Report</h3>
            <p class="text-xs text-slate-500 mt-0.5">
              {{ stockReport?.data?.length || 0 }} items —
              Total value: {{ formatCurrency(stockReport?.summary?.totalValue) }}
            </p>
          </div>
        </div>
        <div class="overflow-x-auto">
          <table class="w-full text-sm">
            <thead>
              <tr class="bg-slate-50 border-b border-slate-100">
                <th class="px-5 py-3 text-left text-xs font-semibold text-slate-500 uppercase tracking-wider">Item Code</th>
                <th class="px-5 py-3 text-left text-xs font-semibold text-slate-500 uppercase tracking-wider">Item Name</th>
                <th class="px-5 py-3 text-left text-xs font-semibold text-slate-500 uppercase tracking-wider">Category</th>
                <th class="px-5 py-3 text-left text-xs font-semibold text-slate-500 uppercase tracking-wider">Unit</th>
                <th class="px-5 py-3 text-left text-xs font-semibold text-slate-500 uppercase tracking-wider">Stock</th>
                <th class="px-5 py-3 text-left text-xs font-semibold text-slate-500 uppercase tracking-wider">Reorder</th>
                <th class="px-5 py-3 text-left text-xs font-semibold text-slate-500 uppercase tracking-wider">Value</th>
                <th class="px-5 py-3 text-left text-xs font-semibold text-slate-500 uppercase tracking-wider">Status</th>
              </tr>
            </thead>
            <tbody>
              <tr v-if="!stockReport?.data?.length">
                <td colspan="8" class="px-5 py-10 text-center text-slate-400">No stock data available</td>
              </tr>
              <tr
                v-for="item in stockReport?.data"
                :key="item.itemCode"
                class="border-b border-slate-50 hover:bg-indigo-50/30 transition-colors"
              >
                <td class="px-5 py-3.5 font-mono text-xs text-slate-600">{{ item.itemCode }}</td>
                <td class="px-5 py-3.5 font-medium text-slate-800">{{ item.itemName }}</td>
                <td class="px-5 py-3.5 text-slate-600">{{ item.category || '—' }}</td>
                <td class="px-5 py-3.5 text-slate-600">{{ item.unit }}</td>
                <td class="px-5 py-3.5">
                  <span :class="['font-semibold', item.isLowStock ? 'text-red-600' : 'text-emerald-700']">
                    {{ item.currentStock }}
                  </span>
                </td>
                <td class="px-5 py-3.5 text-slate-600">{{ item.reorderLevel || '—' }}</td>
                <td class="px-5 py-3.5 font-semibold text-indigo-600">{{ formatCurrency(item.totalValue) }}</td>
                <td class="px-5 py-3.5">
                  <StatusBadge :status="item.isLowStock ? 'low' : 'active'" />
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>

      <!-- Purchase Orders Report -->
      <div v-if="activeReport === 'purchase'" class="bg-white rounded-2xl shadow-sm border border-slate-100 overflow-hidden">
        <div class="px-5 py-4 border-b border-slate-100">
          <h3 class="font-semibold text-slate-800">Purchase Orders Report</h3>
          <p class="text-xs text-slate-500 mt-0.5">
            {{ purchaseReport?.summary?.total || 0 }} orders —
            Total: {{ formatCurrency(purchaseReport?.summary?.totalValue) }}
          </p>
        </div>
        <div class="overflow-x-auto">
          <table class="w-full text-sm">
            <thead>
              <tr class="bg-slate-50 border-b border-slate-100">
                <th class="px-5 py-3 text-left text-xs font-semibold text-slate-500 uppercase tracking-wider">PO Number</th>
                <th class="px-5 py-3 text-left text-xs font-semibold text-slate-500 uppercase tracking-wider">Date</th>
                <th class="px-5 py-3 text-left text-xs font-semibold text-slate-500 uppercase tracking-wider">Vendor</th>
                <th class="px-5 py-3 text-left text-xs font-semibold text-slate-500 uppercase tracking-wider">Items</th>
                <th class="px-5 py-3 text-left text-xs font-semibold text-slate-500 uppercase tracking-wider">Amount</th>
                <th class="px-5 py-3 text-left text-xs font-semibold text-slate-500 uppercase tracking-wider">Status</th>
              </tr>
            </thead>
            <tbody>
              <tr v-if="!purchaseReport?.data?.length">
                <td colspan="6" class="px-5 py-10 text-center text-slate-400">No purchase order data available</td>
              </tr>
              <tr
                v-for="po in purchaseReport?.data"
                :key="po.poNumber"
                class="border-b border-slate-50 hover:bg-indigo-50/30 transition-colors"
              >
                <td class="px-5 py-3.5 font-medium text-indigo-600">{{ po.poNumber }}</td>
                <td class="px-5 py-3.5 text-slate-600">{{ formatDate(po.poDate) }}</td>
                <td class="px-5 py-3.5 text-slate-700">{{ po.vendorName }}</td>
                <td class="px-5 py-3.5 text-slate-600">{{ po.itemCount }}</td>
                <td class="px-5 py-3.5 font-semibold text-slate-800">{{ formatCurrency(po.totalAmount) }}</td>
                <td class="px-5 py-3.5"><StatusBadge :status="po.status?.toLowerCase()" /></td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>

      <!-- Vendor Report -->
      <div v-if="activeReport === 'vendor'" class="bg-white rounded-2xl shadow-sm border border-slate-100 overflow-hidden">
        <div class="px-5 py-4 border-b border-slate-100">
          <h3 class="font-semibold text-slate-800">Vendor Performance Report</h3>
          <p class="text-xs text-slate-500 mt-0.5">{{ vendorReport?.summary?.totalVendors || 0 }} active vendors</p>
        </div>
        <div class="overflow-x-auto">
          <table class="w-full text-sm">
            <thead>
              <tr class="bg-slate-50 border-b border-slate-100">
                <th class="px-5 py-3 text-left text-xs font-semibold text-slate-500 uppercase tracking-wider">Vendor</th>
                <th class="px-5 py-3 text-left text-xs font-semibold text-slate-500 uppercase tracking-wider">Type</th>
                <th class="px-5 py-3 text-left text-xs font-semibold text-slate-500 uppercase tracking-wider">Total POs</th>
                <th class="px-5 py-3 text-left text-xs font-semibold text-slate-500 uppercase tracking-wider">PO Value</th>
                <th class="px-5 py-3 text-left text-xs font-semibold text-slate-500 uppercase tracking-wider">Pending Invoices</th>
                <th class="px-5 py-3 text-left text-xs font-semibold text-slate-500 uppercase tracking-wider">Pending Amount</th>
              </tr>
            </thead>
            <tbody>
              <tr v-if="!vendorReport?.data?.length">
                <td colspan="6" class="px-5 py-10 text-center text-slate-400">No vendor data available</td>
              </tr>
              <tr
                v-for="v in vendorReport?.data"
                :key="v.vendorCode"
                class="border-b border-slate-50 hover:bg-indigo-50/30 transition-colors"
              >
                <td class="px-5 py-3.5">
                  <p class="font-medium text-slate-800">{{ v.vendorName }}</p>
                  <p class="text-xs text-slate-400">{{ v.vendorCode }}</p>
                </td>
                <td class="px-5 py-3.5"><span class="px-2 py-0.5 bg-slate-100 text-slate-600 rounded-full text-xs">{{ v.vendorType }}</span></td>
                <td class="px-5 py-3.5 font-semibold text-slate-800">{{ v.totalPOs }}</td>
                <td class="px-5 py-3.5 font-semibold text-indigo-600">{{ formatCurrency(v.totalPOValue) }}</td>
                <td class="px-5 py-3.5 text-slate-700">{{ v.pendingInvoices }}</td>
                <td class="px-5 py-3.5 font-semibold text-amber-600">{{ formatCurrency(v.pendingAmount) }}</td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>

      <!-- Financial Report placeholder -->
      <div v-if="activeReport === 'financial'" class="bg-white rounded-2xl p-10 shadow-sm border border-slate-100 text-center">
        <DollarSign class="w-12 h-12 mx-auto mb-3 text-slate-300" />
        <p class="text-slate-500 font-medium">Financial Report</p>
        <p class="text-sm text-slate-400 mt-1">View the Budget and Invoice modules for detailed financial data.</p>
      </div>
    </template>
  </div>
</template>
