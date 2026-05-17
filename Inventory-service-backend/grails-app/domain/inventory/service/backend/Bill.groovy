package inventory.service.backend

/**
 * Bill domain - bills/payments tracking
 */
class Bill {

    String billNumber
    Date billDate
    Date dueDate
    Vendor vendor
    Invoice invoice
    String billType = 'VENDOR'   // VENDOR, UTILITY, MISC
    String status = 'UNPAID'     // UNPAID, PAID, PARTIALLY_PAID, OVERDUE, CANCELLED
    BigDecimal amount = 0
    BigDecimal paidAmount = 0
    BigDecimal balanceAmount = 0
    String paymentMode
    Date paymentDate
    String paymentReference
    String description
    String remarks

    // Audit
    Date dateCreated
    Date lastUpdated
    String createdBy
    String updatedBy
    boolean deleted = false
    Date deletedAt

    static constraints = {
        billNumber blank: false, unique: true, maxSize: 50
        dueDate nullable: true
        vendor nullable: true
        invoice nullable: true
        amount min: 0.0
        paidAmount min: 0.0
        balanceAmount min: 0.0
        paymentMode nullable: true, maxSize: 50
        paymentDate nullable: true
        paymentReference nullable: true, maxSize: 100
        description nullable: true, maxSize: 500
        remarks nullable: true, maxSize: 1000
        createdBy nullable: true, maxSize: 100
        updatedBy nullable: true, maxSize: 100
        deletedAt nullable: true
    }

    static mapping = {
        table 'bills'
    }

    @Override
    String toString() { billNumber }
}
