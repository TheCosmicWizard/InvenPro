package inventory.service.backend

/**
 * PurchaseRequisition domain - internal request to purchase items
 */
class PurchaseRequisition {

    String requisitionNumber
    Date requisitionDate
    Date requiredDate
    String requestedBy
    String department
    String priority = 'NORMAL'   // LOW, NORMAL, HIGH, URGENT
    String status = 'DRAFT'      // DRAFT, SUBMITTED, APPROVED, REJECTED, CONVERTED
    String purpose
    String approvedBy
    Date approvedDate
    String rejectionReason
    String remarks
    BigDecimal estimatedValue = 0

    // Audit
    Date dateCreated
    Date lastUpdated
    String createdBy
    String updatedBy
    boolean deleted = false
    Date deletedAt

    static hasMany = [requisitionItems: PurchaseRequisitionItem]

    static constraints = {
        requisitionNumber blank: false, unique: true, maxSize: 50
        requiredDate nullable: true
        requestedBy nullable: true, maxSize: 150
        department nullable: true, maxSize: 100
        purpose nullable: true, maxSize: 500
        approvedBy nullable: true, maxSize: 150
        approvedDate nullable: true
        rejectionReason nullable: true, maxSize: 500
        remarks nullable: true, maxSize: 1000
        estimatedValue min: 0.0
        createdBy nullable: true, maxSize: 100
        updatedBy nullable: true, maxSize: 100
        deletedAt nullable: true
    }

    static mapping = {
        table 'purchase_requisitions'
    }

    @Override
    String toString() { requisitionNumber }
}
