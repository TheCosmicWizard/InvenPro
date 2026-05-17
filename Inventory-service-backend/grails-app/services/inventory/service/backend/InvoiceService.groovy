package inventory.service.backend

import grails.gorm.transactions.Transactional
import inventory.service.backend.util.NumberGenerator

import java.text.SimpleDateFormat

/**
 * InvoiceService - vendor invoice management and payment tracking
 */
@Transactional
class InvoiceService {

    NumberGenerator numberGenerator

    Map list(Map params) {
        int page = (params.page ?: 1) as int
        int pageSize = (params.pageSize ?: 10) as int
        String search = params.search ?: ''
        String status = params.status ?: ''
        Long vendorId = params.vendorId ? params.vendorId as Long : null

        def criteria = Invoice.createCriteria()
        def results = criteria.list(max: pageSize, offset: (page - 1) * pageSize) {
            eq('deleted', false)
            if (search) {
                or {
                    ilike('invoiceNumber', "%${search}%")
                    ilike('vendorInvoiceNumber', "%${search}%")
                    vendor { ilike('name', "%${search}%") }
                }
            }
            if (status) eq('status', status.toUpperCase())
            if (vendorId) vendor { eq('id', vendorId) }
            order('invoiceDate', 'desc')
        }

        long total = Invoice.countByDeleted(false)
        [data: results.collect { toMap(it) }, total: total, page: page, pageSize: pageSize]
    }

    Map get(Long id) {
        Invoice invoice = Invoice.get(id)
        if (!invoice || invoice.deleted) throw new RuntimeException('Invoice not found')
        toMap(invoice)
    }

    Map create(Map data) {
        Vendor vendor = Vendor.get(data.vendorId as Long)
        if (!vendor) throw new RuntimeException('Vendor not found')

        BigDecimal subtotal = data.subtotal ? data.subtotal as BigDecimal : 0
        BigDecimal taxAmount = data.taxAmount ? data.taxAmount as BigDecimal : 0
        BigDecimal discountAmount = data.discountAmount ? data.discountAmount as BigDecimal : 0
        BigDecimal total = data.totalAmount ? data.totalAmount as BigDecimal : (subtotal + taxAmount - discountAmount)

        Invoice invoice = new Invoice(
            invoiceNumber      : numberGenerator.generateInvoiceNumber(),
            vendorInvoiceNumber: data.vendorInvoiceNumber,
            invoiceDate        : parseDate(data.invoiceDate as String) ?: new Date(),
            dueDate            : parseDate(data.dueDate as String),
            vendor             : vendor,
            purchaseOrder      : data.poId ? PurchaseOrder.get(data.poId as Long) : null,
            materialInward     : data.inwardId ? MaterialInward.get(data.inwardId as Long) : null,
            status             : 'PENDING',
            subtotal           : subtotal,
            taxAmount          : taxAmount,
            discountAmount     : discountAmount,
            totalAmount        : total,
            paidAmount         : 0,
            balanceAmount      : total,
            remarks            : data.remarks,
            createdBy          : data.createdBy
        )
        invoice.save(failOnError: true)
        toMap(invoice)
    }

    Map recordPayment(Long id, Map data) {
        Invoice invoice = Invoice.get(id)
        if (!invoice || invoice.deleted) throw new RuntimeException('Invoice not found')
        if (invoice.status == 'PAID') throw new RuntimeException('Invoice is already fully paid')

        BigDecimal paymentAmount = data.amount as BigDecimal
        if (paymentAmount > invoice.balanceAmount) {
            throw new RuntimeException('Payment amount exceeds balance amount')
        }

        invoice.paidAmount += paymentAmount
        invoice.balanceAmount = invoice.totalAmount - invoice.paidAmount
        invoice.paymentMode = data.paymentMode
        invoice.paymentDate = new Date()
        invoice.paymentReference = data.paymentReference
        invoice.status = invoice.balanceAmount <= 0 ? 'PAID' : 'PARTIALLY_PAID'
        invoice.updatedBy = data.updatedBy
        invoice.save(failOnError: true)
        toMap(invoice)
    }

    Map approve(Long id, Map data) {
        Invoice invoice = Invoice.get(id)
        if (!invoice || invoice.deleted) throw new RuntimeException('Invoice not found')
        invoice.status = 'APPROVED'
        invoice.approvedBy = data.approvedBy
        invoice.approvedDate = new Date()
        invoice.updatedBy = data.updatedBy
        invoice.save(failOnError: true)
        toMap(invoice)
    }

    void delete(Long id) {
        Invoice invoice = Invoice.get(id)
        if (!invoice || invoice.deleted) throw new RuntimeException('Invoice not found')
        if (invoice.status == 'PAID') throw new RuntimeException('Paid invoices cannot be deleted')
        invoice.deleted = true
        invoice.deletedAt = new Date()
        invoice.save(failOnError: true)
    }

    private Date parseDate(String dateStr) {
        if (!dateStr) return null
        try { return new SimpleDateFormat('yyyy-MM-dd').parse(dateStr) } catch (Exception e) { return null }
    }

    private Map toMap(Invoice invoice) {
        [
            id                 : invoice.id,
            invoiceNumber      : invoice.invoiceNumber,
            vendorInvoiceNumber: invoice.vendorInvoiceNumber,
            invoiceDate        : invoice.invoiceDate,
            dueDate            : invoice.dueDate,
            vendorId           : invoice.vendor?.id,
            vendorName         : invoice.vendor?.name,
            poNumber           : invoice.purchaseOrder?.poNumber,
            status             : invoice.status,
            subtotal           : invoice.subtotal,
            taxAmount          : invoice.taxAmount,
            discountAmount     : invoice.discountAmount,
            totalAmount        : invoice.totalAmount,
            paidAmount         : invoice.paidAmount,
            balanceAmount      : invoice.balanceAmount,
            paymentMode        : invoice.paymentMode,
            paymentDate        : invoice.paymentDate,
            paymentReference   : invoice.paymentReference,
            approvedBy         : invoice.approvedBy,
            approvedDate       : invoice.approvedDate,
            remarks            : invoice.remarks,
            dateCreated        : invoice.dateCreated,
            lastUpdated        : invoice.lastUpdated
        ]
    }
}
