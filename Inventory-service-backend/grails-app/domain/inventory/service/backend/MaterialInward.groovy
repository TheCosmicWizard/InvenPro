package inventory.service.backend

/**
 * MaterialInward domain - goods receipt / material inward entry
 */
class MaterialInward {

    String inwardNumber
    Date inwardDate
    Vendor vendor
    PurchaseOrder purchaseOrder
    String deliveryNoteNumber
    String vehicleNumber
    String receivedBy
    String inspectedBy
    String status = 'PENDING'  // PENDING, INSPECTED, ACCEPTED, REJECTED, PARTIAL
    String remarks
    BigDecimal totalValue = 0

    // Audit
    Date dateCreated
    Date lastUpdated
    String createdBy
    String updatedBy
    boolean deleted = false
    Date deletedAt

    static hasMany = [inwardItems: MaterialInwardItem]

    static constraints = {
        inwardNumber       blank: false, unique: true, maxSize: 50
        vendor             nullable: false
        purchaseOrder      nullable: true
        deliveryNoteNumber nullable: true, maxSize: 100
        vehicleNumber      nullable: true, maxSize: 30
        receivedBy         nullable: true, maxSize: 150
        inspectedBy        nullable: true, maxSize: 150
        remarks            nullable: true, maxSize: 1000
        totalValue         min: 0.0
        createdBy          nullable: true, maxSize: 100
        updatedBy          nullable: true, maxSize: 100
        deletedAt          nullable: true
    }

    static mapping = {
        table 'material_inwards'
        vendor column: 'vendor_id'
    }

    @Override
    String toString() { inwardNumber }
}
