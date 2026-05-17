<script setup>
import { ref, onMounted } from 'vue'
import { Package, Plus, Search, RefreshCw } from 'lucide-vue-next'
import PageHeader    from '@/components/ui/PageHeader.vue'
import DataTable     from '@/components/ui/DataTable.vue'
import StatusBadge   from '@/components/ui/StatusBadge.vue'
import AppModal      from '@/components/ui/AppModal.vue'
import StatCard      from '@/components/ui/StatCard.vue'
import LoadingState  from '@/components/ui/LoadingState.vue'
import PaginationBar from '@/components/ui/PaginationBar.vue'
import { inventoryService, categoryService } from '@/services/inventory.service.js'
import { usePaginatedApi } from '@/composables/useApi.js'

const { items, loading, error, pagination, search, fetch, setSearch, nextPage, prevPage } =
  usePaginatedApi(inventoryService.list)

const showModal  = ref(false)
const saving     = ref(false)
const saveError  = ref('')
const editItem   = ref(null)
const categories = ref([])

const stats = ref([
  { title: 'Total Items',   value: 0, change: '',              changeType: 'up',      icon: Package, iconBg: 'from-indigo-500 to-indigo-600' },
  { title: 'Active Items',  value: 0, change: '',              changeType: 'up',      icon: Package, iconBg: 'from-emerald-500 to-emerald-600' },
  { title: 'Categories',    value: 0, change: '',              changeType: 'up',      icon: Package, iconBg: 'from-violet-500 to-violet-600' },
  { title: 'Low Stock',     value: 0, change: 'Needs attention',changeType: 'neutral', icon: Package, iconBg: 'from-amber-500 to-amber-600' },
])

const form = ref({
  name: '', itemCode: '', categoryId: '', unit: 'PCS',
  itemType: 'CONSUMABLE', unitPrice: '', reorderLevel: '', location: '', active: true,
})
const units     = ['PCS', 'KG', 'LTR', 'MTR', 'BOX', 'SET', 'PAIR', 'PACK']
const itemTypes = ['CONSUMABLE', 'NON_CONSUMABLE', 'ASSET', 'SPARE_PART']

const columns = [
  { key: 'itemCode',     label: 'Item Code',     sortable: true  },
  { key: 'name',         label: 'Item Name',     sortable: true  },
  { key: 'categoryName', label: 'Category',      sortable: true  },
  { key: 'unit',         label: 'Unit'                           },
  { key: 'unitPrice',    label: 'Unit Price',    sortable: true  },
  { key: 'currentStock', label: 'Stock',         sortable: true  },
  { key: 'reorderLevel', label: 'Reorder Level'                  },
  { key: 'active',       label: 'Status'                         },
  { key: 'actions',      label: 'Actions'                        },
]

async function loadData() {
  await fetch()
  stats.value[0].value  = pagination.total
  stats.value[0].change = `${pagination.total} total items`

  try {
    const catRes = await categoryService.list({ pageSize: 100 })
    if (catRes?.success) {
      categories.value      = catRes.data || []
      stats.value[2].value  = categories.value.length
      stats.value[2].change = `${categories.value.length} categories`
    }
  } catch {}

  const activeCount = items.value.filter(i => i.active).length
  const lowCount    = items.value.filter(i => i.isLowStock).length
  stats.value[1].value  = activeCount
  stats.value[1].change = `${activeCount} active`
  stats.value[3].value  = lowCount
}

function openAdd() {
  editItem.value = null
  form.value = {
    name: '', itemCode: '', categoryId: '', unit: 'PCS',
    itemType: 'CONSUMABLE', unitPrice: '', reorderLevel: '', location: '', active: true,
  }
  saveError.value = ''
  showModal.value = true
}

function openEdit(row) {
  editItem.value = row
  form.value = {
    name:         row.name,
    itemCode:     row.itemCode,
    categoryId:   row.categoryId || '',
    unit:         row.unit,
    itemType:     row.itemType,
    unitPrice:    row.unitPrice    || '',
    reorderLevel: row.reorderLevel || '',
    location:     row.location     || '',
    active:       row.active,
  }
  saveError.value = ''
  showModal.value = true
}

async function saveItem() {
  if (!form.value.name || !form.value.unit || !form.value.itemType) {
    saveError.value = 'Name, Unit, and Item Type are required'
    return
  }
  saving.value    = true
  saveError.value = ''
  try {
    const payload = {
      ...form.value,
      unitPrice:    form.value.unitPrice    ? Number(form.value.unitPrice)    : null,
      reorderLevel: form.value.reorderLevel ? Number(form.value.reorderLevel) : null,
      categoryId:   form.value.categoryId   || null,
    }
    if (editItem.value) {
      await inventoryService.update(editItem.value.id, payload)
    } else {
      await inventoryService.create(payload)
    }
    showModal.value = false
    await loadData()
  } catch (err) {
    saveError.value = err.message || 'Failed to save item'
  } finally {
    saving.value = false
  }
}

async function deleteItem(row) {
  if (!confirm(`Delete "${row.name}"? This cannot be undone.`)) return
  try {
    await inventoryService.delete(row.id)
    await loadData()
  } catch (err) {
    alert(err.message || 'Failed to delete item')
  }
}

onMounted(loadData)
</script>

<template>
  <div class="space-y-6">
    <PageHeader
      title="Inventory Master"
      subtitle="Manage all inventory items and configurations"
      :icon="Package"
      icon-bg="from-indigo-500 to-indigo-600"
    >
      <button
        @click="loadData"
        class="p-2 text-slate-500 hover:text-indigo-600 hover:bg-indigo-50 rounded-xl transition-colors"
        title="Refresh"
      >
        <RefreshCw class="w-4 h-4" :class="{ 'animate-spin': loading }" />
      </button>
      <button
        @click="openAdd"
        class="flex items-center gap-2 px-4 py-2 bg-gradient-to-r from-indigo-600 to-indigo-500 text-white rounded-xl text-sm font-medium hover:from-indigo-700 hover:to-indigo-600 transition-all shadow-lg shadow-indigo-200"
      >
        <Plus class="w-4 h-4" /> Add Item
      </button>
    </PageHeader>

    <div class="grid grid-cols-2 lg:grid-cols-4 gap-4">
      <StatCard v-for="(s, i) in stats" :key="i" v-bind="s" />
    </div>

    <!-- Search -->
    <div class="bg-white rounded-2xl p-4 shadow-sm border border-slate-100">
      <div class="relative max-w-sm">
        <Search class="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-slate-400" />
        <input
          :value="search"
          @input="setSearch($event.target.value)"
          type="text"
          placeholder="Search items..."
          class="w-full pl-9 pr-4 py-2.5 border border-slate-200 rounded-xl text-sm focus:outline-none focus:border-indigo-400 focus:ring-2 focus:ring-indigo-100 transition-all"
        />
      </div>
    </div>

    <LoadingState :loading="loading" :error="error" label="Loading inventory..." @retry="loadData" />

    <DataTable v-if="!loading && !error" :columns="columns" :rows="items" :page-size="pagination.pageSize">
      <template #header>
        <h3 class="font-semibold text-slate-800">All Inventory Items ({{ pagination.total }})</h3>
      </template>

      <template #cell-unitPrice="{ value }">
        <span class="font-medium text-slate-700">{{ value ? `₹${value}` : '—' }}</span>
      </template>

      <template #cell-currentStock="{ value, row }">
        <span :class="['font-semibold', row.isLowStock ? 'text-red-600' : 'text-emerald-700']">
          {{ value }}
        </span>
      </template>

      <template #cell-active="{ value }">
        <StatusBadge :status="value ? 'active' : 'inactive'" />
      </template>

      <template #cell-actions="{ row }">
        <div class="flex items-center gap-2">
          <button
            @click="openEdit(row)"
            class="px-3 py-1 text-xs font-medium text-indigo-600 bg-indigo-50 rounded-lg hover:bg-indigo-100 transition-colors"
          >
            Edit
          </button>
          <button
            @click="deleteItem(row)"
            class="px-3 py-1 text-xs font-medium text-red-600 bg-red-50 rounded-lg hover:bg-red-100 transition-colors"
          >
            Delete
          </button>
        </div>
      </template>
    </DataTable>

    <PaginationBar :pagination="pagination" :loading="loading" @prev="prevPage" @next="nextPage" />

    <!-- Add/Edit Modal -->
    <AppModal
      :show="showModal"
      :title="editItem ? 'Edit Inventory Item' : 'Add New Item'"
      size="lg"
      @close="showModal = false"
    >
      <div v-if="saveError" class="mb-4 p-3 bg-red-50 border border-red-200 rounded-xl text-sm text-red-700">
        {{ saveError }}
      </div>
      <div class="grid grid-cols-2 gap-4">
        <div>
          <label class="block text-sm font-medium text-slate-700 mb-1.5">Item Name *</label>
          <input
            v-model="form.name"
            type="text"
            placeholder="Enter item name"
            class="w-full px-3 py-2.5 border border-slate-200 rounded-xl text-sm focus:outline-none focus:border-indigo-400 focus:ring-2 focus:ring-indigo-100 transition-all"
          />
        </div>
        <div>
          <label class="block text-sm font-medium text-slate-700 mb-1.5">Item Code</label>
          <input
            v-model="form.itemCode"
            type="text"
            placeholder="Auto-generated if empty"
            class="w-full px-3 py-2.5 border border-slate-200 rounded-xl text-sm focus:outline-none focus:border-indigo-400 focus:ring-2 focus:ring-indigo-100 transition-all"
          />
        </div>
        <div>
          <label class="block text-sm font-medium text-slate-700 mb-1.5">Category</label>
          <select
            v-model="form.categoryId"
            class="w-full px-3 py-2.5 border border-slate-200 rounded-xl text-sm focus:outline-none focus:border-indigo-400 bg-white transition-all"
          >
            <option value="">No category</option>
            <option v-for="c in categories" :key="c.id" :value="c.id">{{ c.name }}</option>
          </select>
        </div>
        <div>
          <label class="block text-sm font-medium text-slate-700 mb-1.5">Unit *</label>
          <select
            v-model="form.unit"
            class="w-full px-3 py-2.5 border border-slate-200 rounded-xl text-sm focus:outline-none focus:border-indigo-400 bg-white transition-all"
          >
            <option v-for="u in units" :key="u" :value="u">{{ u }}</option>
          </select>
        </div>
        <div>
          <label class="block text-sm font-medium text-slate-700 mb-1.5">Item Type *</label>
          <select
            v-model="form.itemType"
            class="w-full px-3 py-2.5 border border-slate-200 rounded-xl text-sm focus:outline-none focus:border-indigo-400 bg-white transition-all"
          >
            <option v-for="t in itemTypes" :key="t" :value="t">{{ t.replace('_', ' ') }}</option>
          </select>
        </div>
        <div>
          <label class="block text-sm font-medium text-slate-700 mb-1.5">Unit Price (₹)</label>
          <input
            v-model="form.unitPrice"
            type="number"
            min="0"
            placeholder="0.00"
            class="w-full px-3 py-2.5 border border-slate-200 rounded-xl text-sm focus:outline-none focus:border-indigo-400 focus:ring-2 focus:ring-indigo-100 transition-all"
          />
        </div>
        <div>
          <label class="block text-sm font-medium text-slate-700 mb-1.5">Reorder Level</label>
          <input
            v-model="form.reorderLevel"
            type="number"
            min="0"
            placeholder="Minimum quantity"
            class="w-full px-3 py-2.5 border border-slate-200 rounded-xl text-sm focus:outline-none focus:border-indigo-400 focus:ring-2 focus:ring-indigo-100 transition-all"
          />
        </div>
        <div>
          <label class="block text-sm font-medium text-slate-700 mb-1.5">Storage Location</label>
          <input
            v-model="form.location"
            type="text"
            placeholder="e.g. WH-A / Rack 3"
            class="w-full px-3 py-2.5 border border-slate-200 rounded-xl text-sm focus:outline-none focus:border-indigo-400 focus:ring-2 focus:ring-indigo-100 transition-all"
          />
        </div>
        <div class="col-span-2">
          <label class="flex items-center gap-2 cursor-pointer">
            <input type="checkbox" v-model="form.active" class="accent-indigo-600 w-4 h-4" />
            <span class="text-sm text-slate-700">Active item</span>
          </label>
        </div>
      </div>
      <template #footer>
        <button
          @click="showModal = false"
          class="px-4 py-2 text-sm font-medium text-slate-700 bg-slate-100 rounded-xl hover:bg-slate-200 transition-colors"
        >
          Cancel
        </button>
        <button
          @click="saveItem"
          :disabled="saving"
          class="px-5 py-2 text-sm font-medium text-white bg-gradient-to-r from-indigo-600 to-indigo-500 rounded-xl hover:from-indigo-700 hover:to-indigo-600 transition-all shadow-lg shadow-indigo-200 disabled:opacity-60 flex items-center gap-2"
        >
          <svg v-if="saving" class="w-4 h-4 animate-spin" fill="none" viewBox="0 0 24 24">
            <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"/>
            <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8v8z"/>
          </svg>
          {{ editItem ? 'Update Item' : 'Add Item' }}
        </button>
      </template>
    </AppModal>
  </div>
</template>
