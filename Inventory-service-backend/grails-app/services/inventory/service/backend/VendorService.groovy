package inventory.service.backend

import grails.gorm.transactions.Transactional
import inventory.service.backend.util.NumberGenerator

/**
 * VendorService - vendor/supplier management
 */
@Transactional
class VendorService {

    NumberGenerator numberGenerator

    Map list(Map params) {
        int page = (params.page ?: 1) as int
        int pageSize = (params.pageSize ?: 10) as int
        String search = params.search ?: ''
        String status = params.status ?: ''
        String vendorType = params.vendorType ?: ''

        def criteria = Vendor.createCriteria()
        def results = criteria.list(max: pageSize, offset: (page - 1) * pageSize) {
            eq('deleted', false)
            if (search) {
                or {
                    ilike('vendorCode', "%${search}%")
                    ilike('name', "%${search}%")
                    ilike('contactPerson', "%${search}%")
                    ilike('email', "%${search}%")
                    ilike('gstNumber', "%${search}%")
                }
            }
            if (status) eq('status', status.toUpperCase())
            if (vendorType) eq('vendorType', vendorType.toUpperCase())
            order(params.sort ?: 'name', params.order ?: 'asc')
        }

        long total = Vendor.countByDeleted(false)
        [data: results.collect { toMap(it) }, total: total, page: page, pageSize: pageSize]
    }

    Map get(Long id) {
        Vendor vendor = Vendor.get(id)
        if (!vendor || vendor.deleted) throw new RuntimeException('Vendor not found')
        toMap(vendor)
    }

    Map create(Map data) {
        String code = data.vendorCode ?: numberGenerator.generateVendorCode()
        if (Vendor.findByVendorCode(code)) {
            throw new RuntimeException("Vendor code '${code}' already exists")
        }

        Vendor vendor = new Vendor(
            vendorCode       : code,
            name             : data.name,
            contactPerson    : data.contactPerson,
            email            : data.email,
            phone            : data.phone,
            alternatePhone   : data.alternatePhone,
            address          : data.address,
            city             : data.city,
            state            : data.state,
            pincode          : data.pincode,
            country          : data.country ?: 'India',
            gstNumber        : data.gstNumber,
            panNumber        : data.panNumber,
            bankName         : data.bankName,
            bankAccountNumber: data.bankAccountNumber,
            bankIfscCode     : data.bankIfscCode,
            paymentTerms     : data.paymentTerms,
            vendorType       : data.vendorType ?: 'SUPPLIER',
            creditLimit      : data.creditLimit as BigDecimal,
            creditDays       : data.creditDays as Integer,
            status           : data.status ?: 'ACTIVE',
            notes            : data.notes,
            createdBy        : data.createdBy
        )
        vendor.save(failOnError: true)
        toMap(vendor)
    }

    Map update(Long id, Map data) {
        Vendor vendor = Vendor.get(id)
        if (!vendor || vendor.deleted) throw new RuntimeException('Vendor not found')

        vendor.name              = data.name ?: vendor.name
        vendor.contactPerson     = data.contactPerson ?: vendor.contactPerson
        vendor.email             = data.email ?: vendor.email
        vendor.phone             = data.phone ?: vendor.phone
        vendor.alternatePhone    = data.alternatePhone ?: vendor.alternatePhone
        vendor.address           = data.address ?: vendor.address
        vendor.city              = data.city ?: vendor.city
        vendor.state             = data.state ?: vendor.state
        vendor.pincode           = data.pincode ?: vendor.pincode
        vendor.gstNumber         = data.gstNumber ?: vendor.gstNumber
        vendor.panNumber         = data.panNumber ?: vendor.panNumber
        vendor.bankName          = data.bankName ?: vendor.bankName
        vendor.bankAccountNumber = data.bankAccountNumber ?: vendor.bankAccountNumber
        vendor.bankIfscCode      = data.bankIfscCode ?: vendor.bankIfscCode
        vendor.paymentTerms      = data.paymentTerms ?: vendor.paymentTerms
        vendor.vendorType        = data.vendorType ?: vendor.vendorType
        vendor.creditLimit       = data.creditLimit != null ? data.creditLimit as BigDecimal : vendor.creditLimit
        vendor.creditDays        = data.creditDays != null ? data.creditDays as Integer : vendor.creditDays
        vendor.status            = data.status ?: vendor.status
        vendor.notes             = data.notes ?: vendor.notes
        vendor.updatedBy         = data.updatedBy

        vendor.save(failOnError: true)
        toMap(vendor)
    }

    void delete(Long id) {
        Vendor vendor = Vendor.get(id)
        if (!vendor || vendor.deleted) throw new RuntimeException('Vendor not found')
        vendor.deleted = true
        vendor.deletedAt = new Date()
        vendor.save(failOnError: true)
    }

    Map getVendorStats(Long id) {
        Vendor vendor = Vendor.get(id)
        if (!vendor) throw new RuntimeException('Vendor not found')
        long totalPOs = PurchaseOrder.countByVendor(vendor)
        long totalQuotations = Quotation.countByVendor(vendor)
        [
            vendor        : toMap(vendor),
            totalPOs      : totalPOs,
            totalQuotations: totalQuotations
        ]
    }

    private Map toMap(Vendor vendor) {
        [
            id               : vendor.id,
            vendorCode       : vendor.vendorCode,
            name             : vendor.name,
            contactPerson    : vendor.contactPerson,
            email            : vendor.email,
            phone            : vendor.phone,
            alternatePhone   : vendor.alternatePhone,
            address          : vendor.address,
            city             : vendor.city,
            state            : vendor.state,
            pincode          : vendor.pincode,
            country          : vendor.country,
            gstNumber        : vendor.gstNumber,
            panNumber        : vendor.panNumber,
            bankName         : vendor.bankName,
            bankAccountNumber: vendor.bankAccountNumber,
            bankIfscCode     : vendor.bankIfscCode,
            paymentTerms     : vendor.paymentTerms,
            vendorType       : vendor.vendorType,
            creditLimit      : vendor.creditLimit,
            creditDays       : vendor.creditDays,
            status           : vendor.status,
            notes            : vendor.notes,
            dateCreated      : vendor.dateCreated,
            lastUpdated      : vendor.lastUpdated
        ]
    }
}
