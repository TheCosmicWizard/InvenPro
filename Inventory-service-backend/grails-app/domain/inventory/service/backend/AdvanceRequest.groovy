package inventory.service.backend

/**
 * AdvanceRequest domain - advance payment requests to vendors
 */
class AdvanceRequest {

    String requestNumber
    Date requestDate
    Vendor vendor
    PurchaseOrder purchaseOrder
    BigDecimal requestedAmount = 0
    BigDecimal approvedAmount = 0
    BigDecimal paidAmount = 0
    String purpose
    String status = 'PENDING'   // PENDING, APPROVED, REJECTED, PAID, ADJUSTED, CANCELLED
    String priority = 'NORMAL'  // LOW, NORMAL, HIGH, URGENT
    String approvedBy
    Date approvedDate
    String rejectionReason
    String paymentMode
    Date paymentDate
    String paymentReference
    String remarks

    // Audit
    Date dateCreated
    Date lastUpdated
    String createdBy
    String updatedBy
    boolean deleted = false
    Date deletedAt

    static constraints = {
        requestNumber blank: false, unique: true, maxSize: 50
        vendor nullable: true
        purchaseOrder nullable: true
        requestedAmount min: 0.0
        approvedAmount min: 0.0
        paidAmount min: 0.0
        purpose nullable: true, maxSize: 500
        approvedBy nullable: true, maxSize: 150
        approvedDate nullable: true
        rejectionReason nullable: true, maxSize: 500
        paymentMode nullable: true, maxSize: 50
        paymentDate nullable: true
        paymentReference nullable: true, maxSize: 100
        remarks nullable: true, maxSize: 1000
        createdBy nullable: true, maxSize: 100
        updatedBy nullable: true, maxSize: 100
        deletedAt nullable: true
    }

    static mapping = {
        table 'advance_requests'
    }

    @Override
    String toString() { requestNumber }
}
