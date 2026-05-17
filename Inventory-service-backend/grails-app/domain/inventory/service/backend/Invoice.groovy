package inventory.service.backend

/**
 * Invoice domain - vendor invoices against purchase orders
 */
class Invoice {

    String invoiceNumber
    String vendorInvoiceNumber
    Date invoiceDate
    Date dueDate
    Vendor vendor
    PurchaseOrder purchaseOrder
    MaterialInward materialInward
    String status = 'PENDING'   // PENDING, APPROVED, PAID, PARTIALLY_PAID, OVERDUE, CANCELLED
    BigDecimal subtotal = 0
    BigDecimal taxAmount = 0
    BigDecimal discountAmount = 0
    BigDecimal totalAmount = 0
    BigDecimal paidAmount = 0
    BigDecimal balanceAmount = 0
    String paymentMode          // CASH, CHEQUE, NEFT, RTGS, UPI
    Date paymentDate
    String paymentReference
    String approvedBy
    Date approvedDate
    String remarks

    // Audit
    Date dateCreated
    Date lastUpdated
    String createdBy
    String updatedBy
    boolean deleted = false
    Date deletedAt

    static constraints = {
        invoiceNumber       blank: false, unique: true, maxSize: 50
        vendor              nullable: false
        vendorInvoiceNumber nullable: true, maxSize: 100
        dueDate             nullable: true
        purchaseOrder       nullable: true
        materialInward      nullable: true
        subtotal            min: 0.0
        taxAmount           min: 0.0
        discountAmount      min: 0.0
        totalAmount         min: 0.0
        paidAmount          min: 0.0
        balanceAmount       min: 0.0
        paymentMode         nullable: true, maxSize: 50
        paymentDate         nullable: true
        paymentReference    nullable: true, maxSize: 100
        approvedBy          nullable: true, maxSize: 150
        approvedDate        nullable: true
        remarks             nullable: true, maxSize: 1000
        createdBy           nullable: true, maxSize: 100
        updatedBy           nullable: true, maxSize: 100
        deletedAt           nullable: true
    }

    static mapping = {
        table 'invoices'
        vendor column: 'vendor_id'
    }

    @Override
    String toString() { invoiceNumber }
}
