package inventory.service.backend

import grails.gorm.transactions.Transactional
import inventory.service.backend.util.NumberGenerator

/**
 * InventoryItemService - manages inventory master items (Inventory Master module)
 */
@Transactional
class InventoryItemService {

    // Grails auto-injects beans by name
    NumberGenerator numberGenerator

    Map list(Map params) {
        int page = (params.page ?: 1) as int
        int pageSize = (params.pageSize ?: 10) as int
        String search = params.search ?: ''
        Long categoryId = params.categoryId ? params.categoryId as Long : null
        String itemType = params.itemType ?: ''
        boolean lowStock = params.lowStock == 'true'

        def criteria = InventoryItem.createCriteria()
        def results = criteria.list(max: pageSize, offset: (page - 1) * pageSize) {
            eq('deleted', false)
            if (search) {
                or {
                    ilike('itemCode', "%${search}%")
                    ilike('name', "%${search}%")
                    ilike('brand', "%${search}%")
                    ilike('hsnCode', "%${search}%")
                }
            }
            if (categoryId) {
                category { eq('id', categoryId) }
            }
            if (itemType) eq('itemType', itemType)
            if (params.active != null) eq('active', params.active as boolean)
            order(params.sort ?: 'name', params.order ?: 'asc')
        }

        List<Map> data = results.collect { toMap(it) }

        // Apply low-stock filter in memory after mapping
        if (lowStock) {
            data = data.findAll { it.isLowStock }
        }

        long total = lowStock ? data.size() : InventoryItem.countByDeleted(false)

        [data: data, total: total, page: page, pageSize: pageSize]
    }

    Map get(Long id) {
        InventoryItem item = InventoryItem.get(id)
        if (!item || item.deleted) throw new RuntimeException('Inventory item not found')
        toMap(item)
    }

    Map create(Map data) {
        if (data.itemCode && InventoryItem.findByItemCode(data.itemCode as String)) {
            throw new RuntimeException("Item code '${data.itemCode}' already exists")
        }

        Category category = data.categoryId ? Category.get(data.categoryId as Long) : null

        InventoryItem item = new InventoryItem(
            itemCode       : data.itemCode ?: numberGenerator.generateItemCode(),
            name           : data.name,
            description    : data.description,
            category       : category,
            unit           : data.unit,
            itemType       : data.itemType,
            unitPrice      : data.unitPrice as BigDecimal,
            reorderLevel   : data.reorderLevel as BigDecimal,
            reorderQuantity: data.reorderQuantity as BigDecimal,
            minimumStock   : data.minimumStock as BigDecimal,
            maximumStock   : data.maximumStock as BigDecimal,
            location       : data.location,
            hsnCode        : data.hsnCode,
            gstRate        : data.gstRate as BigDecimal,
            brand          : data.brand,
            model          : data.model,
            specifications : data.specifications,
            active         : data.active != null ? data.active as boolean : true,
            createdBy      : data.createdBy
        )
        item.save(failOnError: true)

        // Initialize stock entry
        new StockEntry(
            inventoryItem    : item,
            location         : data.location,
            currentQuantity  : 0,
            reservedQuantity : 0,
            availableQuantity: 0
        ).save(failOnError: true)

        toMap(item)
    }

    Map update(Long id, Map data) {
        InventoryItem item = InventoryItem.get(id)
        if (!item || item.deleted) throw new RuntimeException('Inventory item not found')

        if (data.categoryId) item.category = Category.get(data.categoryId as Long)
        item.name           = data.name ?: item.name
        item.description    = data.description ?: item.description
        item.unit           = data.unit ?: item.unit
        item.itemType       = data.itemType ?: item.itemType
        item.unitPrice      = data.unitPrice != null ? data.unitPrice as BigDecimal : item.unitPrice
        item.reorderLevel   = data.reorderLevel != null ? data.reorderLevel as BigDecimal : item.reorderLevel
        item.reorderQuantity = data.reorderQuantity != null ? data.reorderQuantity as BigDecimal : item.reorderQuantity
        item.minimumStock   = data.minimumStock != null ? data.minimumStock as BigDecimal : item.minimumStock
        item.maximumStock   = data.maximumStock != null ? data.maximumStock as BigDecimal : item.maximumStock
        item.location       = data.location ?: item.location
        item.hsnCode        = data.hsnCode ?: item.hsnCode
        item.gstRate        = data.gstRate != null ? data.gstRate as BigDecimal : item.gstRate
        item.brand          = data.brand ?: item.brand
        item.model          = data.model ?: item.model
        item.specifications = data.specifications ?: item.specifications
        item.active         = data.active != null ? data.active as boolean : item.active
        item.updatedBy      = data.updatedBy

        item.save(failOnError: true)
        toMap(item)
    }

    void delete(Long id) {
        InventoryItem item = InventoryItem.get(id)
        if (!item || item.deleted) throw new RuntimeException('Inventory item not found')
        item.deleted = true
        item.deletedAt = new Date()
        item.save(failOnError: true)
    }

    List<Map> getLowStockItems() {
        InventoryItem.findAllByDeletedAndActive(false, true).findAll { item ->
            if (!item.reorderLevel) return false
            StockEntry stock = StockEntry.findByInventoryItem(item)
            stock && stock.currentQuantity <= item.reorderLevel
        }.collect { toMap(it) }
    }

    Map getStockSummary(Long id) {
        InventoryItem item = InventoryItem.get(id)
        if (!item) throw new RuntimeException('Item not found')
        StockEntry stock = StockEntry.findByInventoryItem(item)
        List<StockTransaction> transactions = StockTransaction.createCriteria().list(max: 10) {
            eq('inventoryItem', item)
            order('dateCreated', 'desc')
        }
        [
            item        : toMap(item),
            stock       : stock ? [
                current  : stock.currentQuantity,
                reserved : stock.reservedQuantity,
                available: stock.availableQuantity,
                location : stock.location
            ] : null,
            transactions: transactions.collect { txToMap(it) }
        ]
    }

    private Map toMap(InventoryItem item) {
        StockEntry stock = StockEntry.findByInventoryItem(item)
        [
            id             : item.id,
            itemCode       : item.itemCode,
            name           : item.name,
            description    : item.description,
            categoryId     : item.category?.id,
            categoryName   : item.category?.name,
            unit           : item.unit,
            itemType       : item.itemType,
            unitPrice      : item.unitPrice,
            reorderLevel   : item.reorderLevel,
            reorderQuantity: item.reorderQuantity,
            minimumStock   : item.minimumStock,
            maximumStock   : item.maximumStock,
            location       : item.location,
            hsnCode        : item.hsnCode,
            gstRate        : item.gstRate,
            brand          : item.brand,
            model          : item.model,
            specifications : item.specifications,
            active         : item.active,
            currentStock   : stock?.currentQuantity ?: 0,
            availableStock : stock?.availableQuantity ?: 0,
            isLowStock     : item.reorderLevel && stock && stock.currentQuantity <= item.reorderLevel,
            dateCreated    : item.dateCreated,
            lastUpdated    : item.lastUpdated
        ]
    }

    private Map txToMap(StockTransaction tx) {
        [
            id             : tx.id,
            transactionType: tx.transactionType,
            quantity       : tx.quantity,
            referenceNumber: tx.referenceNumber,
            remarks        : tx.remarks,
            dateCreated    : tx.dateCreated
        ]
    }
}
