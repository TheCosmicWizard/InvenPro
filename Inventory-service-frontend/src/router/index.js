import { createRouter, createWebHistory } from 'vue-router'
import AppLayout from '@/components/layout/AppLayout.vue'

// GenericView handles all modules that share the same list/table pattern
const Generic = () => import('@/views/GenericView.vue')

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/login',
      name: 'login',
      component: () => import('@/views/LoginView.vue'),
      meta: { public: true },
    },
    {
      path: '/',
      component: AppLayout,
      meta: { requiresAuth: true },
      children: [
        { path: '', name: 'dashboard', component: () => import('@/views/DashboardView.vue') },
        { path: 'inventory', name: 'inventory', component: () => import('@/views/InventoryView.vue') },
        { path: 'stock', name: 'stock', component: () => import('@/views/StockView.vue') },
        { path: 'vendors', name: 'vendors', component: () => import('@/views/VendorView.vue') },
        { path: 'purchase-orders', name: 'purchase-orders', component: () => import('@/views/PurchaseOrderView.vue') },
        { path: 'reports', name: 'reports', component: () => import('@/views/ReportsView.vue') },
        { path: 'notifications', name: 'notifications', component: () => import('@/views/NotificationsView.vue') },
        { path: 'users', name: 'users', component: () => import('@/views/UsersView.vue') },
        { path: 'settings', name: 'settings', component: () => import('@/views/SettingsView.vue') },
        // Generic API-connected views
        { path: 'stock-verification', name: 'stock-verification', component: Generic },
        { path: 'material-inward', name: 'material-inward', component: Generic },
        { path: 'material-maintenance', name: 'material-maintenance', component: Generic },
        { path: 'purchase-requisition', name: 'purchase-requisition', component: Generic },
        { path: 'quotations', name: 'quotations', component: Generic },
        { path: 'advance-request', name: 'advance-request', component: Generic },
        { path: 'budget', name: 'budget', component: Generic },
        { path: 'invoice', name: 'invoice', component: Generic },
        { path: 'bills', name: 'bills', component: Generic },
      ],
    },
    { path: '/:pathMatch(.*)*', redirect: '/' },
  ],
  scrollBehavior() {
    return { top: 0 }
  },
})

// Auth guard
router.beforeEach((to) => {
  const token = localStorage.getItem('token')
  if (to.meta.requiresAuth && !token) {
    return { name: 'login', query: { redirect: to.fullPath } }
  }
  if (to.name === 'login' && token) {
    return { name: 'dashboard' }
  }
})

export default router
