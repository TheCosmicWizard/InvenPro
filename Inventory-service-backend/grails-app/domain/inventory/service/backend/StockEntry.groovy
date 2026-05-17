package inventory.service.backend

/**
 * StockEntry domain - tracks current stock levels per item per location
 */
class StockEntry {

    InventoryItem inventoryItem
    String location
    BigDecimal currentQuantity = 0
    BigDecimal reservedQuantity = 0
    BigDecimal availableQuantity = 0
    String batchNumber
    Date expiryDate
    String status = 'ACTIVE'  // ACTIVE, EXPIRED, DAMAGED

    // Audit
    Date dateCreated
    Date lastUpdated
    String createdBy
    String updatedBy

    static belongsTo = [inventoryItem: InventoryItem]

    static constraints = {
        location nullable: true, maxSize: 100
        currentQuantity min: 0.0
        reservedQuantity min: 0.0
        availableQuantity min: 0.0
        batchNumber nullable: true, maxSize: 50
        expiryDate nullable: true
        createdBy nullable: true, maxSize: 100
        updatedBy nullable: true, maxSize: 100
    }

    static mapping = {
        table 'stock_entries'
    }
}
