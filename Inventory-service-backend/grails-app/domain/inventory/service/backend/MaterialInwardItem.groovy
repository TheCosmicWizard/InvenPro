package inventory.service.backend

/**
 * MaterialInwardItem - line items for a material inward entry
 */
class MaterialInwardItem {

    MaterialInward materialInward
    InventoryItem inventoryItem
    BigDecimal orderedQuantity
    BigDecimal receivedQuantity
    BigDecimal acceptedQuantity
    BigDecimal rejectedQuantity = 0
    BigDecimal unitPrice
    BigDecimal totalPrice
    String batchNumber
    Date expiryDate
    String rejectionReason
    String remarks

    static belongsTo = [materialInward: MaterialInward]

    static constraints = {
        inventoryItem    nullable: false
        orderedQuantity  nullable: true, min: 0.0
        receivedQuantity min: 0.0
        acceptedQuantity nullable: true, min: 0.0
        rejectedQuantity min: 0.0
        unitPrice        nullable: true, min: 0.0
        totalPrice       nullable: true, min: 0.0
        batchNumber      nullable: true, maxSize: 50
        expiryDate       nullable: true
        rejectionReason  nullable: true, maxSize: 500
        remarks          nullable: true, maxSize: 500
    }

    static mapping = {
        table 'material_inward_items'
        inventoryItem column: 'inventory_item_id'
    }
}
