<script setup>
defineProps({
  pagination: { type: Object,  required: true },
  loading:    { type: Boolean, default: false  },
})
const emit = defineEmits(['prev', 'next'])
</script>

<template>
  <div
    v-if="!loading && pagination.totalPages > 1"
    class="flex items-center justify-between bg-white rounded-2xl px-5 py-3 shadow-sm border border-slate-100"
  >
    <p class="text-sm text-slate-500">
      Page {{ pagination.page }} of {{ pagination.totalPages }}
      <span v-if="pagination.total"> ({{ pagination.total }} records)</span>
    </p>
    <div class="flex gap-2">
      <button
        @click="emit('prev')"
        :disabled="!pagination.hasPrev"
        class="px-3 py-1.5 text-sm border border-slate-200 rounded-lg disabled:opacity-40 hover:bg-slate-50 transition-colors"
      >
        Previous
      </button>
      <button
        @click="emit('next')"
        :disabled="!pagination.hasNext"
        class="px-3 py-1.5 text-sm border border-slate-200 rounded-lg disabled:opacity-40 hover:bg-slate-50 transition-colors"
      >
        Next
      </button>
    </div>
  </div>
</template>
