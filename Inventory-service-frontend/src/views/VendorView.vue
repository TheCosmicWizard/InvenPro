<script setup>
import { ref, onMounted } from 'vue'
import { Building2, Plus, Search, RefreshCw, Phone, Mail, MapPin } from 'lucide-vue-next'
import PageHeader    from '@/components/ui/PageHeader.vue'
import DataTable     from '@/components/ui/DataTable.vue'
import StatusBadge   from '@/components/ui/StatusBadge.vue'
import StatCard      from '@/components/ui/StatCard.vue'
import AppModal      from '@/components/ui/AppModal.vue'
import LoadingState  from '@/components/ui/LoadingState.vue'
import PaginationBar from '@/components/ui/PaginationBar.vue'
import { vendorService } from '@/services/inventory.service.js'
import { usePaginatedApi } from '@/composables/useApi.js'

const { items: vendors, loading, error, pagination, search, fetch, setSearch, nextPage, prevPage } =
  usePaginatedApi(vendorService.list)

const showModal  = ref(false)
const saving     = ref(false)
const saveError  = ref('')
const editVendor = ref(null)
const viewMode   = ref('table')

const stats = ref([
  { title: 'Total Vendors',  value: 0, change: '', changeType: 'up',      icon: Building2, iconBg: 'from-emerald-500 to-emerald-600' },
  { title: 'Active Vendors', value: 0, change: '', changeType: 'up',      icon: Building2, iconBg: 'from-indigo-500 to-indigo-600'   },
  { title: 'Inactive',       value: 0, change: '', changeType: 'neutral', icon: Building2, iconBg: 'from-amber-500 to-amber-600'     },
  { title: 'Blacklisted',    value: 0, change: '', changeType: 'down',    icon: Building2, iconBg: 'from-red-500 to-red-600'         },
])

const form = ref({
  name: '', contactPerson: '', phone: '', email: '', address: '',
  city: '', state: '', pincode: '', gstNumber: '', vendorType: 'SUPPLIER', paymentTerms: 'NET30',
})
const vendorTypes     = ['SUPPLIER', 'MANUFACTURER', 'DISTRIBUTOR']
const paymentTermsList = ['NET30', 'NET60', 'IMMEDIATE', 'NET15']

const columns = [
  { key: 'vendorCode',    label: 'Code',        sortable: true },
  { key: 'name',          label: 'Vendor Name', sortable: true },
  { key: 'contactPerson', label: 'Contact'                     },
  { key: 'phone',         label: 'Phone'                       },
  { key: 'city',          label: 'City',        sortable: true },
  { key: 'vendorType',    label: 'Type',        sortable: true },
  { key: 'status',        label: 'Status',      sortable: true },
  { key: 'actions',       label: 'Actions'                     },
]

async function loadData() {
  await fetch()
  stats.value[0].value  = pagination.total
  stats.value[0].change = `${pagination.total} total`
  const active      = vendors.value.filter(v => v.status === 'ACTIVE').length
  const inactive    = vendors.value.filter(v => v.status === 'INACTIVE').length
  const blacklisted = vendors.value.filter(v => v.status === 'BLACKLISTED').length
  stats.value[1].value  = active
  stats.value[1].change = `${active} active`
  stats.value[2].value  = inactive
  stats.value[3].value  = blacklisted
}

function openAdd() {
  editVendor.value = null
  form.value = {
    name: '', contactPerson: '', phone: '', email: '', address: '',
    city: '', state: '', pincode: '', gstNumber: '', vendorType: 'SUPPLIER', paymentTerms: 'NET30',
  }
  saveError.value = ''
  showModal.value = true
}

function openEdit(row) {
  editVendor.value = row
  form.value = {
    name:          row.name,
    contactPerson: row.contactPerson || '',
    phone:         row.phone         || '',
    email:         row.email         || '',
    address:       row.address       || '',
    city:          row.city          || '',
    state:         row.state         || '',
    pincode:       row.pincode       || '',
    gstNumber:     row.gstNumber     || '',
    vendorType:    row.vendorType    || 'SUPPLIER',
    paymentTerms:  row.paymentTerms  || 'NET30',
  }
  saveError.value = ''
  showModal.value = true
}

async function saveVendor() {
  if (!form.value.name) { saveError.value = 'Vendor name is required'; return }
  saving.value    = true
  saveError.value = ''
  try {
    if (editVendor.value) {
      await vendorService.update(editVendor.value.id, form.value)
    } else {
      await vendorService.create(form.value)
    }
    showModal.value = false
    await loadData()
  } catch (err) {
    saveError.value = err.message || 'Failed to save vendor'
  } finally {
    saving.value = false
  }
}

async function deleteVendor(row) {
  if (!confirm(`Delete vendor "${row.name}"?`)) return
  try {
    await vendorService.delete(row.id)
    await loadData()
  } catch (err) {
    alert(err.message || 'Failed to delete vendor')
  }
}

onMounted(loadData)
</script>

<template>
  <div class="space-y-6">
    <PageHeader
      title="Vendor Management"
      subtitle="Manage suppliers and vendor relationships"
      :icon="Building2"
      icon-bg="from-emerald-500 to-emerald-600"
    >
      <button @click="loadData" class="p-2 text-slate-500 hover:text-emerald-600 hover:bg-emerald-50 rounded-xl transition-colors">
        <RefreshCw class="w-4 h-4" :class="{ 'animate-spin': loading }" />
      </button>
      <div class="flex items-center gap-1 bg-slate-100 p-1 rounded-xl">
        <button
          :class="['px-3 py-1.5 rounded-lg text-sm transition-all', viewMode === 'table' ? 'bg-white shadow-sm text-slate-800' : 'text-slate-500']"
          @click="viewMode = 'table'"
        >Table</button>
        <button
          :class="['px-3 py-1.5 rounded-lg text-sm transition-all', viewMode === 'grid' ? 'bg-white shadow-sm text-slate-800' : 'text-slate-500']"
          @click="viewMode = 'grid'"
        >Cards</button>
      </div>
      <button
        @click="openAdd"
        class="flex items-center gap-2 px-4 py-2 bg-gradient-to-r from-emerald-600 to-emerald-500 text-white rounded-xl text-sm font-medium hover:from-emerald-700 hover:to-emerald-600 transition-all shadow-lg shadow-emerald-200"
      >
        <Plus class="w-4 h-4" /> Add Vendor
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
          placeholder="Search vendors..."
          class="w-full pl-9 pr-4 py-2.5 border border-slate-200 rounded-xl text-sm focus:outline-none focus:border-emerald-400 focus:ring-2 focus:ring-emerald-100 transition-all"
        />
      </div>
    </div>

    <LoadingState :loading="loading" :error="error" label="Loading vendors..." @retry="loadData" />

    <template v-if="!loading && !error">
      <!-- Grid view -->
      <div v-if="viewMode === 'grid'" class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-4">
        <div v-if="vendors.length === 0" class="col-span-full text-center py-16 text-slate-400">
          <Building2 class="w-12 h-12 mx-auto mb-3 opacity-30" />
          <p>No vendors yet. Add your first vendor.</p>
        </div>
        <div
          v-for="vendor in vendors"
          :key="vendor.id"
          class="bg-white rounded-2xl p-5 shadow-sm border border-slate-100 hover:shadow-md transition-shadow"
        >
          <div class="flex items-start justify-between mb-3">
            <div class="w-12 h-12 rounded-2xl bg-gradient-to-br from-emerald-100 to-emerald-200 flex items-center justify-center">
              <Building2 class="w-6 h-6 text-emerald-600" />
            </div>
            <StatusBadge :status="vendor.status?.toLowerCase()" />
          </div>
          <h3 class="font-semibold text-slate-800 mb-0.5">{{ vendor.name }}</h3>
          <p class="text-xs text-slate-500 mb-3">{{ vendor.contactPerson || '—' }}</p>
          <div class="space-y-1.5 text-xs text-slate-500">
            <div v-if="vendor.phone" class="flex items-center gap-1.5"><Phone class="w-3.5 h-3.5" /> {{ vendor.phone }}</div>
            <div v-if="vendor.email" class="flex items-center gap-1.5"><Mail class="w-3.5 h-3.5" /> {{ vendor.email }}</div>
            <div v-if="vendor.city"  class="flex items-center gap-1.5"><MapPin class="w-3.5 h-3.5" /> {{ vendor.city }}</div>
          </div>
          <div class="mt-3 pt-3 border-t border-slate-100 flex items-center justify-between">
            <span class="text-xs bg-slate-100 text-slate-600 px-2 py-0.5 rounded-full">{{ vendor.vendorType }}</span>
            <div class="flex gap-1">
              <button @click="openEdit(vendor)" class="px-2 py-1 text-xs text-indigo-600 bg-indigo-50 rounded-lg hover:bg-indigo-100">Edit</button>
              <button @click="deleteVendor(vendor)" class="px-2 py-1 text-xs text-red-600 bg-red-50 rounded-lg hover:bg-red-100">Delete</button>
            </div>
          </div>
        </div>
      </div>

      <!-- Table view -->
      <DataTable v-else :columns="columns" :rows="vendors" :page-size="pagination.pageSize">
        <template #header>
          <h3 class="font-semibold text-slate-800">All Vendors ({{ pagination.total }})</h3>
        </template>
        <template #cell-status="{ value }">
          <StatusBadge :status="value?.toLowerCase()" />
        </template>
        <template #cell-actions="{ row }">
          <div class="flex items-center gap-2">
            <button @click="openEdit(row)" class="px-3 py-1 text-xs font-medium text-indigo-600 bg-indigo-50 rounded-lg hover:bg-indigo-100 transition-colors">Edit</button>
            <button @click="deleteVendor(row)" class="px-3 py-1 text-xs font-medium text-red-600 bg-red-50 rounded-lg hover:bg-red-100 transition-colors">Delete</button>
          </div>
        </template>
      </DataTable>
    </template>

    <PaginationBar :pagination="pagination" :loading="loading" @prev="prevPage" @next="nextPage" />

    <!-- Modal -->
    <AppModal :show="showModal" :title="editVendor ? 'Edit Vendor' : 'Add New Vendor'" size="lg" @close="showModal = false">
      <div v-if="saveError" class="mb-4 p-3 bg-red-50 border border-red-200 rounded-xl text-sm text-red-700">{{ saveError }}</div>
      <div class="grid grid-cols-2 gap-4">
        <div class="col-span-2">
          <label class="block text-sm font-medium text-slate-700 mb-1.5">Company Name *</label>
          <input v-model="form.name" type="text" placeholder="Enter company name" class="w-full px-3 py-2.5 border border-slate-200 rounded-xl text-sm focus:outline-none focus:border-indigo-400 focus:ring-2 focus:ring-indigo-100 transition-all" />
        </div>
        <div>
          <label class="block text-sm font-medium text-slate-700 mb-1.5">Contact Person</label>
          <input v-model="form.contactPerson" type="text" placeholder="Full name" class="w-full px-3 py-2.5 border border-slate-200 rounded-xl text-sm focus:outline-none focus:border-indigo-400 focus:ring-2 focus:ring-indigo-100 transition-all" />
        </div>
        <div>
          <label class="block text-sm font-medium text-slate-700 mb-1.5">Phone</label>
          <input v-model="form.phone" type="tel" placeholder="+91 XXXXX XXXXX" class="w-full px-3 py-2.5 border border-slate-200 rounded-xl text-sm focus:outline-none focus:border-indigo-400 focus:ring-2 focus:ring-indigo-100 transition-all" />
        </div>
        <div>
          <label class="block text-sm font-medium text-slate-700 mb-1.5">Email</label>
          <input v-model="form.email" type="email" placeholder="email@company.com" class="w-full px-3 py-2.5 border border-slate-200 rounded-xl text-sm focus:outline-none focus:border-indigo-400 focus:ring-2 focus:ring-indigo-100 transition-all" />
        </div>
        <div>
          <label class="block text-sm font-medium text-slate-700 mb-1.5">City</label>
          <input v-model="form.city" type="text" placeholder="City" class="w-full px-3 py-2.5 border border-slate-200 rounded-xl text-sm focus:outline-none focus:border-indigo-400 focus:ring-2 focus:ring-indigo-100 transition-all" />
        </div>
        <div>
          <label class="block text-sm font-medium text-slate-700 mb-1.5">Vendor Type</label>
          <select v-model="form.vendorType" class="w-full px-3 py-2.5 border border-slate-200 rounded-xl text-sm focus:outline-none focus:border-indigo-400 bg-white transition-all">
            <option v-for="t in vendorTypes" :key="t" :value="t">{{ t }}</option>
          </select>
        </div>
        <div>
          <label class="block text-sm font-medium text-slate-700 mb-1.5">Payment Terms</label>
          <select v-model="form.paymentTerms" class="w-full px-3 py-2.5 border border-slate-200 rounded-xl text-sm focus:outline-none focus:border-indigo-400 bg-white transition-all">
            <option v-for="t in paymentTermsList" :key="t" :value="t">{{ t }}</option>
          </select>
        </div>
        <div>
          <label class="block text-sm font-medium text-slate-700 mb-1.5">GST Number</label>
          <input v-model="form.gstNumber" type="text" placeholder="GST registration number" class="w-full px-3 py-2.5 border border-slate-200 rounded-xl text-sm focus:outline-none focus:border-indigo-400 focus:ring-2 focus:ring-indigo-100 transition-all" />
        </div>
      </div>
      <template #footer>
        <button @click="showModal = false" class="px-4 py-2 text-sm font-medium text-slate-700 bg-slate-100 rounded-xl hover:bg-slate-200 transition-colors">Cancel</button>
        <button
          @click="saveVendor"
          :disabled="saving"
          class="px-5 py-2 text-sm font-medium text-white bg-gradient-to-r from-emerald-600 to-emerald-500 rounded-xl hover:from-emerald-700 hover:to-emerald-600 transition-all shadow-lg shadow-emerald-200 disabled:opacity-60 flex items-center gap-2"
        >
          <svg v-if="saving" class="w-4 h-4 animate-spin" fill="none" viewBox="0 0 24 24">
            <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"/>
            <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8v8z"/>
          </svg>
          {{ editVendor ? 'Update Vendor' : 'Add Vendor' }}
        </button>
      </template>
    </AppModal>
  </div>
</template>
