package inventory.service.backend

/**
 * QuotationItem - line items for a vendor quotation
 */
class QuotationItem {

    Quotation quotation
    InventoryItem inventoryItem
    BigDecimal quantity
    BigDecimal unitPrice
    BigDecimal discountPercent = 0
    BigDecimal taxPercent = 0
    BigDecimal totalPrice
    String deliveryDays
    String remarks

    static belongsTo = [quotation: Quotation]

    static constraints = {
        inventoryItem   nullable: false
        quantity        min: 0.0
        unitPrice       min: 0.0
        discountPercent min: 0.0, max: 100.0
        taxPercent      min: 0.0, max: 100.0
        totalPrice      nullable: true, min: 0.0
        deliveryDays    nullable: true, maxSize: 50
        remarks         nullable: true, maxSize: 500
    }

    static mapping = {
        table 'quotation_items'
        inventoryItem column: 'inventory_item_id'
    }
}
