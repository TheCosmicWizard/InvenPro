/**
 * useApi — reusable composable for API calls with loading/error state.
 */
import { ref, reactive } from 'vue'

/**
 * Simple one-shot API call wrapper with loading + error state.
 */
export function useApi() {
  const loading = ref(false)
  const error   = ref(null)

  async function call(fn, ...args) {
    loading.value = true
    error.value   = null
    try {
      return await fn(...args)
    } catch (err) {
      error.value = err.message || 'An error occurred'
      throw err
    } finally {
      loading.value = false
    }
  }

  return { loading, error, call }
}

/**
 * Paginated API composable — manages items, pagination, search, and filters.
 * Eliminates stale data by always fetching fresh from the backend.
 */
export function usePaginatedApi(fetchFn) {
  const items   = ref([])
  const loading = ref(false)
  const error   = ref(null)

  const pagination = reactive({
    page      : 1,
    pageSize  : 10,
    total     : 0,
    totalPages: 0,
    hasNext   : false,
    hasPrev   : false,
  })

  const search  = ref('')
  const filters = reactive({})

  async function fetch(extraParams = {}) {
    loading.value = true
    error.value   = null
    try {
      const params = {
        page    : pagination.page,
        pageSize: pagination.pageSize,
        search  : search.value || undefined,
        ...filters,
        ...extraParams,
      }
      // Remove undefined keys to keep URL clean
      Object.keys(params).forEach(k => params[k] === undefined && delete params[k])

      const res = await fetchFn(params)
      if (res?.success) {
        items.value = res.data || []
        if (res.meta) {
          pagination.total      = res.meta.total      ?? 0
          pagination.totalPages = res.meta.totalPages ?? 0
          pagination.hasNext    = res.meta.hasNext    ?? false
          pagination.hasPrev    = res.meta.hasPrev    ?? false
        }
      }
    } catch (err) {
      error.value = err.message || 'Failed to load data'
      items.value = []
    } finally {
      loading.value = false
    }
  }

  function nextPage() {
    if (pagination.hasNext) { pagination.page++; fetch() }
  }

  function prevPage() {
    if (pagination.hasPrev) { pagination.page--; fetch() }
  }

  function goToPage(p) {
    pagination.page = p
    fetch()
  }

  function setSearch(q) {
    search.value    = q
    pagination.page = 1
    fetch()
  }

  function setFilter(key, value) {
    filters[key]    = value
    pagination.page = 1
    fetch()
  }

  function reset() {
    pagination.page = 1
    search.value    = ''
    Object.keys(filters).forEach(k => delete filters[k])
    fetch()
  }

  return {
    items, loading, error, pagination, search, filters,
    fetch, nextPage, prevPage, goToPage, setSearch, setFilter, reset,
  }
}
