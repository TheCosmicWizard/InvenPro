package inventory.service.backend

/**
 * PurchaseOrder domain - formal purchase orders sent to vendors
 */
class PurchaseOrder {

    String poNumber
    Date poDate
    Date expectedDeliveryDate
    Vendor vendor
    PurchaseRequisition purchaseRequisition
    Quotation quotation
    String status = 'DRAFT'   // DRAFT, APPROVED, SENT, PARTIAL, RECEIVED, CANCELLED, CLOSED
    BigDecimal subtotal = 0
    BigDecimal taxAmount = 0
    BigDecimal discountAmount = 0
    BigDecimal shippingCharges = 0
    BigDecimal totalAmount = 0
    String paymentTerms
    String deliveryAddress
    String shippingMethod
    String approvedBy
    Date approvedDate
    String remarks
    String cancelReason

    // Audit
    Date dateCreated
    Date lastUpdated
    String createdBy
    String updatedBy
    boolean deleted = false
    Date deletedAt

    static hasMany = [
        purchaseOrderItems: PurchaseOrderItem,
        materialInwards   : MaterialInward,
        invoices          : Invoice
    ]

    static constraints = {
        poNumber             blank: false, unique: true, maxSize: 50
        vendor               nullable: false
        expectedDeliveryDate nullable: true
        purchaseRequisition  nullable: true
        quotation            nullable: true
        subtotal             min: 0.0
        taxAmount            min: 0.0
        discountAmount       min: 0.0
        shippingCharges      min: 0.0
        totalAmount          min: 0.0
        paymentTerms         nullable: true, maxSize: 200
        deliveryAddress      nullable: true, maxSize: 500
        shippingMethod       nullable: true, maxSize: 100
        approvedBy           nullable: true, maxSize: 150
        approvedDate         nullable: true
        remarks              nullable: true, maxSize: 1000
        cancelReason         nullable: true, maxSize: 500
        createdBy            nullable: true, maxSize: 100
        updatedBy            nullable: true, maxSize: 100
        deletedAt            nullable: true
    }

    static mapping = {
        table 'purchase_orders'
        vendor column: 'vendor_id'
    }

    @Override
    String toString() { poNumber }
}
