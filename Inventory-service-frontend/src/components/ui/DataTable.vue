<script setup>
import { ref, computed } from 'vue'
import { Search, ChevronLeft, ChevronRight, ChevronUp, ChevronDown } from 'lucide-vue-next'

const props = defineProps({
  columns: Array, // [{ key, label, sortable, width }]
  rows: Array,
  loading: Boolean,
  pageSize: { type: Number, default: 10 },
})

const search = ref('')
const currentPage = ref(1)
const sortKey = ref('')
const sortDir = ref('asc')

const filtered = computed(() => {
  if (!search.value) return props.rows
  const q = search.value.toLowerCase()
  return props.rows.filter((row) =>
    Object.values(row).some((v) => String(v).toLowerCase().includes(q)),
  )
})

const sorted = computed(() => {
  if (!sortKey.value) return filtered.value
  return [...filtered.value].sort((a, b) => {
    const av = a[sortKey.value],
      bv = b[sortKey.value]
    const cmp = String(av).localeCompare(String(bv), undefined, { numeric: true })
    return sortDir.value === 'asc' ? cmp : -cmp
  })
})

const totalPages = computed(() => Math.ceil(sorted.value.length / props.pageSize))

const paginated = computed(() => {
  const start = (currentPage.value - 1) * props.pageSize
  return sorted.value.slice(start, start + props.pageSize)
})

const setSort = (key) => {
  if (!key) return
  if (sortKey.value === key) {
    sortDir.value = sortDir.value === 'asc' ? 'desc' : 'asc'
  } else {
    sortKey.value = key
    sortDir.value = 'asc'
  }
  currentPage.value = 1
}

const pages = computed(() => {
  const p = []
  for (let i = 1; i <= totalPages.value; i++) p.push(i)
  return p
})
</script>

<template>
  <div class="bg-white rounded-2xl shadow-sm border border-slate-100 overflow-hidden">
    <!-- Table header with search -->
    <div class="flex items-center justify-between px-5 py-4 border-b border-slate-100">
      <slot name="header" />
      <div class="relative ml-auto">
        <Search class="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-slate-400" />
        <input
          v-model="search"
          type="text"
          placeholder="Search..."
          class="pl-9 pr-4 py-2 bg-slate-50 border border-slate-200 rounded-xl text-sm focus:outline-none focus:border-indigo-300 focus:ring-2 focus:ring-indigo-100 transition-all w-52"
          @input="currentPage = 1"
        />
      </div>
    </div>

    <!-- Table -->
    <div class="overflow-x-auto">
      <table class="w-full text-sm">
        <thead>
          <tr class="bg-slate-50 border-b border-slate-100">
            <th
              v-for="col in columns"
              :key="col.key"
              :class="[
                'px-5 py-3 text-left text-xs font-semibold text-slate-500 uppercase tracking-wider',
                col.sortable ? 'cursor-pointer hover:text-slate-700 select-none' : '',
                col.width ? col.width : '',
              ]"
              @click="col.sortable && setSort(col.key)"
            >
              <div class="flex items-center gap-1">
                {{ col.label }}
                <span v-if="col.sortable" class="flex flex-col">
                  <ChevronUp
                    :class="[
                      'w-3 h-3 -mb-1',
                      sortKey === col.key && sortDir === 'asc'
                        ? 'text-indigo-500'
                        : 'text-slate-300',
                    ]"
                  />
                  <ChevronDown
                    :class="[
                      'w-3 h-3',
                      sortKey === col.key && sortDir === 'desc'
                        ? 'text-indigo-500'
                        : 'text-slate-300',
                    ]"
                  />
                </span>
              </div>
            </th>
          </tr>
        </thead>
        <tbody>
          <!-- Loading skeleton -->
          <template v-if="loading">
            <tr v-for="i in pageSize" :key="i" class="border-b border-slate-50">
              <td v-for="col in columns" :key="col.key" class="px-5 py-3.5">
                <div
                  class="h-4 bg-slate-100 rounded animate-pulse"
                  :style="{ width: Math.random() * 40 + 40 + '%' }"
                />
              </td>
            </tr>
          </template>

          <!-- Empty state -->
          <tr v-else-if="paginated.length === 0">
            <td :colspan="columns.length" class="px-5 py-12 text-center text-slate-400">
              <div class="flex flex-col items-center gap-2">
                <div class="w-12 h-12 rounded-full bg-slate-100 flex items-center justify-center">
                  <Search class="w-5 h-5 text-slate-300" />
                </div>
                <p class="font-medium">No results found</p>
                <p class="text-xs">Try adjusting your search</p>
              </div>
            </td>
          </tr>

          <!-- Data rows -->
          <tr
            v-else
            v-for="(row, idx) in paginated"
            :key="idx"
            class="border-b border-slate-50 hover:bg-indigo-50/30 transition-colors"
          >
            <td v-for="col in columns" :key="col.key" class="px-5 py-3.5 text-slate-700">
              <slot :name="`cell-${col.key}`" :row="row" :value="row[col.key]">
                {{ row[col.key] }}
              </slot>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- Pagination -->
    <div
      class="flex items-center justify-between px-5 py-3.5 border-t border-slate-100 bg-slate-50/50"
    >
      <p class="text-xs text-slate-500">
        Showing {{ Math.min((currentPage - 1) * pageSize + 1, sorted.length) }}–{{
          Math.min(currentPage * pageSize, sorted.length)
        }}
        of {{ sorted.length }} results
      </p>
      <div class="flex items-center gap-1">
        <button
          :disabled="currentPage === 1"
          class="p-1.5 rounded-lg text-slate-500 hover:bg-slate-200 disabled:opacity-40 disabled:cursor-not-allowed transition-colors"
          @click="currentPage--"
        >
          <ChevronLeft class="w-4 h-4" />
        </button>
        <button
          v-for="p in pages.slice(Math.max(0, currentPage - 3), currentPage + 2)"
          :key="p"
          :class="[
            'w-7 h-7 rounded-lg text-xs font-medium transition-colors',
            p === currentPage ? 'bg-indigo-600 text-white' : 'text-slate-600 hover:bg-slate-200',
          ]"
          @click="currentPage = p"
        >
          {{ p }}
        </button>
        <button
          :disabled="currentPage === totalPages || totalPages === 0"
          class="p-1.5 rounded-lg text-slate-500 hover:bg-slate-200 disabled:opacity-40 disabled:cursor-not-allowed transition-colors"
          @click="currentPage++"
        >
          <ChevronRight class="w-4 h-4" />
        </button>
      </div>
    </div>
  </div>
</template>
