package inventory.service.backend

import grails.gorm.transactions.Transactional

/**
 * DashboardService - analytics and summary statistics for the dashboard.
 * Optimised: uses aggregate HQL queries instead of N+1 per-item lookups.
 */
@Transactional(readOnly = true)
class DashboardService {

    Map getStats() {
        long totalItems      = InventoryItem.countByDeletedAndActive(false, true)
        long lowStockItems   = getLowStockCount()
        long totalCategories = Category.countByDeleted(false)
        long totalVendors    = Vendor.countByDeletedAndStatus(false, 'ACTIVE')

        long pendingPOs          = PurchaseOrder.countByDeletedAndStatus(false, 'APPROVED')
        long pendingRequisitions = PurchaseRequisition.countByDeletedAndStatus(false, 'SUBMITTED')
        long pendingInvoices     = Invoice.countByDeletedAndStatus(false, 'PENDING')
        long pendingBills        = Bill.countByDeletedAndStatus(false, 'UNPAID')

        BigDecimal totalInventoryValue = calculateInventoryValue()
        BigDecimal pendingPayments     = calculatePendingPayments()
        BigDecimal monthlyPurchases    = calculateMonthlyPurchases()

        long pendingVerifications = StockVerification.countByDeletedAndStatus(false, 'PENDING')
        long upcomingMaintenance  = getUpcomingMaintenanceCount()

        [
            inventory: [
                totalItems     : totalItems,
                lowStockItems  : lowStockItems,
                totalCategories: totalCategories,
                totalValue     : totalInventoryValue
            ],
            vendors: [
                total : totalVendors,
                active: totalVendors
            ],
            procurement: [
                pendingPOs         : pendingPOs,
                pendingRequisitions: pendingRequisitions,
                pendingInvoices    : pendingInvoices,
                pendingBills       : pendingBills,
                pendingPayments    : pendingPayments,
                monthlyPurchases   : monthlyPurchases
            ],
            operations: [
                pendingVerifications: pendingVerifications,
                upcomingMaintenance : upcomingMaintenance
            ]
        ]
    }

    /**
     * Low stock alerts — single JOIN query, no N+1.
     */
    List<Map> getLowStockAlerts() {
        List results = InventoryItem.executeQuery('''
            SELECT i, se
            FROM InventoryItem i
            JOIN StockEntry se ON se.inventoryItem = i
            WHERE i.deleted = false
              AND i.active  = true
              AND i.reorderLevel IS NOT NULL
              AND se.currentQuantity <= i.reorderLevel
            ORDER BY (i.reorderLevel - se.currentQuantity) DESC
        ''')

        results.collect { row ->
            InventoryItem item  = row[0] as InventoryItem
            StockEntry    stock = row[1] as StockEntry
            [
                itemId      : item.id,
                itemCode    : item.itemCode,
                itemName    : item.name,
                unit        : item.unit,
                currentStock: stock?.currentQuantity ?: 0,
                reorderLevel: item.reorderLevel,
                shortage    : item.reorderLevel - (stock?.currentQuantity ?: 0)
            ]
        }
    }

    List<Map> getRecentTransactions(int limit = 10) {
        StockTransaction.createCriteria().list(max: limit) {
            order('dateCreated', 'desc')
        }.collect { tx ->
            [
                id             : tx.id,
                itemCode       : tx.inventoryItem?.itemCode,
                itemName       : tx.inventoryItem?.name,
                transactionType: tx.transactionType,
                quantity       : tx.quantity,
                referenceNumber: tx.referenceNumber,
                dateCreated    : tx.dateCreated
            ]
        }
    }

    List<Map> getMonthlyPurchaseTrend(int months = 6) {
        (0..<months).collect { i ->
            Calendar cal = Calendar.getInstance()
            cal.add(Calendar.MONTH, -i)
            cal.set(Calendar.DAY_OF_MONTH, 1)
            cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0);      cal.set(Calendar.MILLISECOND, 0)
            Date startDate = cal.getTime()

            cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH))
            cal.set(Calendar.HOUR_OF_DAY, 23); cal.set(Calendar.MINUTE, 59)
            cal.set(Calendar.SECOND, 59)
            Date endDate = cal.getTime()

            int year  = cal.get(Calendar.YEAR)
            int month = cal.get(Calendar.MONTH) + 1

            def row = PurchaseOrder.executeQuery(
                'SELECT COUNT(p), SUM(p.totalAmount) FROM PurchaseOrder p ' +
                'WHERE p.deleted = false AND p.poDate BETWEEN :s AND :e',
                [s: startDate, e: endDate]
            )[0]

            [
                year : year,
                month: month,
                label: "${year}-${String.format('%02d', month)}",
                total: row[1] ?: 0,
                count: row[0] ?: 0
            ]
        }.reverse()
    }

    /**
     * Category stock — single GROUP BY query, no N+1.
     */
    List<Map> getCategoryWiseStock() {
        List results = Category.executeQuery('''
            SELECT c.id, c.name,
                   COUNT(DISTINCT i.id),
                   SUM(COALESCE(se.currentQuantity, 0) * COALESCE(i.unitPrice, 0))
            FROM Category c
            LEFT JOIN InventoryItem i  ON i.category = c AND i.deleted = false
            LEFT JOIN StockEntry   se ON se.inventoryItem = i
            WHERE c.deleted = false
            GROUP BY c.id, c.name
            ORDER BY c.name
        ''')

        results.collect { row ->
            [
                categoryId  : row[0],
                categoryName: row[1],
                itemCount   : row[2] ?: 0,
                totalValue  : row[3] ?: 0
            ]
        }
    }

    Map getProcurementSummary() {
        Date startOfMonth = getStartOfMonth()
        Date now          = new Date()

        def row = PurchaseOrder.executeQuery(
            'SELECT COUNT(p) FROM PurchaseOrder p ' +
            'WHERE p.deleted = false AND p.poDate BETWEEN :s AND :e',
            [s: startOfMonth, e: now]
        )[0]

        long receivedPOs = PurchaseOrder.countByDeletedAndStatus(false, 'RECEIVED')
        long pendingPOs  = PurchaseOrder.countByDeletedAndStatusInList(false, ['APPROVED', 'SENT', 'PARTIAL'])

        [
            thisMonth: [newPOs: row ?: 0],
            overall  : [received: receivedPOs, pending: pendingPOs]
        ]
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private long getLowStockCount() {
        def result = InventoryItem.executeQuery('''
            SELECT COUNT(i)
            FROM InventoryItem i
            JOIN StockEntry se ON se.inventoryItem = i
            WHERE i.deleted = false
              AND i.active  = true
              AND i.reorderLevel IS NOT NULL
              AND se.currentQuantity <= i.reorderLevel
        ''')
        result[0] as long ?: 0L
    }

    private BigDecimal calculateInventoryValue() {
        def result = InventoryItem.executeQuery('''
            SELECT SUM(COALESCE(se.currentQuantity, 0) * COALESCE(i.unitPrice, 0))
            FROM InventoryItem i
            LEFT JOIN StockEntry se ON se.inventoryItem = i
            WHERE i.deleted = false AND i.active = true
        ''')
        result[0] as BigDecimal ?: 0
    }

    private BigDecimal calculatePendingPayments() {
        def result = Invoice.executeQuery(
            'SELECT SUM(i.balanceAmount) FROM Invoice i ' +
            'WHERE i.deleted = false AND i.status IN (:statuses)',
            [statuses: ['PENDING', 'APPROVED', 'PARTIALLY_PAID']]
        )
        result[0] as BigDecimal ?: 0
    }

    private BigDecimal calculateMonthlyPurchases() {
        Date startOfMonth = getStartOfMonth()
        def result = PurchaseOrder.executeQuery(
            'SELECT SUM(p.totalAmount) FROM PurchaseOrder p ' +
            'WHERE p.deleted = false AND p.poDate >= :s',
            [s: startOfMonth]
        )
        result[0] as BigDecimal ?: 0
    }

    private long getUpcomingMaintenanceCount() {
        Calendar cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_MONTH, 7)
        Date cutoff = cal.getTime()
        MaterialMaintenance.createCriteria().count {
            eq('deleted', false)
            isNotNull('nextMaintenanceDate')
            le('nextMaintenanceDate', cutoff)
        }
    }

    private Date getStartOfMonth() {
        Calendar cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0);      cal.set(Calendar.MILLISECOND, 0)
        cal.getTime()
    }
}
