package inventory.service.backend

/**
 * Quotation domain - vendor quotations for procurement
 */
class Quotation {

    String quotationNumber
    Date quotationDate
    Date validUntil
    Vendor vendor
    PurchaseRequisition purchaseRequisition
    String status = 'DRAFT'   // DRAFT, SENT, RECEIVED, APPROVED, REJECTED, EXPIRED
    BigDecimal subtotal = 0
    BigDecimal taxAmount = 0
    BigDecimal discountAmount = 0
    BigDecimal totalAmount = 0
    String paymentTerms
    String deliveryTerms
    String remarks
    String approvedBy
    Date approvedDate

    // Audit
    Date dateCreated
    Date lastUpdated
    String createdBy
    String updatedBy
    boolean deleted = false
    Date deletedAt

    static hasMany = [quotationItems: QuotationItem]

    static constraints = {
        quotationNumber     blank: false, unique: true, maxSize: 50
        vendor              nullable: false
        validUntil          nullable: true
        purchaseRequisition nullable: true
        subtotal            min: 0.0
        taxAmount           min: 0.0
        discountAmount      min: 0.0
        totalAmount         min: 0.0
        paymentTerms        nullable: true, maxSize: 200
        deliveryTerms       nullable: true, maxSize: 200
        remarks             nullable: true, maxSize: 1000
        approvedBy          nullable: true, maxSize: 150
        approvedDate        nullable: true
        createdBy           nullable: true, maxSize: 100
        updatedBy           nullable: true, maxSize: 100
        deletedAt           nullable: true
    }

    static mapping = {
        table 'quotations'
        vendor column: 'vendor_id'
    }

    @Override
    String toString() { quotationNumber }
}
