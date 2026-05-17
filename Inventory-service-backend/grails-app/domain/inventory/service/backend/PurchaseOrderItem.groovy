package inventory.service.backend

/**
 * PurchaseOrderItem - line items for a purchase order
 */
class PurchaseOrderItem {

    PurchaseOrder purchaseOrder
    InventoryItem inventoryItem
    BigDecimal orderedQuantity
    BigDecimal receivedQuantity = 0
    BigDecimal pendingQuantity = 0
    BigDecimal unitPrice
    BigDecimal discountPercent = 0
    BigDecimal taxPercent = 0
    BigDecimal totalPrice
    String remarks

    static belongsTo = [purchaseOrder: PurchaseOrder, inventoryItem: InventoryItem]

    static constraints = {
        orderedQuantity min: 0.0
        receivedQuantity min: 0.0
        pendingQuantity min: 0.0
        unitPrice min: 0.0
        discountPercent min: 0.0, max: 100.0
        taxPercent min: 0.0, max: 100.0
        totalPrice nullable: true, min: 0.0
        remarks nullable: true, maxSize: 500
    }

    static mapping = {
        table 'purchase_order_items'
        purchaseOrder column: 'purchase_order_id'
        inventoryItem column: 'inventory_item_id'
    }
}
