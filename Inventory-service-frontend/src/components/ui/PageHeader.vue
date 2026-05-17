<script setup>
defineProps({
  title: String,
  subtitle: String,
  icon: Object,
  iconBg: { type: String, default: 'from-indigo-500 to-indigo-600' },
})
</script>

<template>
  <div class="flex items-center justify-between mb-6">
    <div class="flex items-center gap-4">
      <div
        v-if="icon"
        :class="[
          'w-12 h-12 rounded-2xl bg-gradient-to-br flex items-center justify-center shadow-lg',
          iconBg,
        ]"
      >
        <component :is="icon" class="w-6 h-6 text-white" />
      </div>
      <div>
        <h1 class="text-2xl font-bold text-slate-800">{{ title }}</h1>
        <p v-if="subtitle" class="text-sm text-slate-500 mt-0.5">{{ subtitle }}</p>
      </div>
    </div>
    <div class="flex items-center gap-3">
      <slot />
    </div>
  </div>
</template>
