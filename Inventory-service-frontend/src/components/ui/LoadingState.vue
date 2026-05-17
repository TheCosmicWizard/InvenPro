<script setup>
import { Loader2, AlertCircle } from 'lucide-vue-next'

defineProps({
  loading: { type: Boolean, default: false },
  error:   { type: String,  default: null  },
  label:   { type: String,  default: 'Loading...' },
})
const emit = defineEmits(['retry'])
</script>

<template>
  <div
    v-if="loading"
    class="flex items-center justify-center py-16 bg-white rounded-2xl border border-slate-100"
  >
    <Loader2 class="w-6 h-6 text-indigo-500 animate-spin" />
    <span class="ml-2 text-slate-500 text-sm">{{ label }}</span>
  </div>

  <div
    v-else-if="error"
    class="bg-red-50 border border-red-200 rounded-2xl p-6 flex items-center gap-3"
  >
    <AlertCircle class="w-5 h-5 text-red-600 shrink-0" />
    <p class="text-red-700 text-sm flex-1">{{ error }}</p>
    <button
      @click="emit('retry')"
      class="px-3 py-1.5 bg-red-600 text-white rounded-lg text-xs hover:bg-red-700 transition-colors"
    >
      Retry
    </button>
  </div>
</template>
