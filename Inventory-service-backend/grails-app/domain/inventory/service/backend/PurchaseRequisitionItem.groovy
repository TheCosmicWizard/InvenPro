package inventory.service.backend

/**
 * PurchaseRequisitionItem - line items for a purchase requisition
 */
class PurchaseRequisitionItem {

    PurchaseRequisition purchaseRequisition
    InventoryItem inventoryItem
    BigDecimal requestedQuantity
    BigDecimal approvedQuantity
    BigDecimal estimatedUnitPrice
    BigDecimal estimatedTotalPrice
    String justification
    String remarks

    static belongsTo = [purchaseRequisition: PurchaseRequisition]

    static constraints = {
        inventoryItem       nullable: false
        requestedQuantity   min: 0.0
        approvedQuantity    nullable: true, min: 0.0
        estimatedUnitPrice  nullable: true, min: 0.0
        estimatedTotalPrice nullable: true, min: 0.0
        justification       nullable: true, maxSize: 500
        remarks             nullable: true, maxSize: 500
    }

    static mapping = {
        table 'purchase_requisition_items'
        inventoryItem column: 'inventory_item_id'
    }
}
