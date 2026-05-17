<script setup>
import { ref, onMounted } from 'vue'
import { ShoppingCart, Plus, Download, Eye, RefreshCw } from 'lucide-vue-next'
import PageHeader    from '@/components/ui/PageHeader.vue'
import DataTable     from '@/components/ui/DataTable.vue'
import StatusBadge   from '@/components/ui/StatusBadge.vue'
import StatCard      from '@/components/ui/StatCard.vue'
import AppModal      from '@/components/ui/AppModal.vue'
import LoadingState  from '@/components/ui/LoadingState.vue'
import PaginationBar from '@/components/ui/PaginationBar.vue'
import { purchaseOrderService, vendorService } from '@/services/inventory.service.js'
import { usePaginatedApi, useApi } from '@/composables/useApi.js'

const { items: orders, loading, error, pagination, fetch, nextPage, prevPage } =
  usePaginatedApi(purchaseOrderService.list)

const { loading: saving, call: callSave } = useApi()

const showCreateModal = ref(false)
const showViewModal   = ref(false)
const selectedOrder   = ref(null)
const saveError       = ref('')
const vendors         = ref([])

const stats = ref([
  { title: 'Total Orders',      value: 0,   change: '',                  changeType: 'up',      icon: ShoppingCart, iconBg: 'from-amber-500 to-amber-600'   },
  { title: 'Pending Approval',  value: 0,   change: 'Awaiting approval', changeType: 'neutral', icon: ShoppingCart, iconBg: 'from-indigo-500 to-indigo-600'  },
  { title: 'This Month Value',  value: '₹0',change: '',                  changeType: 'up',      icon: ShoppingCart, iconBg: 'from-emerald-500 to-emerald-600' },
  { title: 'Overdue',           value: 0,   change: 'Needs follow-up',   changeType: 'down',    icon: ShoppingCart, iconBg: 'from-red-500 to-red-600'         },
])

const form = ref({
  vendorId: '', expectedDeliveryDate: '', priority: 'medium', remarks: '',
  items: [{ itemName: '', quantity: '', unitPrice: '' }],
})

const columns = [
  { key: 'poNumber',            label: 'PO Number',      sortable: true },
  { key: 'vendorName',          label: 'Vendor',         sortable: true },
  { key: 'itemCount',           label: 'Items',          sortable: true },
  { key: 'totalAmount',         label: 'Value',          sortable: true },
  { key: 'poDate',              label: 'Date',           sortable: true },
  { key: 'expectedDeliveryDate',label: 'Delivery Date',  sortable: true },
  { key: 'status',              label: 'Status',         sortable: true },
  { key: 'actions',             label: 'Actions'                        },
]

function formatCurrency(n) {
  if (!n) return '₹0'
  if (n >= 100000) return `₹${(n / 100000).toFixed(1)}L`
  if (n >= 1000)   return `₹${(n / 1000).toFixed(1)}K`
  return `₹${Math.round(n)}`
}

function formatDate(d) {
  if (!d) return '—'
  return new Date(d).toLocaleDateString('en-IN', { day: '2-digit', month: 'short', year: 'numeric' })
}

async function loadData() {
  await fetch()
  const total   = pagination.total
  const draft   = orders.value.filter(o => o.status === 'DRAFT').length
  const pending = orders.value.filter(o => ['DRAFT', 'APPROVED'].includes(o.status)).length
  const overdue = orders.value.filter(o => {
    if (!o.expectedDeliveryDate) return false
    return new Date(o.expectedDeliveryDate) < new Date() && !['RECEIVED', 'CLOSED', 'CANCELLED'].includes(o.status)
  }).length
  const monthValue = orders.value.reduce((s, o) => s + (o.totalAmount || 0), 0)

  stats.value[0].value  = total
  stats.value[1].value  = pending
  stats.value[2].value  = formatCurrency(monthValue)
  stats.value[3].value  = overdue
}

async function loadVendors() {
  if (vendors.value.length > 0) return
  try {
    const res = await vendorService.list({ pageSize: 200, status: 'ACTIVE' })
    if (res?.success) vendors.value = res.data || []
  } catch {}
}

function openCreate() {
  form.value = {
    vendorId: '', expectedDeliveryDate: '', priority: 'medium', remarks: '',
    items: [{ itemName: '', quantity: '', unitPrice: '' }],
  }
  saveError.value = ''
  showCreateModal.value = true
  loadVendors()
}

function addItem() {
  form.value.items.push({ itemName: '', quantity: '', unitPrice: '' })
}

function removeItem(idx) {
  if (form.value.items.length > 1) form.value.items.splice(idx, 1)
}

function lineTotal(item) {
  const qty   = Number(item.quantity)  || 0
  const price = Number(item.unitPrice) || 0
  return qty * price
}

function orderTotal() {
  return form.value.items.reduce((s, i) => s + lineTotal(i), 0)
}

async function submitOrder() {
  if (!form.value.vendorId) { saveError.value = 'Please select a vendor'; return }
  const validItems = form.value.items.filter(i => i.itemName && i.quantity && i.unitPrice)
  if (validItems.length === 0) { saveError.value = 'Add at least one complete item'; return }

  saveError.value = ''
  try {
    await callSave(purchaseOrderService.create, {
      vendorId:            form.value.vendorId,
      expectedDeliveryDate:form.value.expectedDeliveryDate || null,
      remarks:             form.value.remarks,
      items:               validItems.map(i => ({
        itemName:  i.itemName,
        quantity:  Number(i.quantity),
        unitPrice: Number(i.unitPrice),
      })),
    })
    showCreateModal.value = false
    await loadData()
  } catch (err) {
    saveError.value = err.message || 'Failed to create purchase order'
  }
}

async function viewOrder(row) {
  try {
    const res = await purchaseOrderService.get(row.id)
    if (res?.success) {
      selectedOrder.value = res.data
    } else {
      selectedOrder.value = row
    }
  } catch {
    selectedOrder.value = row
  }
  showViewModal.value = true
}

async function updateStatus(id, status) {
  try {
    await purchaseOrderService.updateStatus(id, status)
    await loadData()
    showViewModal.value = false
  } catch (err) {
    alert(err.message || 'Failed to update status')
  }
}

async function deleteOrder(row) {
  if (!confirm(`Delete PO "${row.poNumber}"? Only DRAFT orders can be deleted.`)) return
  try {
    await purchaseOrderService.delete(row.id)
    await loadData()
  } catch (err) {
    alert(err.message || 'Failed to delete order')
  }
}

onMounted(loadData)
</script>

<template>
  <div class="space-y-6">
    <PageHeader
      title="Purchase Orders"
      subtitle="Create, track, and manage all purchase orders"
      :icon="ShoppingCart"
      icon-bg="from-amber-500 to-amber-600"
    >
      <button @click="loadData" class="p-2 text-slate-500 hover:text-amber-600 hover:bg-amber-50 rounded-xl transition-colors">
        <RefreshCw class="w-4 h-4" :class="{ 'animate-spin': loading }" />
      </button>
      <button
        @click="openCreate"
        class="flex items-center gap-2 px-4 py-2 bg-gradient-to-r from-amber-500 to-amber-600 text-white rounded-xl text-sm font-medium hover:from-amber-600 hover:to-amber-700 transition-all shadow-lg shadow-amber-200"
      >
        <Plus class="w-4 h-4" /> New Order
      </button>
    </PageHeader>

    <div class="grid grid-cols-2 lg:grid-cols-4 gap-4">
      <StatCard v-for="(s, i) in stats" :key="i" v-bind="s" />
    </div>

    <LoadingState :loading="loading" :error="error" label="Loading purchase orders..." @retry="loadData" />

    <DataTable v-if="!loading && !error" :columns="columns" :rows="orders" :page-size="pagination.pageSize">
      <template #header>
        <h3 class="font-semibold text-slate-800">All Purchase Orders ({{ pagination.total }})</h3>
      </template>

      <template #cell-poNumber="{ value }">
        <span class="font-medium text-indigo-600">{{ value }}</span>
      </template>

      <template #cell-totalAmount="{ value }">
        <span class="font-semibold text-slate-800">{{ formatCurrency(value) }}</span>
      </template>

      <template #cell-poDate="{ value }">
        <span>{{ formatDate(value) }}</span>
      </template>

      <template #cell-expectedDeliveryDate="{ value }">
        <span>{{ formatDate(value) }}</span>
      </template>

      <template #cell-status="{ value }">
        <StatusBadge :status="value?.toLowerCase()" />
      </template>

      <template #cell-actions="{ row }">
        <div class="flex items-center gap-2">
          <button
            @click="viewOrder(row)"
            class="p-1.5 text-slate-500 hover:text-indigo-600 hover:bg-indigo-50 rounded-lg transition-colors"
            title="View details"
          >
            <Eye class="w-4 h-4" />
          </button>
          <button
            v-if="row.status === 'DRAFT'"
            @click="deleteOrder(row)"
            class="px-3 py-1 text-xs font-medium text-red-600 bg-red-50 rounded-lg hover:bg-red-100 transition-colors"
          >
            Delete
          </button>
          <button
            v-if="row.status === 'DRAFT'"
            @click="updateStatus(row.id, 'APPROVED')"
            class="px-3 py-1 text-xs font-medium text-emerald-600 bg-emerald-50 rounded-lg hover:bg-emerald-100 transition-colors"
          >
            Approve
          </button>
        </div>
      </template>
    </DataTable>

    <PaginationBar :pagination="pagination" :loading="loading" @prev="prevPage" @next="nextPage" />

    <!-- Create PO Modal -->
    <AppModal :show="showCreateModal" title="Create Purchase Order" size="xl" @close="showCreateModal = false">
      <div v-if="saveError" class="mb-4 p-3 bg-red-50 border border-red-200 rounded-xl text-sm text-red-700">
        {{ saveError }}
      </div>
      <div class="space-y-4">
        <div class="grid grid-cols-2 gap-4">
          <div>
            <label class="block text-sm font-medium text-slate-700 mb-1.5">Vendor *</label>
            <select
              v-model="form.vendorId"
              class="w-full px-3 py-2.5 border border-slate-200 rounded-xl text-sm focus:outline-none focus:border-indigo-400 bg-white transition-all"
            >
              <option value="">Select vendor</option>
              <option v-for="v in vendors" :key="v.id" :value="v.id">{{ v.name }}</option>
            </select>
          </div>
          <div>
            <label class="block text-sm font-medium text-slate-700 mb-1.5">Expected Delivery</label>
            <input
              v-model="form.expectedDeliveryDate"
              type="date"
              class="w-full px-3 py-2.5 border border-slate-200 rounded-xl text-sm focus:outline-none focus:border-indigo-400 focus:ring-2 focus:ring-indigo-100 transition-all"
            />
          </div>
        </div>

        <!-- Items table -->
        <div>
          <div class="flex items-center justify-between mb-2">
            <label class="text-sm font-medium text-slate-700">Order Items *</label>
            <button @click="addItem" class="text-xs text-indigo-600 font-medium hover:underline flex items-center gap-1">
              <Plus class="w-3 h-3" /> Add Item
            </button>
          </div>
          <div class="border border-slate-200 rounded-xl overflow-hidden">
            <table class="w-full text-sm">
              <thead class="bg-slate-50">
                <tr>
                  <th class="px-4 py-2.5 text-left text-xs font-semibold text-slate-500">Item Name</th>
                  <th class="px-4 py-2.5 text-left text-xs font-semibold text-slate-500">Qty</th>
                  <th class="px-4 py-2.5 text-left text-xs font-semibold text-slate-500">Unit Price (₹)</th>
                  <th class="px-4 py-2.5 text-left text-xs font-semibold text-slate-500">Total</th>
                  <th class="px-4 py-2.5 w-8"></th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="(item, idx) in form.items" :key="idx" class="border-t border-slate-100">
                  <td class="px-4 py-2.5">
                    <input v-model="item.itemName" type="text" placeholder="Item name" class="w-full text-xs border border-slate-200 rounded-lg px-2 py-1.5 focus:outline-none focus:border-indigo-400" />
                  </td>
                  <td class="px-4 py-2.5">
                    <input v-model="item.quantity" type="number" min="1" placeholder="0" class="w-20 text-xs border border-slate-200 rounded-lg px-2 py-1.5 focus:outline-none focus:border-indigo-400" />
                  </td>
                  <td class="px-4 py-2.5">
                    <input v-model="item.unitPrice" type="number" min="0" placeholder="0.00" class="w-28 text-xs border border-slate-200 rounded-lg px-2 py-1.5 focus:outline-none focus:border-indigo-400" />
                  </td>
                  <td class="px-4 py-2.5 text-slate-700 text-xs font-medium">
                    ₹{{ lineTotal(item).toLocaleString('en-IN') }}
                  </td>
                  <td class="px-4 py-2.5">
                    <button @click="removeItem(idx)" class="text-red-400 hover:text-red-600 text-xs" :disabled="form.items.length === 1">✕</button>
                  </td>
                </tr>
                <tr class="border-t border-slate-200 bg-slate-50">
                  <td colspan="3" class="px-4 py-2.5 text-right text-sm font-semibold text-slate-700">Total:</td>
                  <td class="px-4 py-2.5 text-sm font-bold text-indigo-600">₹{{ orderTotal().toLocaleString('en-IN') }}</td>
                  <td></td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>

        <div>
          <label class="block text-sm font-medium text-slate-700 mb-1.5">Remarks</label>
          <textarea
            v-model="form.remarks"
            rows="2"
            placeholder="Additional notes..."
            class="w-full px-3 py-2.5 border border-slate-200 rounded-xl text-sm focus:outline-none focus:border-indigo-400 focus:ring-2 focus:ring-indigo-100 transition-all resize-none"
          />
        </div>
      </div>
      <template #footer>
        <button @click="showCreateModal = false" class="px-4 py-2 text-sm font-medium text-slate-700 bg-slate-100 rounded-xl hover:bg-slate-200 transition-colors">
          Cancel
        </button>
        <button
          @click="submitOrder"
          :disabled="saving"
          class="px-5 py-2 text-sm font-medium text-white bg-gradient-to-r from-amber-500 to-amber-600 rounded-xl hover:from-amber-600 hover:to-amber-700 transition-all shadow-lg shadow-amber-200 disabled:opacity-60 flex items-center gap-2"
        >
          <svg v-if="saving" class="w-4 h-4 animate-spin" fill="none" viewBox="0 0 24 24">
            <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"/>
            <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8v8z"/>
          </svg>
          Submit Order
        </button>
      </template>
    </AppModal>

    <!-- View Order Modal -->
    <AppModal :show="showViewModal" title="Purchase Order Details" size="lg" @close="showViewModal = false">
      <div v-if="selectedOrder" class="space-y-4">
        <div class="flex items-center justify-between p-4 bg-slate-50 rounded-xl">
          <div>
            <p class="text-lg font-bold text-indigo-600">{{ selectedOrder.poNumber }}</p>
            <p class="text-sm text-slate-500">{{ selectedOrder.vendorName }}</p>
          </div>
          <StatusBadge :status="selectedOrder.status?.toLowerCase()" />
        </div>
        <div class="grid grid-cols-2 gap-4 text-sm">
          <div><span class="text-slate-500">Order Value:</span> <span class="font-semibold text-slate-800 ml-2">{{ formatCurrency(selectedOrder.totalAmount) }}</span></div>
          <div><span class="text-slate-500">Items:</span> <span class="font-semibold text-slate-800 ml-2">{{ selectedOrder.itemCount }}</span></div>
          <div><span class="text-slate-500">Order Date:</span> <span class="font-semibold text-slate-800 ml-2">{{ formatDate(selectedOrder.poDate) }}</span></div>
          <div><span class="text-slate-500">Delivery Date:</span> <span class="font-semibold text-slate-800 ml-2">{{ formatDate(selectedOrder.expectedDeliveryDate) }}</span></div>
          <div v-if="selectedOrder.approvedBy"><span class="text-slate-500">Approved By:</span> <span class="font-semibold text-slate-800 ml-2">{{ selectedOrder.approvedBy }}</span></div>
          <div v-if="selectedOrder.remarks" class="col-span-2"><span class="text-slate-500">Remarks:</span> <span class="text-slate-700 ml-2">{{ selectedOrder.remarks }}</span></div>
        </div>

        <!-- Status actions -->
        <div v-if="selectedOrder.status === 'DRAFT'" class="flex gap-2 pt-2">
          <button @click="updateStatus(selectedOrder.id, 'APPROVED')" class="px-4 py-2 text-sm font-medium text-white bg-emerald-600 rounded-xl hover:bg-emerald-700 transition-colors">
            Approve
          </button>
          <button @click="updateStatus(selectedOrder.id, 'CANCELLED')" class="px-4 py-2 text-sm font-medium text-red-600 bg-red-50 rounded-xl hover:bg-red-100 transition-colors">
            Cancel
          </button>
        </div>
        <div v-else-if="selectedOrder.status === 'APPROVED'" class="flex gap-2 pt-2">
          <button @click="updateStatus(selectedOrder.id, 'SENT')" class="px-4 py-2 text-sm font-medium text-white bg-indigo-600 rounded-xl hover:bg-indigo-700 transition-colors">
            Mark as Sent
          </button>
        </div>
        <div v-else-if="selectedOrder.status === 'SENT'" class="flex gap-2 pt-2">
          <button @click="updateStatus(selectedOrder.id, 'RECEIVED')" class="px-4 py-2 text-sm font-medium text-white bg-emerald-600 rounded-xl hover:bg-emerald-700 transition-colors">
            Mark as Received
          </button>
        </div>
      </div>
      <template #footer>
        <button @click="showViewModal = false" class="px-4 py-2 text-sm font-medium text-slate-700 bg-slate-100 rounded-xl hover:bg-slate-200 transition-colors">
          Close
        </button>
      </template>
    </AppModal>
  </div>
</template>
