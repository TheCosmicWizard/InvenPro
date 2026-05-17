<script setup>
import { TrendingUp, TrendingDown } from 'lucide-vue-next'

defineProps({
  title: String,
  value: [String, Number],
  change: String,
  changeType: { type: String, default: 'up' }, // 'up' | 'down' | 'neutral'
  icon: Object,
  iconBg: { type: String, default: 'from-indigo-500 to-indigo-600' },
  subtitle: String,
})
</script>

<template>
  <div class="bg-white rounded-2xl p-5 shadow-sm border border-slate-100 card-hover group">
    <div class="flex items-start justify-between">
      <div class="flex-1">
        <p class="text-sm font-medium text-slate-500 mb-1">{{ title }}</p>
        <p class="text-2xl font-bold text-slate-800 mb-1">{{ value }}</p>
        <div v-if="change" class="flex items-center gap-1">
          <TrendingUp v-if="changeType === 'up'" class="w-3.5 h-3.5 text-emerald-500" />
          <TrendingDown v-else-if="changeType === 'down'" class="w-3.5 h-3.5 text-red-500" />
          <span
            :class="[
              'text-xs font-medium',
              changeType === 'up'
                ? 'text-emerald-600'
                : changeType === 'down'
                  ? 'text-red-600'
                  : 'text-slate-500',
            ]"
            >{{ change }}</span
          >
          <span v-if="subtitle" class="text-xs text-slate-400">{{ subtitle }}</span>
        </div>
      </div>
      <div
        :class="[
          'w-12 h-12 rounded-2xl bg-gradient-to-br flex items-center justify-center shadow-lg group-hover:scale-110 transition-transform duration-300',
          iconBg,
        ]"
      >
        <component :is="icon" class="w-6 h-6 text-white" />
      </div>
    </div>
  </div>
</template>
