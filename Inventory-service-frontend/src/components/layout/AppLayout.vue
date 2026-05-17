<script setup>
import { ref } from 'vue'
import AppSidebar from './AppSidebar.vue'
import AppHeader  from './AppHeader.vue'

const sidebarCollapsed = ref(false)
const mobileOpen       = ref(false)

const toggleSidebar = () => {
  sidebarCollapsed.value = !sidebarCollapsed.value
}
</script>

<template>
  <div class="min-h-screen bg-slate-50">
    <AppSidebar
      :collapsed="sidebarCollapsed"
      :mobileOpen="mobileOpen"
      @toggle="toggleSidebar"
      @closeMobile="mobileOpen = false"
    />

    <AppHeader
      :collapsed="sidebarCollapsed"
      @toggleSidebar="toggleSidebar"
      @openMobile="mobileOpen = true"
    />

    <!--
      Use inline style for margin-left so Tailwind JIT doesn't purge
      the dynamic ml-16 / ml-64 classes. The sidebar width is 4rem (collapsed)
      or 16rem (expanded), matching the sidebar w-16 / w-64 classes.
    -->
    <main
      class="transition-all duration-300 pt-16 min-h-screen"
      :style="{ marginLeft: sidebarCollapsed ? '4rem' : '16rem' }"
    >
      <div class="p-6">
        <RouterView v-slot="{ Component }">
          <Transition name="page" mode="out-in">
            <component :is="Component" />
          </Transition>
        </RouterView>
      </div>
    </main>
  </div>
</template>

<style scoped>
.page-enter-active,
.page-leave-active {
  transition: all 0.25s cubic-bezier(0.4, 0, 0.2, 1);
}
.page-enter-from {
  opacity: 0;
  transform: translateY(12px);
}
.page-leave-to {
  opacity: 0;
  transform: translateY(-8px);
}
</style>
