package inventory.service.backend

/**
 * StockVerificationItem - individual item records in a stock verification
 */
class StockVerificationItem {

    StockVerification stockVerification
    InventoryItem inventoryItem
    BigDecimal systemQuantity    // quantity as per system
    BigDecimal physicalQuantity  // quantity counted physically
    BigDecimal variance          // difference (physical - system)
    String varianceReason
    String status = 'PENDING'    // PENDING, VERIFIED, DISCREPANCY
    String remarks

    static belongsTo = [stockVerification: StockVerification]

    static constraints = {
        inventoryItem    nullable: false
        systemQuantity   nullable: true, min: 0.0
        physicalQuantity nullable: true, min: 0.0
        variance         nullable: true
        varianceReason   nullable: true, maxSize: 500
        remarks          nullable: true, maxSize: 500
    }

    static mapping = {
        table 'stock_verification_items'
        inventoryItem column: 'inventory_item_id'
    }
}
