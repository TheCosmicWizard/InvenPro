package inventory.service.backend

import grails.gorm.transactions.Transactional

import java.text.SimpleDateFormat

/**
 * ReportService - generates various inventory and procurement reports
 */
@Transactional(readOnly = true)
class ReportService {

    Map getStockReport(Map params) {
        Long categoryId = params.categoryId ? params.categoryId as Long : null
        String itemType = params.itemType ?: ''
        boolean lowStockOnly = params.lowStockOnly == 'true'

        def criteria = InventoryItem.createCriteria()
        List<InventoryItem> items = criteria.list {
            eq('deleted', false)
            eq('active', true)
            if (categoryId) category { eq('id', categoryId) }
            if (itemType) eq('itemType', itemType)
            order('name', 'asc')
        }

        List<Map> data = items.collect { item ->
            StockEntry stock = StockEntry.findByInventoryItem(item)
            BigDecimal currentQty = stock?.currentQuantity ?: 0
            BigDecimal value = currentQty * (item.unitPrice ?: 0)
            [
                itemCode    : item.itemCode,
                itemName    : item.name,
                category    : item.category?.name,
                unit        : item.unit,
                currentStock: currentQty,
                reorderLevel: item.reorderLevel,
                unitPrice   : item.unitPrice,
                totalValue  : value,
                isLowStock  : item.reorderLevel && currentQty <= item.reorderLevel,
                location    : item.location
            ]
        }

        if (lowStockOnly) data = data.findAll { it.isLowStock }

        BigDecimal totalValue = data.sum { it.totalValue as BigDecimal } ?: 0
        [
            data       : data,
            summary    : [totalItems: data.size(), totalValue: totalValue],
            generatedAt: new Date()
        ]
    }

    Map getPurchaseOrderReport(Map params) {
        Date fromDate = parseDate(params.fromDate as String) ?: getStartOfMonth()
        Date toDate   = parseDate(params.toDate as String)   ?: new Date()
        String status = params.status ?: ''

        def criteria = PurchaseOrder.createCriteria()
        List<PurchaseOrder> pos = criteria.list {
            eq('deleted', false)
            between('poDate', fromDate, toDate)
            if (status) eq('status', status.toUpperCase())
            order('poDate', 'desc')
        }

        BigDecimal totalValue = pos.sum { it.totalAmount ?: 0 } as BigDecimal ?: 0
        Map statusBreakdown = pos.groupBy { it.status }.collectEntries { k, v ->
            [k, [count: v.size(), value: v.sum { it.totalAmount ?: 0 }]]
        }

        [
            data           : pos.collect { po ->
                [
                    poNumber   : po.poNumber,
                    poDate     : po.poDate,
                    vendorName : po.vendor?.name,
                    status     : po.status,
                    totalAmount: po.totalAmount,
                    itemCount  : PurchaseOrderItem.countByPurchaseOrder(po)
                ]
            },
            summary        : [total: pos.size(), totalValue: totalValue],
            statusBreakdown: statusBreakdown,
            fromDate       : fromDate,
            toDate         : toDate,
            generatedAt    : new Date()
        ]
    }

    Map getVendorReport(Map params) {
        List<Vendor> vendors = Vendor.findAllByDeletedAndStatus(false, 'ACTIVE')
        List<Map> data = vendors.collect { vendor ->
            long totalPOs = PurchaseOrder.countByVendorAndDeleted(vendor, false)
            BigDecimal totalPOValue = PurchaseOrder.findAllByVendorAndDeleted(vendor, false)
                .sum { it.totalAmount ?: 0 } as BigDecimal ?: 0
            long pendingInvoices = Invoice.countByVendorAndDeletedAndStatus(vendor, false, 'PENDING')
            BigDecimal pendingAmount = Invoice.findAllByVendorAndDeletedAndStatus(vendor, false, 'PENDING')
                .sum { it.balanceAmount ?: 0 } as BigDecimal ?: 0
            [
                vendorCode     : vendor.vendorCode,
                vendorName     : vendor.name,
                vendorType     : vendor.vendorType,
                totalPOs       : totalPOs,
                totalPOValue   : totalPOValue,
                pendingInvoices: pendingInvoices,
                pendingAmount  : pendingAmount,
                status         : vendor.status
            ]
        }
        [data: data, summary: [totalVendors: vendors.size()], generatedAt: new Date()]
    }

    Map getTransactionReport(Map params) {
        Date fromDate = parseDate(params.fromDate as String) ?: getStartOfMonth()
        Date toDate   = parseDate(params.toDate as String)   ?: new Date()
        String txType = params.transactionType ?: ''

        def criteria = StockTransaction.createCriteria()
        List<StockTransaction> txs = criteria.list {
            between('dateCreated', fromDate, toDate)
            if (txType) eq('transactionType', txType)
            order('dateCreated', 'desc')
        }

        Map typeBreakdown = txs.groupBy { it.transactionType }.collectEntries { k, v ->
            [k, [count: v.size(),
                 totalQty  : v.sum { it.quantity ?: 0 },
                 totalValue: v.sum { it.totalValue ?: 0 }]]
        }

        [
            data: txs.collect { tx ->
                [
                    date           : tx.dateCreated,
                    itemCode       : tx.inventoryItem?.itemCode,
                    itemName       : tx.inventoryItem?.name,
                    transactionType: tx.transactionType,
                    quantity       : tx.quantity,
                    unitPrice      : tx.unitPrice,
                    totalValue     : tx.totalValue,
                    referenceNumber: tx.referenceNumber,
                    createdBy      : tx.createdBy
                ]
            },
            summary      : [total: txs.size()],
            typeBreakdown: typeBreakdown,
            fromDate     : fromDate,
            toDate       : toDate,
            generatedAt  : new Date()
        ]
    }

    Map getBudgetReport(Map params) {
        String financialYear = params.financialYear ?: ''
        String department    = params.department    ?: ''

        def criteria = Budget.createCriteria()
        List<Budget> budgets = criteria.list {
            eq('deleted', false)
            if (financialYear) eq('financialYear', financialYear)
            if (department) ilike('department', "%${department}%")
            order('department', 'asc')
        }

        BigDecimal totalAllocated = budgets.sum { it.allocatedAmount ?: 0 } as BigDecimal ?: 0
        BigDecimal totalUsed      = budgets.sum { it.usedAmount      ?: 0 } as BigDecimal ?: 0

        [
            data: budgets.collect { b ->
                BigDecimal utilPct = b.allocatedAmount > 0 ?
                    ((b.usedAmount / b.allocatedAmount) * 100).setScale(2, BigDecimal.ROUND_HALF_UP) : 0
                [
                    budgetCode     : b.budgetCode,
                    title          : b.title,
                    department     : b.department,
                    financialYear  : b.financialYear,
                    allocatedAmount: b.allocatedAmount,
                    usedAmount     : b.usedAmount,
                    availableAmount: b.availableAmount,
                    utilizationPct : utilPct,
                    status         : b.status
                ]
            },
            summary    : [
                totalBudgets  : budgets.size(),
                totalAllocated: totalAllocated,
                totalUsed     : totalUsed,
                totalAvailable: totalAllocated - totalUsed
            ],
            generatedAt: new Date()
        ]
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private Date parseDate(String dateStr) {
        if (!dateStr) return null
        try {
            return new SimpleDateFormat('yyyy-MM-dd').parse(dateStr)
        } catch (Exception e) {
            return null
        }
    }

    private Date getStartOfMonth() {
        Calendar cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        cal.getTime()
    }
}
