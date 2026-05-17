package inventory.service.backend

/**
 * StockVerification domain - periodic physical stock verification/audit
 */
class StockVerification {

    String verificationNumber
    Date verificationDate
    String verifiedBy
    String supervisedBy
    String location
    String status = 'PENDING'   // PENDING, IN_PROGRESS, COMPLETED, APPROVED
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

    static hasMany = [verificationItems: StockVerificationItem]

    static constraints = {
        verificationNumber blank: false, unique: true, maxSize: 50
        verifiedBy nullable: true, maxSize: 150
        supervisedBy nullable: true, maxSize: 150
        location nullable: true, maxSize: 100
        remarks nullable: true, maxSize: 1000
        approvedBy nullable: true, maxSize: 150
        approvedDate nullable: true
        createdBy nullable: true, maxSize: 100
        updatedBy nullable: true, maxSize: 100
        deletedAt nullable: true
    }

    static mapping = {
        table 'stock_verifications'
    }

    @Override
    String toString() { verificationNumber }
}
