import api from './api.js'

// ── Inventory Items ───────────────────────────────────────────────────────
export const inventoryService = {
  list:       (params = {}) => api.get('/inventory/items', { params }),
  get:        (id)          => api.get(`/inventory/items/${id}`),
  create:     (data)        => api.post('/inventory/items', data),
  update:     (id, data)    => api.put(`/inventory/items/${id}`, data),
  delete:     (id)          => api.delete(`/inventory/items/${id}`),
  getStock:   (id)          => api.get(`/inventory/items/${id}/stock`),
  getLowStock:()            => api.get('/inventory/items/low-stock'),
}

// ── Categories ────────────────────────────────────────────────────────────
export const categoryService = {
  list:   (params = {}) => api.get('/categories', { params }),
  tree:   ()            => api.get('/categories/tree'),
  get:    (id)          => api.get(`/categories/${id}`),
  create: (data)        => api.post('/categories', data),
  update: (id, data)    => api.put(`/categories/${id}`, data),
  delete: (id)          => api.delete(`/categories/${id}`),
}

// ── Stock ─────────────────────────────────────────────────────────────────
export const stockService = {
  list:         (params = {})       => api.get('/inventory/stocks', { params }),
  adjust:       (itemId, data)      => api.post(`/inventory/stocks/${itemId}/adjust`, data),
  transfer:     (data)              => api.post('/inventory/stocks/transfer', data),
  transactions: (params = {})       => api.get('/inventory/stocks/transactions', { params }),
}

// ── Vendors ───────────────────────────────────────────────────────────────
export const vendorService = {
  list:   (params = {}) => api.get('/vendors', { params }),
  get:    (id)          => api.get(`/vendors/${id}`),
  create: (data)        => api.post('/vendors', data),
  update: (id, data)    => api.put(`/vendors/${id}`, data),
  delete: (id)          => api.delete(`/vendors/${id}`),
  stats:  (id)          => api.get(`/vendors/${id}/stats`),
}

// ── Purchase Requisitions ─────────────────────────────────────────────────
export const requisitionService = {
  list:    (params = {}) => api.get('/purchase/requisitions', { params }),
  get:     (id)          => api.get(`/purchase/requisitions/${id}`),
  create:  (data)        => api.post('/purchase/requisitions', data),
  delete:  (id)          => api.delete(`/purchase/requisitions/${id}`),
  submit:  (id)          => api.post(`/purchase/requisitions/${id}/submit`),
  approve: (id, data={}) => api.post(`/purchase/requisitions/${id}/approve`, data),
  reject:  (id, data)    => api.post(`/purchase/requisitions/${id}/reject`, data),
}

// ── Quotations ────────────────────────────────────────────────────────────
export const quotationService = {
  list:    (params = {}) => api.get('/quotations', { params }),
  get:     (id)          => api.get(`/quotations/${id}`),
  create:  (data)        => api.post('/quotations', data),
  delete:  (id)          => api.delete(`/quotations/${id}`),
  approve: (id, data={}) => api.post(`/quotations/${id}/approve`, data),
}

// ── Purchase Orders ───────────────────────────────────────────────────────
export const purchaseOrderService = {
  list:         (params = {})          => api.get('/purchase/orders', { params }),
  get:          (id)                   => api.get(`/purchase/orders/${id}`),
  create:       (data)                 => api.post('/purchase/orders', data),
  delete:       (id)                   => api.delete(`/purchase/orders/${id}`),
  updateStatus: (id, status, data={})  => api.post(`/purchase/orders/${id}/status`, { status, ...data }),
}

// ── Material Inward ───────────────────────────────────────────────────────
export const materialInwardService = {
  list:   (params = {}) => api.get('/material/inwards', { params }),
  get:    (id)          => api.get(`/material/inwards/${id}`),
  create: (data)        => api.post('/material/inwards', data),
  delete: (id)          => api.delete(`/material/inwards/${id}`),
  accept: (id, data={}) => api.post(`/material/inwards/${id}/accept`, data),
}

// ── Material Maintenance ──────────────────────────────────────────────────
export const maintenanceService = {
  list:     (params = {})  => api.get('/material/maintenance', { params }),
  upcoming: (days = 7)     => api.get('/material/maintenance/upcoming', { params: { days } }),
  get:      (id)           => api.get(`/material/maintenance/${id}`),
  create:   (data)         => api.post('/material/maintenance', data),
  update:   (id, data)     => api.put(`/material/maintenance/${id}`, data),
  delete:   (id)           => api.delete(`/material/maintenance/${id}`),
}

// ── Stock Verification ────────────────────────────────────────────────────
export const stockVerificationService = {
  list:         (params = {})    => api.get('/stock/verifications', { params }),
  get:          (id)             => api.get(`/stock/verifications/${id}`),
  create:       (data)           => api.post('/stock/verifications', data),
  delete:       (id)             => api.delete(`/stock/verifications/${id}`),
  recordCounts: (id, counts)     => api.post(`/stock/verifications/${id}/counts`, { counts }),
  complete:     (id)             => api.post(`/stock/verifications/${id}/complete`),
  approve:      (id, data={})    => api.post(`/stock/verifications/${id}/approve`, data),
}

// ── Invoices ──────────────────────────────────────────────────────────────
export const invoiceService = {
  list:    (params = {}) => api.get('/invoices', { params }),
  get:     (id)          => api.get(`/invoices/${id}`),
  create:  (data)        => api.post('/invoices', data),
  delete:  (id)          => api.delete(`/invoices/${id}`),
  approve: (id, data={}) => api.post(`/invoices/${id}/approve`, data),
  payment: (id, data)    => api.post(`/invoices/${id}/payment`, data),
}

// ── Bills ─────────────────────────────────────────────────────────────────
export const billService = {
  list:    (params = {}) => api.get('/bills', { params }),
  get:     (id)          => api.get(`/bills/${id}`),
  create:  (data)        => api.post('/bills', data),
  delete:  (id)          => api.delete(`/bills/${id}`),
  payment: (id, data)    => api.post(`/bills/${id}/payment`, data),
}

// ── Budget ────────────────────────────────────────────────────────────────
export const budgetService = {
  list:   (params = {}) => api.get('/budgets', { params }),
  get:    (id)          => api.get(`/budgets/${id}`),
  create: (data)        => api.post('/budgets', data),
  update: (id, data)    => api.put(`/budgets/${id}`, data),
  delete: (id)          => api.delete(`/budgets/${id}`),
}

// ── Advance Requests ──────────────────────────────────────────────────────
export const advanceRequestService = {
  list:    (params = {}) => api.get('/advance-requests', { params }),
  get:     (id)          => api.get(`/advance-requests/${id}`),
  create:  (data)        => api.post('/advance-requests', data),
  delete:  (id)          => api.delete(`/advance-requests/${id}`),
  approve: (id, data={}) => api.post(`/advance-requests/${id}/approve`, data),
  reject:  (id, data)    => api.post(`/advance-requests/${id}/reject`, data),
  payment: (id, data)    => api.post(`/advance-requests/${id}/payment`, data),
}

// ── Dashboard ─────────────────────────────────────────────────────────────
export const dashboardService = {
  stats:              ()           => api.get('/dashboard/stats'),
  lowStockAlerts:     ()           => api.get('/dashboard/low-stock-alerts'),
  recentTransactions: (limit = 10) => api.get('/dashboard/recent-transactions', { params: { limit } }),
  monthlyTrend:       (months = 6) => api.get('/dashboard/monthly-trend', { params: { months } }),
  categoryStock:      ()           => api.get('/dashboard/category-stock'),
  procurementSummary: ()           => api.get('/dashboard/procurement-summary'),
}

// ── Reports ───────────────────────────────────────────────────────────────
export const reportService = {
  stock:          (params = {}) => api.get('/reports/stock', { params }),
  purchaseOrders: (params = {}) => api.get('/reports/purchase-orders', { params }),
  vendors:        (params = {}) => api.get('/reports/vendors', { params }),
  transactions:   (params = {}) => api.get('/reports/transactions', { params }),
  budget:         (params = {}) => api.get('/reports/budget', { params }),
}

// ── Notifications ─────────────────────────────────────────────────────────
export const notificationService = {
  list:       (params = {}) => api.get('/notifications', { params }),
  markRead:   (id)          => api.post(`/notifications/${id}/read`),
  markAllRead:()            => api.post('/notifications/read-all'),
  delete:     (id)          => api.delete(`/notifications/${id}`),
}

// ── Users ─────────────────────────────────────────────────────────────────
export const userService = {
  list:   (params = {}) => api.get('/users', { params }),
  get:    (id)          => api.get(`/users/${id}`),
  create: (data)        => api.post('/users', data),
  update: (id, data)    => api.put(`/users/${id}`, data),
  delete: (id)          => api.delete(`/users/${id}`),
}
