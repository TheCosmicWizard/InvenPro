package inventory.service.backend

/**
 * StockTransaction domain - audit trail for all stock movements
 */
class StockTransaction {

    InventoryItem inventoryItem
    String transactionType   // INWARD, OUTWARD, ADJUSTMENT, TRANSFER, RETURN
    BigDecimal quantity
    BigDecimal previousQuantity
    BigDecimal newQuantity
    BigDecimal unitPrice
    BigDecimal totalValue
    String referenceType     // MATERIAL_INWARD, PURCHASE_ORDER, ISSUE, ADJUSTMENT
    Long referenceId
    String referenceNumber
    String fromLocation
    String toLocation
    String remarks
    String batchNumber
    Date transactionDate

    // Audit
    Date dateCreated
    Date lastUpdated
    String createdBy
    String updatedBy

    static belongsTo = [inventoryItem: InventoryItem]

    static constraints = {
        transactionType blank: false, maxSize: 50
        quantity min: 0.0
        previousQuantity nullable: true
        newQuantity nullable: true
        unitPrice nullable: true, min: 0.0
        totalValue nullable: true, min: 0.0
        referenceType nullable: true, maxSize: 50
        referenceId nullable: true
        referenceNumber nullable: true, maxSize: 100
        fromLocation nullable: true, maxSize: 100
        toLocation nullable: true, maxSize: 100
        remarks nullable: true, maxSize: 500
        batchNumber nullable: true, maxSize: 50
        transactionDate nullable: true
        createdBy nullable: true, maxSize: 100
        updatedBy nullable: true, maxSize: 100
    }

    static mapping = {
        table 'stock_transactions'
    }
}
