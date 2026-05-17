package inventory.service.backend

/**
 * InventoryItem domain - master inventory item (Inventory Master module)
 */
class InventoryItem {

    String itemCode
    String name
    String description
    Category category         // nullable — item may not have a category yet
    String unit               // PCS, KG, LTR, MTR, BOX, SET
    String itemType           // CONSUMABLE, NON_CONSUMABLE, ASSET, SPARE_PART
    BigDecimal unitPrice
    BigDecimal reorderLevel
    BigDecimal reorderQuantity
    BigDecimal minimumStock
    BigDecimal maximumStock
    String location
    String hsnCode
    BigDecimal gstRate
    String brand
    String model
    String specifications
    String imageUrl
    boolean active = true

    // Audit
    Date dateCreated
    Date lastUpdated
    String createdBy
    String updatedBy
    boolean deleted = false
    Date deletedAt

    // Do NOT use belongsTo for category — category is optional and we don't want cascade delete
    static hasMany = [
        stockEntries      : StockEntry,
        purchaseOrderItems: PurchaseOrderItem
    ]

    static constraints = {
        itemCode       blank: false, unique: true, maxSize: 50
        name           blank: false, maxSize: 200
        description    nullable: true, maxSize: 1000
        category       nullable: true
        unit           blank: false, maxSize: 20
        itemType       blank: false, maxSize: 50
        unitPrice      nullable: true, min: 0.0
        reorderLevel   nullable: true, min: 0.0
        reorderQuantity nullable: true, min: 0.0
        minimumStock   nullable: true, min: 0.0
        maximumStock   nullable: true, min: 0.0
        location       nullable: true, maxSize: 100
        hsnCode        nullable: true, maxSize: 20
        gstRate        nullable: true, min: 0.0, max: 100.0
        brand          nullable: true, maxSize: 100
        model          nullable: true, maxSize: 100
        specifications nullable: true, maxSize: 2000
        imageUrl       nullable: true, maxSize: 500
        createdBy      nullable: true, maxSize: 100
        updatedBy      nullable: true, maxSize: 100
        deletedAt      nullable: true
    }

    static mapping = {
        table 'inventory_items'
        description    type: 'text'
        specifications type: 'text'
        category       column: 'category_id'
    }

    @Override
    String toString() { "$itemCode - $name" }
}
