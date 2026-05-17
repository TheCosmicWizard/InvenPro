package inventory.service.backend

/**
 * Vendor domain - supplier/vendor management
 */
class Vendor {

    String vendorCode
    String name
    String contactPerson
    String email
    String phone
    String alternatePhone
    String address
    String city
    String state
    String pincode
    String country = 'India'
    String gstNumber
    String panNumber
    String bankName
    String bankAccountNumber
    String bankIfscCode
    String paymentTerms       // NET30, NET60, IMMEDIATE
    String vendorType         // SUPPLIER, MANUFACTURER, DISTRIBUTOR
    BigDecimal creditLimit
    Integer creditDays
    String status = 'ACTIVE'  // ACTIVE, INACTIVE, BLACKLISTED
    String notes

    // Audit
    Date dateCreated
    Date lastUpdated
    String createdBy
    String updatedBy
    boolean deleted = false
    Date deletedAt

    static hasMany = [
        purchaseOrders: PurchaseOrder,
        quotations: Quotation
    ]

    static constraints = {
        vendorCode blank: false, unique: true, maxSize: 50
        name blank: false, maxSize: 200
        contactPerson nullable: true, maxSize: 150
        email nullable: true, email: true, maxSize: 255
        phone nullable: true, maxSize: 20
        alternatePhone nullable: true, maxSize: 20
        address nullable: true, maxSize: 500
        city nullable: true, maxSize: 100
        state nullable: true, maxSize: 100
        pincode nullable: true, maxSize: 10
        country nullable: true, maxSize: 100
        gstNumber nullable: true, maxSize: 20
        panNumber nullable: true, maxSize: 15
        bankName nullable: true, maxSize: 150
        bankAccountNumber nullable: true, maxSize: 30
        bankIfscCode nullable: true, maxSize: 15
        paymentTerms nullable: true, maxSize: 50
        vendorType nullable: true, maxSize: 50
        creditLimit nullable: true, min: 0.0
        creditDays nullable: true, min: 0
        notes nullable: true, maxSize: 1000
        createdBy nullable: true, maxSize: 100
        updatedBy nullable: true, maxSize: 100
        deletedAt nullable: true
    }

    static mapping = {
        table 'vendors'
    }

    @Override
    String toString() { "$vendorCode - $name" }
}
