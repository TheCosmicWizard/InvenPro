<script setup>
import { computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import {
  CheckSquare, ArrowUpCircle, Wrench, ClipboardList,
  FileText, DollarSign, TrendingUp, Receipt, Warehouse, RefreshCw,
} from 'lucide-vue-next'
import PageHeader    from '@/components/ui/PageHeader.vue'
import DataTable     from '@/components/ui/DataTable.vue'
import StatusBadge   from '@/components/ui/StatusBadge.vue'
import LoadingState  from '@/components/ui/LoadingState.vue'
import PaginationBar from '@/components/ui/PaginationBar.vue'
import {
  stockVerificationService, materialInwardService, maintenanceService,
  requisitionService, quotationService, invoiceService, billService,
  budgetService, advanceRequestService,
} from '@/services/inventory.service.js'
import { usePaginatedApi } from '@/composables/useApi.js'

const route = useRoute()

// Route → service + column config map
const routeConfig = {
  '/stock-verification': {
    title: 'Stock Verification', subtitle: 'Conduct and track periodic stock audits',
    icon: CheckSquare, iconBg: 'from-teal-500 to-teal-600',
    service: stockVerificationService.list,
    columns: [
      { key: 'verificationNumber', label: 'Audit ID',     sortable: true },
      { key: 'verificationDate',   label: 'Date',         sortable: true },
      { key: 'verifiedBy',         label: 'Verified By'                  },
      { key: 'location',           label: 'Location'                     },
      { key: 'totalItems',         label: 'Items'                        },
      { key: 'discrepancies',      label: 'Discrepancies'                },
      { key: 'status',             label: 'Status',       sortable: true },
    ],
  },
  '/material-inward': {
    title: 'Material Inward', subtitle: 'Record and track all incoming material receipts',
    icon: ArrowUpCircle, iconBg: 'from-cyan-500 to-cyan-600',
    service: materialInwardService.list,
    columns: [
      { key: 'inwardNumber',      label: 'GRN Number',   sortable: true },
      { key: 'inwardDate',        label: 'Date',         sortable: true },
      { key: 'vendorName',        label: 'Vendor',       sortable: true },
      { key: 'deliveryNoteNumber',label: 'Delivery Note'                },
      { key: 'receivedBy',        label: 'Received By'                  },
      { key: 'totalValue',        label: 'Value',        sortable: true },
      { key: 'status',            label: 'Status',       sortable: true },
    ],
  },
  '/material-maintenance': {
    title: 'Material Maintenance', subtitle: 'Track maintenance schedules and service records',
    icon: Wrench, iconBg: 'from-orange-500 to-orange-600',
    service: maintenanceService.list,
    columns: [
      { key: 'maintenanceNumber',  label: 'Record ID',    sortable: true },
      { key: 'itemName',           label: 'Item',         sortable: true },
      { key: 'maintenanceType',    label: 'Type'                         },
      { key: 'maintenanceDate',    label: 'Date',         sortable: true },
      { key: 'nextMaintenanceDate',label: 'Next Date',    sortable: true },
      { key: 'performedBy',        label: 'Performed By'                 },
      { key: 'maintenanceCost',    label: 'Cost',         sortable: true },
      { key: 'status',             label: 'Status',       sortable: true },
    ],
  },
  '/purchase-requisition': {
    title: 'Purchase Requisition', subtitle: 'Create and manage internal purchase requests',
    icon: ClipboardList, iconBg: 'from-indigo-500 to-indigo-600',
    service: requisitionService.list,
    columns: [
      { key: 'requisitionNumber', label: 'PR Number',    sortable: true },
      { key: 'requisitionDate',   label: 'Date',         sortable: true },
      { key: 'requestedBy',       label: 'Requested By'                 },
      { key: 'department',        label: 'Department',   sortable: true },
      { key: 'priority',          label: 'Priority',     sortable: true },
      { key: 'estimatedValue',    label: 'Est. Value',   sortable: true },
      { key: 'status',            label: 'Status',       sortable: true },
    ],
  },
  '/quotations': {
    title: 'Quotations', subtitle: 'Manage vendor quotations and compare pricing',
    icon: FileText, iconBg: 'from-violet-500 to-violet-600',
    service: quotationService.list,
    columns: [
      { key: 'quotationNumber', label: 'Quote ID',  sortable: true },
      { key: 'quotationDate',   label: 'Date',      sortable: true },
      { key: 'vendorName',      label: 'Vendor',    sortable: true },
      { key: 'validUntil',      label: 'Valid Until',sortable: true },
      { key: 'totalAmount',     label: 'Value',     sortable: true },
      { key: 'status',          label: 'Status',    sortable: true },
    ],
  },
  '/advance-request': {
    title: 'Advance Request', subtitle: 'Manage advance payment requests',
    icon: DollarSign, iconBg: 'from-pink-500 to-pink-600',
    service: advanceRequestService.list,
    columns: [
      { key: 'requestNumber',   label: 'Request ID',  sortable: true },
      { key: 'requestDate',     label: 'Date',        sortable: true },
      { key: 'vendorName',      label: 'Vendor'                      },
      { key: 'requestedAmount', label: 'Requested',   sortable: true },
      { key: 'approvedAmount',  label: 'Approved',    sortable: true },
      { key: 'purpose',         label: 'Purpose'                     },
      { key: 'priority',        label: 'Priority',    sortable: true },
      { key: 'status',          label: 'Status',      sortable: true },
    ],
  },
  '/budget': {
    title: 'Budget Management', subtitle: 'Plan, track, and control budgets',
    icon: TrendingUp, iconBg: 'from-emerald-500 to-emerald-600',
    service: budgetService.list,
    columns: [
      { key: 'budgetCode',      label: 'Budget Code', sortable: true },
      { key: 'title',           label: 'Title',       sortable: true },
      { key: 'department',      label: 'Department',  sortable: true },
      { key: 'financialYear',   label: 'FY',          sortable: true },
      { key: 'allocatedAmount', label: 'Allocated',   sortable: true },
      { key: 'usedAmount',      label: 'Used',        sortable: true },
      { key: 'availableAmount', label: 'Available',   sortable: true },
      { key: 'status',          label: 'Status',      sortable: true },
    ],
  },
  '/invoice': {
    title: 'Invoice Management', subtitle: 'Create, track, and manage all invoices',
    icon: Receipt, iconBg: 'from-blue-500 to-blue-600',
    service: invoiceService.list,
    columns: [
      { key: 'invoiceNumber', label: 'Invoice No.', sortable: true },
      { key: 'invoiceDate',   label: 'Date',        sortable: true },
      { key: 'vendorName',    label: 'Vendor',      sortable: true },
      { key: 'totalAmount',   label: 'Amount',      sortable: true },
      { key: 'paidAmount',    label: 'Paid',        sortable: true },
      { key: 'balanceAmount', label: 'Balance',     sortable: true },
      { key: 'dueDate',       label: 'Due Date',    sortable: true },
      { key: 'status',        label: 'Status',      sortable: true },
    ],
  },
  '/bills': {
    title: 'Bills Management', subtitle: 'Track and manage all operational bills',
    icon: FileText, iconBg: 'from-slate-600 to-slate-700',
    service: billService.list,
    columns: [
      { key: 'billNumber',    label: 'Bill No.',  sortable: true },
      { key: 'billDate',      label: 'Date',      sortable: true },
      { key: 'vendorName',    label: 'Vendor'                    },
      { key: 'description',   label: 'Description'               },
      { key: 'amount',        label: 'Amount',    sortable: true },
      { key: 'paidAmount',    label: 'Paid',      sortable: true },
      { key: 'balanceAmount', label: 'Balance',   sortable: true },
      { key: 'dueDate',       label: 'Due Date',  sortable: true },
      { key: 'status',        label: 'Status',    sortable: true },
    ],
  },
}

const config = computed(() =>
  routeConfig[route.path] || {
    title: 'Module', subtitle: '', icon: Warehouse, iconBg: 'from-slate-500 to-slate-600',
    service: null, columns: [],
  }
)

const { items, loading, error, pagination, fetch, nextPage, prevPage } =
  usePaginatedApi((params) =>
    config.value.service
      ? config.value.service(params)
      : Promise.resolve({ success: true, data: [], meta: { total: 0, page: 1, pageSize: 10, totalPages: 0, hasNext: false, hasPrev: false } })
  )

function formatValue(val) {
  if (val === null || val === undefined) return '—'
  if (typeof val === 'number') return val.toLocaleString('en-IN')
  if (typeof val === 'string' && /^\d{4}-\d{2}-\d{2}/.test(val)) {
    return new Date(val).toLocaleDateString('en-IN', { day: '2-digit', month: 'short', year: 'numeric' })
  }
  return val
}

function isCurrencyKey(key) {
  return ['Amount', 'Cost', 'Value', 'amount', 'cost', 'value'].some(k => key.includes(k))
}

onMounted(() => fetch())
</script>

<template>
  <div class="space-y-6">
    <PageHeader :title="config.title" :subtitle="config.subtitle" :icon="config.icon" :icon-bg="config.iconBg">
      <button
        @click="fetch()"
        class="p-2 text-slate-500 hover:text-indigo-600 hover:bg-indigo-50 rounded-xl transition-colors"
      >
        <RefreshCw class="w-4 h-4" :class="{ 'animate-spin': loading }" />
      </button>
      <button class="flex items-center gap-2 px-4 py-2 bg-gradient-to-r from-indigo-600 to-indigo-500 text-white rounded-xl text-sm font-medium hover:from-indigo-700 hover:to-indigo-600 transition-all shadow-lg shadow-indigo-200">
        + Add New
      </button>
    </PageHeader>

    <!-- Summary cards -->
    <div class="grid grid-cols-1 sm:grid-cols-3 gap-4">
      <div class="bg-white rounded-2xl p-5 shadow-sm border border-slate-100">
        <p class="text-sm text-slate-500">Total Records</p>
        <p class="text-3xl font-bold text-slate-800 mt-1">{{ pagination.total }}</p>
      </div>
      <div class="bg-white rounded-2xl p-5 shadow-sm border border-slate-100">
        <p class="text-sm text-slate-500">Current Page</p>
        <p class="text-3xl font-bold text-slate-800 mt-1">{{ pagination.page }} / {{ pagination.totalPages || 1 }}</p>
      </div>
      <div class="bg-white rounded-2xl p-5 shadow-sm border border-slate-100">
        <p class="text-sm text-slate-500">Showing</p>
        <p class="text-3xl font-bold text-slate-800 mt-1">{{ items.length }}</p>
      </div>
    </div>

    <LoadingState
      :loading="loading"
      :error="error"
      :label="`Loading ${config.title}...`"
      @retry="fetch()"
    />

    <template v-if="!loading && !error">
      <DataTable v-if="config.columns.length" :columns="config.columns" :rows="items" :page-size="pagination.pageSize">
        <template #header>
          <h3 class="font-semibold text-slate-800">{{ config.title }} Records ({{ pagination.total }})</h3>
        </template>

        <template v-for="col in config.columns" :key="col.key" #[`cell-${col.key}`]="{ value }">
          <StatusBadge
            v-if="col.key === 'status' || col.key === 'priority'"
            :status="value?.toLowerCase()"
          />
          <span
            v-else-if="isCurrencyKey(col.key)"
            class="font-medium text-slate-700"
          >
            {{ value ? `₹${Number(value).toLocaleString('en-IN')}` : '—' }}
          </span>
          <span v-else>{{ formatValue(value) }}</span>
        </template>
      </DataTable>

      <div v-else class="bg-white rounded-2xl p-10 text-center text-slate-400 border border-slate-100">
        <component :is="config.icon" class="w-12 h-12 mx-auto mb-3 opacity-30" />
        <p>No records found. Add your first {{ config.title }} entry.</p>
      </div>
    </template>

    <PaginationBar :pagination="pagination" :loading="loading" @prev="prevPage" @next="nextPage" />
  </div>
</template>
