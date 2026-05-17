package inventory.service.backend

import grails.gorm.transactions.Transactional

/**
 * StockService - stock management, adjustments, and transactions
 */
@Transactional
class StockService {

    Map getStockList(Map params) {
        int page = (params.page ?: 1) as int
        int pageSize = (params.pageSize ?: 10) as int
        String search = params.search ?: ''
        Long categoryId = params.categoryId ? params.categoryId as Long : null
        boolean lowStock = params.lowStock == 'true'

        def criteria = StockEntry.createCriteria()
        def results = criteria.list(max: pageSize, offset: (page - 1) * pageSize) {
            inventoryItem {
                eq('deleted', false)
                if (search) {
                    or {
                        ilike('itemCode', "%${search}%")
                        ilike('name', "%${search}%")
                    }
                }
                if (categoryId) {
                    category { eq('id', categoryId) }
                }
            }
            order('dateCreated', 'desc')
        }

        // Apply low-stock filter in memory (avoids cross-association criteria bug)
        List<Map> data = results.collect { toMap(it) }
        if (lowStock) {
            data = data.findAll { it.isLowStock }
        }

        long total = lowStock ? data.size() : StockEntry.count()
        [data: data, total: total, page: page, pageSize: pageSize]
    }

    Map adjustStock(Long itemId, Map data) {
        InventoryItem item = InventoryItem.get(itemId)
        if (!item || item.deleted) throw new RuntimeException('Inventory item not found')

        StockEntry stock = StockEntry.findByInventoryItem(item)
        if (!stock) {
            stock = new StockEntry(inventoryItem: item, currentQuantity: 0, reservedQuantity: 0, availableQuantity: 0)
        }

        BigDecimal adjustQty = data.quantity as BigDecimal
        String txType = data.transactionType as String  // ADD, SUBTRACT, SET
        BigDecimal previousQty = stock.currentQuantity

        switch (txType) {
            case 'ADD':
                stock.currentQuantity += adjustQty
                break
            case 'SUBTRACT':
                if (stock.currentQuantity < adjustQty) {
                    throw new RuntimeException('Insufficient stock for this adjustment')
                }
                stock.currentQuantity -= adjustQty
                break
            case 'SET':
                stock.currentQuantity = adjustQty
                break
            default:
                throw new RuntimeException('Invalid transaction type. Use ADD, SUBTRACT, or SET')
        }

        stock.availableQuantity = stock.currentQuantity - stock.reservedQuantity
        stock.updatedBy = data.updatedBy
        stock.save(failOnError: true)

        // Record transaction
        new StockTransaction(
            inventoryItem   : item,
            transactionType : 'ADJUSTMENT',
            quantity        : adjustQty,
            previousQuantity: previousQty,
            newQuantity     : stock.currentQuantity,
            unitPrice       : item.unitPrice,
            totalValue      : adjustQty * (item.unitPrice ?: 0),
            referenceType   : 'ADJUSTMENT',
            remarks         : data.remarks,
            transactionDate : new Date(),
            createdBy       : data.updatedBy
        ).save(failOnError: true)

        toMap(stock)
    }

    Map transferStock(Map data) {
        InventoryItem item = InventoryItem.get(data.itemId as Long)
        if (!item) throw new RuntimeException('Item not found')

        StockEntry fromStock = StockEntry.findByInventoryItemAndLocation(item, data.fromLocation as String)
        if (!fromStock || fromStock.availableQuantity < (data.quantity as BigDecimal)) {
            throw new RuntimeException('Insufficient stock at source location')
        }

        BigDecimal qty = data.quantity as BigDecimal
        fromStock.currentQuantity -= qty
        fromStock.availableQuantity -= qty
        fromStock.save(failOnError: true)

        StockEntry toStock = StockEntry.findByInventoryItemAndLocation(item, data.toLocation as String)
        if (!toStock) {
            toStock = new StockEntry(inventoryItem: item, location: data.toLocation as String,
                currentQuantity: 0, reservedQuantity: 0, availableQuantity: 0)
        }
        toStock.currentQuantity += qty
        toStock.availableQuantity += qty
        toStock.save(failOnError: true)

        new StockTransaction(
            inventoryItem   : item,
            transactionType : 'TRANSFER',
            quantity        : qty,
            fromLocation    : data.fromLocation,
            toLocation      : data.toLocation,
            remarks         : data.remarks,
            transactionDate : new Date(),
            createdBy       : data.createdBy
        ).save(failOnError: true)

        [message: 'Stock transferred successfully']
    }

    Map getTransactions(Map params) {
        int page = (params.page ?: 1) as int
        int pageSize = (params.pageSize ?: 20) as int
        Long itemId = params.itemId ? params.itemId as Long : null
        String txType = params.transactionType ?: ''

        def criteria = StockTransaction.createCriteria()
        def results = criteria.list(max: pageSize, offset: (page - 1) * pageSize) {
            if (itemId) {
                inventoryItem { eq('id', itemId) }
            }
            if (txType) eq('transactionType', txType)
            order('dateCreated', 'desc')
        }

        long total = criteria.count {
            if (itemId) {
                inventoryItem { eq('id', itemId) }
            }
            if (txType) eq('transactionType', txType)
        }

        [data: results.collect { txToMap(it) }, total: total, page: page, pageSize: pageSize]
    }

    private Map toMap(StockEntry stock) {
        [
            id               : stock.id,
            itemId           : stock.inventoryItem?.id,
            itemCode         : stock.inventoryItem?.itemCode,
            itemName         : stock.inventoryItem?.name,
            unit             : stock.inventoryItem?.unit,
            location         : stock.location,
            currentQuantity  : stock.currentQuantity,
            reservedQuantity : stock.reservedQuantity,
            availableQuantity: stock.availableQuantity,
            reorderLevel     : stock.inventoryItem?.reorderLevel,
            isLowStock       : stock.inventoryItem?.reorderLevel &&
                               stock.currentQuantity <= stock.inventoryItem.reorderLevel,
            batchNumber      : stock.batchNumber,
            expiryDate       : stock.expiryDate,
            status           : stock.status,
            lastUpdated      : stock.lastUpdated
        ]
    }

    private Map txToMap(StockTransaction tx) {
        [
            id             : tx.id,
            itemId         : tx.inventoryItem?.id,
            itemCode       : tx.inventoryItem?.itemCode,
            itemName       : tx.inventoryItem?.name,
            transactionType: tx.transactionType,
            quantity       : tx.quantity,
            previousQty    : tx.previousQuantity,
            newQty         : tx.newQuantity,
            unitPrice      : tx.unitPrice,
            totalValue     : tx.totalValue,
            referenceType  : tx.referenceType,
            referenceNumber: tx.referenceNumber,
            fromLocation   : tx.fromLocation,
            toLocation     : tx.toLocation,
            remarks        : tx.remarks,
            transactionDate: tx.transactionDate,
            createdBy      : tx.createdBy,
            dateCreated    : tx.dateCreated
        ]
    }
}
