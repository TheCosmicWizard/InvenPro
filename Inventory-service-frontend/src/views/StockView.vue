<script setup>
import { ref, computed, onMounted } from 'vue'
import {
  Boxes, Plus, AlertTriangle, TrendingUp, ArrowUpCircle, ArrowDownCircle, RefreshCw,
} from 'lucide-vue-next'
import PageHeader    from '@/components/ui/PageHeader.vue'
import DataTable     from '@/components/ui/DataTable.vue'
import StatusBadge   from '@/components/ui/StatusBadge.vue'
import StatCard      from '@/components/ui/StatCard.vue'
import AppModal      from '@/components/ui/AppModal.vue'
import LoadingState  from '@/components/ui/LoadingState.vue'
import PaginationBar from '@/components/ui/PaginationBar.vue'
import { stockService, inventoryService } from '@/services/inventory.service.js'
import { usePaginatedApi } from '@/composables/useApi.js'
import { useApi } from '@/composables/useApi.js'

const { items: stockEntries, loading, error, pagination, fetch, nextPage, prevPage } =
  usePaginatedApi(stockService.list)

const { loading: adjusting, call: callAdjust } = useApi()

const showModal  = ref(false)
const saveError  = ref('')
const activeTab  = ref('all')
const allItems   = ref([])  // for item picker in modal

const stats = ref([
  { title: 'Total Stock Value', value: '₹0',  change: 'Current valuation', changeType: 'up',   icon: Boxes,         iconBg: 'from-indigo-500 to-indigo-600'  },
  { title: 'Items In Stock',    value: 0,      change: '',                  changeType: 'up',   icon: TrendingUp,    iconBg: 'from-emerald-500 to-emerald-600' },
  { title: 'Low Stock Items',   value: 0,      change: 'Needs reorder',     changeType: 'down', icon: AlertTriangle, iconBg: 'from-red-500 to-red-600'         },
  { title: 'Out of Stock',      value: 0,      change: 'Critical items',    changeType: 'down', icon: AlertTriangle, iconBg: 'from-amber-500 to-amber-600'     },
])

const form = ref({ itemId: '', transactionType: 'ADD', quantity: '', remarks: '', location: '' })

const columns = [
  { key: 'itemCode',          label: 'Item Code',   sortable: true  },
  { key: 'itemName',          label: 'Item Name',   sortable: true  },
  { key: 'location',          label: 'Location'                     },
  { key: 'currentQuantity',   label: 'Current Qty', sortable: true  },
  { key: 'reservedQuantity',  label: 'Reserved',    sortable: true  },
  { key: 'availableQuantity', label: 'Available',   sortable: true  },
  { key: 'isLowStock',        label: 'Stock Level'                  },
  { key: 'status',            label: 'Status',      sortable: true  },
]

const filteredRows = computed(() => {
  if (activeTab.value === 'all')      return stockEntries.value
  if (activeTab.value === 'low')      return stockEntries.value.filter(r => r.isLowStock && r.currentQuantity > 0)
  if (activeTab.value === 'critical') return stockEntries.value.filter(r => r.currentQuantity === 0)
  if (activeTab.value === 'healthy')  return stockEntries.value.filter(r => !r.isLowStock && r.currentQuantity > 0)
  return stockEntries.value
})

function formatCurrency(n) {
  if (!n) return '₹0'
  if (n >= 100000) return `₹${(n / 100000).toFixed(1)}L`
  if (n >= 1000)   return `₹${(n / 1000).toFixed(1)}K`
  return `₹${Math.round(n)}`
}

async function loadData() {
  await fetch()
  // Compute stats from loaded data
  const entries = stockEntries.value
  const totalValue = entries.reduce((sum, e) => sum + (e.currentQuantity || 0) * (e.unitPrice || 0), 0)
  const inStock    = entries.filter(e => e.currentQuantity > 0).length
  const lowStock   = entries.filter(e => e.isLowStock && e.currentQuantity > 0).length
  const outOfStock = entries.filter(e => e.currentQuantity === 0).length

  stats.value[0].value  = formatCurrency(totalValue)
  stats.value[1].value  = inStock
  stats.value[1].change = `${inStock} items with stock`
  stats.value[2].value  = lowStock
  stats.value[3].value  = outOfStock
}

async function loadItemsForModal() {
  try {
    const res = await inventoryService.list({ pageSize: 200, active: true })
    if (res?.success) allItems.value = res.data || []
  } catch {}
}

function openAdjustModal() {
  form.value  = { itemId: '', transactionType: 'ADD', quantity: '', remarks: '', location: '' }
  saveError.value = ''
  showModal.value = true
  if (allItems.value.length === 0) loadItemsForModal()
}

async function saveAdjustment() {
  if (!form.value.itemId)   { saveError.value = 'Please select an item'; return }
  if (!form.value.quantity) { saveError.value = 'Quantity is required'; return }
  if (Number(form.value.quantity) <= 0) { saveError.value = 'Quantity must be greater than 0'; return }

  saveError.value = ''
  try {
    await callAdjust(stockService.adjust, form.value.itemId, {
      transactionType: form.value.transactionType,
      quantity:        Number(form.value.quantity),
      remarks:         form.value.remarks,
    })
    showModal.value = false
    await loadData()
  } catch (err) {
    saveError.value = err.message || 'Failed to adjust stock'
  }
}

const stockLevelColor = (isLowStock, qty) => {
  if (qty === 0)    return 'bg-red-600'
  if (isLowStock)   return 'bg-amber-500'
  return 'bg-emerald-500'
}

onMounted(loadData)
</script>

<template>
  <div class="space-y-6">
    <PageHeader
      title="Stock Management"
      subtitle="Monitor and manage inventory stock levels"
      :icon="Boxes"
      icon-bg="from-violet-500 to-violet-600"
    >
      <button @click="loadData" class="p-2 text-slate-500 hover:text-violet-600 hover:bg-violet-50 rounded-xl transition-colors">
        <RefreshCw class="w-4 h-4" :class="{ 'animate-spin': loading }" />
      </button>
      <button
        @click="openAdjustModal"
        class="flex items-center gap-2 px-4 py-2 bg-gradient-to-r from-indigo-600 to-indigo-500 text-white rounded-xl text-sm font-medium hover:from-indigo-700 hover:to-indigo-600 transition-all shadow-lg shadow-indigo-200"
      >
        <Plus class="w-4 h-4" /> Stock Adjustment
      </button>
    </PageHeader>

    <div class="grid grid-cols-2 lg:grid-cols-4 gap-4">
      <StatCard v-for="(s, i) in stats" :key="i" v-bind="s" />
    </div>

    <!-- Tabs -->
    <div class="flex gap-1 bg-slate-100 p-1 rounded-xl w-fit">
      <button
        v-for="tab in [
          { key: 'all',      label: 'All Items'    },
          { key: 'low',      label: 'Low Stock'    },
          { key: 'critical', label: 'Out of Stock' },
          { key: 'healthy',  label: 'Healthy'      },
        ]"
        :key="tab.key"
        :class="[
          'px-4 py-1.5 rounded-lg text-sm font-medium transition-all',
          activeTab === tab.key ? 'bg-white text-slate-800 shadow-sm' : 'text-slate-500 hover:text-slate-700',
        ]"
        @click="activeTab = tab.key"
      >
        {{ tab.label }}
      </button>
    </div>

    <LoadingState :loading="loading" :error="error" label="Loading stock data..." @retry="loadData" />

    <DataTable v-if="!loading && !error" :columns="columns" :rows="filteredRows" :page-size="pagination.pageSize">
      <template #header>
        <h3 class="font-semibold text-slate-800">
          Stock Levels
          <span class="text-slate-400 font-normal text-sm ml-1">({{ filteredRows.length }} entries)</span>
        </h3>
      </template>

      <template #cell-currentQuantity="{ value }">
        <span class="font-semibold text-slate-800">{{ value }}</span>
      </template>

      <template #cell-availableQuantity="{ value }">
        <span class="font-semibold text-emerald-700">{{ value }}</span>
      </template>

      <template #cell-isLowStock="{ value, row }">
        <div class="flex items-center gap-2 w-28">
          <div class="flex-1 h-2 bg-slate-100 rounded-full overflow-hidden">
            <div
              :class="['h-full rounded-full transition-all', stockLevelColor(value, row.currentQuantity)]"
              :style="{ width: row.currentQuantity === 0 ? '100%' : value ? '25%' : '80%' }"
            />
          </div>
          <span class="text-xs font-semibold text-slate-600 w-16 text-right">
            {{ row.currentQuantity === 0 ? 'Empty' : value ? 'Low' : 'OK' }}
          </span>
        </div>
      </template>

      <template #cell-status="{ value }">
        <StatusBadge :status="value?.toLowerCase()" />
      </template>
    </DataTable>

    <PaginationBar :pagination="pagination" :loading="loading" @prev="prevPage" @next="nextPage" />

    <!-- Stock Adjustment Modal -->
    <AppModal :show="showModal" title="Stock Adjustment" @close="showModal = false">
      <div v-if="saveError" class="mb-4 p-3 bg-red-50 border border-red-200 rounded-xl text-sm text-red-700">
        {{ saveError }}
      </div>
      <div class="space-y-4">
        <div>
          <label class="block text-sm font-medium text-slate-700 mb-1.5">Select Item *</label>
          <select
            v-model="form.itemId"
            class="w-full px-3 py-2.5 border border-slate-200 rounded-xl text-sm focus:outline-none focus:border-indigo-400 bg-white transition-all"
          >
            <option value="">Choose an inventory item</option>
            <option v-for="item in allItems" :key="item.id" :value="item.id">
              {{ item.itemCode }} — {{ item.name }}
            </option>
          </select>
        </div>

        <div>
          <label class="block text-sm font-medium text-slate-700 mb-1.5">Adjustment Type *</label>
          <div class="grid grid-cols-3 gap-3">
            <label
              v-for="opt in [
                { value: 'ADD',      label: 'Stock In',  icon: ArrowUpCircle,   active: 'border-emerald-400 bg-emerald-50', text: 'text-emerald-700', iconColor: 'text-emerald-600' },
                { value: 'SUBTRACT', label: 'Stock Out', icon: ArrowDownCircle, active: 'border-red-400 bg-red-50',         text: 'text-red-700',     iconColor: 'text-red-600'     },
                { value: 'SET',      label: 'Set Qty',   icon: Boxes,           active: 'border-indigo-400 bg-indigo-50',   text: 'text-indigo-700',  iconColor: 'text-indigo-600'  },
              ]"
              :key="opt.value"
              :class="[
                'flex items-center gap-2 p-3 border-2 rounded-xl cursor-pointer transition-all',
                form.transactionType === opt.value ? opt.active : 'border-slate-200 hover:border-slate-300',
              ]"
            >
              <input type="radio" v-model="form.transactionType" :value="opt.value" class="hidden" />
              <component :is="opt.icon" :class="['w-4 h-4', form.transactionType === opt.value ? opt.iconColor : 'text-slate-400']" />
              <span :class="['text-sm font-medium', form.transactionType === opt.value ? opt.text : 'text-slate-600']">
                {{ opt.label }}
              </span>
            </label>
          </div>
        </div>

        <div class="grid grid-cols-2 gap-4">
          <div>
            <label class="block text-sm font-medium text-slate-700 mb-1.5">Quantity *</label>
            <input
              v-model="form.quantity"
              type="number"
              min="1"
              placeholder="Enter quantity"
              class="w-full px-3 py-2.5 border border-slate-200 rounded-xl text-sm focus:outline-none focus:border-indigo-400 focus:ring-2 focus:ring-indigo-100 transition-all"
            />
          </div>
          <div>
            <label class="block text-sm font-medium text-slate-700 mb-1.5">Location</label>
            <input
              v-model="form.location"
              type="text"
              placeholder="e.g. WH-A"
              class="w-full px-3 py-2.5 border border-slate-200 rounded-xl text-sm focus:outline-none focus:border-indigo-400 focus:ring-2 focus:ring-indigo-100 transition-all"
            />
          </div>
        </div>

        <div>
          <label class="block text-sm font-medium text-slate-700 mb-1.5">Reason / Notes</label>
          <textarea
            v-model="form.remarks"
            rows="3"
            placeholder="Enter reason for adjustment..."
            class="w-full px-3 py-2.5 border border-slate-200 rounded-xl text-sm focus:outline-none focus:border-indigo-400 focus:ring-2 focus:ring-indigo-100 transition-all resize-none"
          />
        </div>
      </div>
      <template #footer>
        <button @click="showModal = false" class="px-4 py-2 text-sm font-medium text-slate-700 bg-slate-100 rounded-xl hover:bg-slate-200 transition-colors">
          Cancel
        </button>
        <button
          @click="saveAdjustment"
          :disabled="adjusting"
          class="px-5 py-2 text-sm font-medium text-white bg-gradient-to-r from-indigo-600 to-indigo-500 rounded-xl hover:from-indigo-700 hover:to-indigo-600 transition-all shadow-lg shadow-indigo-200 disabled:opacity-60 flex items-center gap-2"
        >
          <svg v-if="adjusting" class="w-4 h-4 animate-spin" fill="none" viewBox="0 0 24 24">
            <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"/>
            <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8v8z"/>
          </svg>
          Save Adjustment
        </button>
      </template>
    </AppModal>
  </div>
</template>
