package inventory.service.backend

/**
 * URL Mappings — RESTful API routes.
 * IMPORTANT: Specific/static routes MUST be declared before parameterised ($id) routes
 * to prevent Grails matching "/items/low-stock" as id="low-stock".
 */
class UrlMappings {

    static mappings = {

        // ─── Authentication ───────────────────────────────────────────────
        post   '/api/auth/login'           (controller: 'auth', action: 'login')
        post   '/api/auth/logout'          (controller: 'auth', action: 'logout')
        post   '/api/auth/refresh'         (controller: 'auth', action: 'refresh')
        get    '/api/auth/me'              (controller: 'auth', action: 'me')
        post   '/api/auth/change-password' (controller: 'auth', action: 'changePassword')

        // ─── Users ────────────────────────────────────────────────────────
        get    '/api/users'     (controller: 'user', action: 'index')
        post   '/api/users'     (controller: 'user', action: 'save')
        get    '/api/users/$id' (controller: 'user', action: 'show')
        put    '/api/users/$id' (controller: 'user', action: 'update')
        delete '/api/users/$id' (controller: 'user', action: 'delete')

        // ─── Categories ───────────────────────────────────────────────────
        get    '/api/categories'      (controller: 'category', action: 'index')
        get    '/api/categories/tree' (controller: 'category', action: 'tree')   // static BEFORE $id
        post   '/api/categories'      (controller: 'category', action: 'save')
        get    '/api/categories/$id'  (controller: 'category', action: 'show')
        put    '/api/categories/$id'  (controller: 'category', action: 'update')
        delete '/api/categories/$id'  (controller: 'category', action: 'delete')

        // ─── Inventory Items (Inventory Master) ───────────────────────────
        get    '/api/inventory/items'           (controller: 'inventoryItem', action: 'index')
        get    '/api/inventory/items/low-stock' (controller: 'inventoryItem', action: 'lowStock') // static BEFORE $id
        post   '/api/inventory/items'           (controller: 'inventoryItem', action: 'save')
        get    '/api/inventory/items/$id/stock' (controller: 'inventoryItem', action: 'stock')
        get    '/api/inventory/items/$id'       (controller: 'inventoryItem', action: 'show')
        put    '/api/inventory/items/$id'       (controller: 'inventoryItem', action: 'update')
        delete '/api/inventory/items/$id'       (controller: 'inventoryItem', action: 'delete')

        // ─── Stock Management ─────────────────────────────────────────────
        get  '/api/inventory/stocks'              (controller: 'stock', action: 'index')
        get  '/api/inventory/stocks/transactions' (controller: 'stock', action: 'transactions') // static BEFORE $id
        post '/api/inventory/stocks/transfer'     (controller: 'stock', action: 'transfer')     // static BEFORE $id
        post '/api/inventory/stocks/$id/adjust'   (controller: 'stock', action: 'adjust')

        // ─── Vendors ──────────────────────────────────────────────────────
        get    '/api/vendors'           (controller: 'vendor', action: 'index')
        post   '/api/vendors'           (controller: 'vendor', action: 'save')
        get    '/api/vendors/$id/stats' (controller: 'vendor', action: 'stats')  // static sub-path BEFORE bare $id
        get    '/api/vendors/$id'       (controller: 'vendor', action: 'show')
        put    '/api/vendors/$id'       (controller: 'vendor', action: 'update')
        delete '/api/vendors/$id'       (controller: 'vendor', action: 'delete')

        // ─── Purchase Requisitions ────────────────────────────────────────
        get    '/api/purchase/requisitions'                (controller: 'purchaseRequisition', action: 'index')
        post   '/api/purchase/requisitions'                (controller: 'purchaseRequisition', action: 'save')
        post   '/api/purchase/requisitions/$id/submit'     (controller: 'purchaseRequisition', action: 'submit')
        post   '/api/purchase/requisitions/$id/approve'    (controller: 'purchaseRequisition', action: 'approve')
        post   '/api/purchase/requisitions/$id/reject'     (controller: 'purchaseRequisition', action: 'reject')
        get    '/api/purchase/requisitions/$id'            (controller: 'purchaseRequisition', action: 'show')
        delete '/api/purchase/requisitions/$id'            (controller: 'purchaseRequisition', action: 'delete')

        // ─── Quotations ───────────────────────────────────────────────────
        get    '/api/quotations'             (controller: 'quotation', action: 'index')
        post   '/api/quotations'             (controller: 'quotation', action: 'save')
        post   '/api/quotations/$id/approve' (controller: 'quotation', action: 'approve')
        get    '/api/quotations/$id'         (controller: 'quotation', action: 'show')
        delete '/api/quotations/$id'         (controller: 'quotation', action: 'delete')

        // ─── Purchase Orders ──────────────────────────────────────────────
        get    '/api/purchase/orders'              (controller: 'purchaseOrder', action: 'index')
        post   '/api/purchase/orders'              (controller: 'purchaseOrder', action: 'save')
        post   '/api/purchase/orders/$id/status'   (controller: 'purchaseOrder', action: 'updateStatus')
        get    '/api/purchase/orders/$id'          (controller: 'purchaseOrder', action: 'show')
        delete '/api/purchase/orders/$id'          (controller: 'purchaseOrder', action: 'delete')

        // ─── Material Inward ──────────────────────────────────────────────
        get    '/api/material/inwards'            (controller: 'materialInward', action: 'index')
        post   '/api/material/inwards'            (controller: 'materialInward', action: 'save')
        post   '/api/material/inwards/$id/accept' (controller: 'materialInward', action: 'accept')
        get    '/api/material/inwards/$id'        (controller: 'materialInward', action: 'show')
        delete '/api/material/inwards/$id'        (controller: 'materialInward', action: 'delete')

        // ─── Material Maintenance ─────────────────────────────────────────
        get    '/api/material/maintenance'          (controller: 'materialMaintenance', action: 'index')
        get    '/api/material/maintenance/upcoming' (controller: 'materialMaintenance', action: 'upcoming') // static BEFORE $id
        post   '/api/material/maintenance'          (controller: 'materialMaintenance', action: 'save')
        get    '/api/material/maintenance/$id'      (controller: 'materialMaintenance', action: 'show')
        put    '/api/material/maintenance/$id'      (controller: 'materialMaintenance', action: 'update')
        delete '/api/material/maintenance/$id'      (controller: 'materialMaintenance', action: 'delete')

        // ─── Stock Verification ───────────────────────────────────────────
        get    '/api/stock/verifications'                  (controller: 'stockVerification', action: 'index')
        post   '/api/stock/verifications'                  (controller: 'stockVerification', action: 'save')
        post   '/api/stock/verifications/$id/counts'       (controller: 'stockVerification', action: 'counts')
        post   '/api/stock/verifications/$id/complete'     (controller: 'stockVerification', action: 'complete')
        post   '/api/stock/verifications/$id/approve'      (controller: 'stockVerification', action: 'approve')
        get    '/api/stock/verifications/$id'              (controller: 'stockVerification', action: 'show')
        delete '/api/stock/verifications/$id'              (controller: 'stockVerification', action: 'delete')

        // ─── Invoices ─────────────────────────────────────────────────────
        get    '/api/invoices'                (controller: 'invoice', action: 'index')
        post   '/api/invoices'                (controller: 'invoice', action: 'save')
        post   '/api/invoices/$id/approve'    (controller: 'invoice', action: 'approve')
        post   '/api/invoices/$id/payment'    (controller: 'invoice', action: 'payment')
        get    '/api/invoices/$id'            (controller: 'invoice', action: 'show')
        delete '/api/invoices/$id'            (controller: 'invoice', action: 'delete')

        // ─── Bills ────────────────────────────────────────────────────────
        get    '/api/bills'               (controller: 'bill', action: 'index')
        post   '/api/bills'               (controller: 'bill', action: 'save')
        post   '/api/bills/$id/payment'   (controller: 'bill', action: 'payment')
        get    '/api/bills/$id'           (controller: 'bill', action: 'show')
        delete '/api/bills/$id'           (controller: 'bill', action: 'delete')

        // ─── Budget ───────────────────────────────────────────────────────
        get    '/api/budgets'     (controller: 'budget', action: 'index')
        post   '/api/budgets'     (controller: 'budget', action: 'save')
        get    '/api/budgets/$id' (controller: 'budget', action: 'show')
        put    '/api/budgets/$id' (controller: 'budget', action: 'update')
        delete '/api/budgets/$id' (controller: 'budget', action: 'delete')

        // ─── Advance Requests ─────────────────────────────────────────────
        get    '/api/advance-requests'                (controller: 'advanceRequest', action: 'index')
        post   '/api/advance-requests'                (controller: 'advanceRequest', action: 'save')
        post   '/api/advance-requests/$id/approve'    (controller: 'advanceRequest', action: 'approve')
        post   '/api/advance-requests/$id/reject'     (controller: 'advanceRequest', action: 'reject')
        post   '/api/advance-requests/$id/payment'    (controller: 'advanceRequest', action: 'payment')
        get    '/api/advance-requests/$id'            (controller: 'advanceRequest', action: 'show')
        delete '/api/advance-requests/$id'            (controller: 'advanceRequest', action: 'delete')

        // ─── Dashboard ────────────────────────────────────────────────────
        get '/api/dashboard/stats'               (controller: 'dashboard', action: 'stats')
        get '/api/dashboard/low-stock-alerts'    (controller: 'dashboard', action: 'lowStockAlerts')
        get '/api/dashboard/recent-transactions' (controller: 'dashboard', action: 'recentTransactions')
        get '/api/dashboard/monthly-trend'       (controller: 'dashboard', action: 'monthlyTrend')
        get '/api/dashboard/category-stock'      (controller: 'dashboard', action: 'categoryStock')
        get '/api/dashboard/procurement-summary' (controller: 'dashboard', action: 'procurementSummary')

        // ─── Reports ──────────────────────────────────────────────────────
        get '/api/reports/stock'           (controller: 'report', action: 'stock')
        get '/api/reports/purchase-orders' (controller: 'report', action: 'purchaseOrders')
        get '/api/reports/vendors'         (controller: 'report', action: 'vendors')
        get '/api/reports/transactions'    (controller: 'report', action: 'transactions')
        get '/api/reports/budget'          (controller: 'report', action: 'budget')

        // ─── Notifications ────────────────────────────────────────────────
        get    '/api/notifications'              (controller: 'notification', action: 'index')
        post   '/api/notifications/read-all'     (controller: 'notification', action: 'readAll')   // static BEFORE $id
        post   '/api/notifications/$id/read'     (controller: 'notification', action: 'markRead')
        delete '/api/notifications/$id'          (controller: 'notification', action: 'delete')

        // ─── Default / Error routes ───────────────────────────────────────
        "/$controller/$action?/$id?(.$format)?" {
            constraints {}
        }

        "/"(view: "/index")
        "500"(view: '/error')
        "404"(view: '/notFound')
    }
}
