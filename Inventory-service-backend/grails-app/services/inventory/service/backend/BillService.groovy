package inventory.service.backend

import grails.gorm.transactions.Transactional
import inventory.service.backend.util.NumberGenerator

import java.text.SimpleDateFormat

/**
 * BillService - bill/payment management
 */
@Transactional
class BillService {

    NumberGenerator numberGenerator

    Map list(Map params) {
        int page = (params.page ?: 1) as int
        int pageSize = (params.pageSize ?: 10) as int
        String search = params.search ?: ''
        String status = params.status ?: ''

        def criteria = Bill.createCriteria()
        def results = criteria.list(max: pageSize, offset: (page - 1) * pageSize) {
            eq('deleted', false)
            if (search) {
                or {
                    ilike('billNumber', "%${search}%")
                    ilike('description', "%${search}%")
                }
            }
            if (status) eq('status', status.toUpperCase())
            order('billDate', 'desc')
        }

        long total = Bill.countByDeleted(false)
        [data: results.collect { toMap(it) }, total: total, page: page, pageSize: pageSize]
    }

    Map get(Long id) {
        Bill bill = Bill.get(id)
        if (!bill || bill.deleted) throw new RuntimeException('Bill not found')
        toMap(bill)
    }

    Map create(Map data) {
        BigDecimal amount = data.amount ? data.amount as BigDecimal : 0
        Bill bill = new Bill(
            billNumber    : numberGenerator.generateBillNumber(),
            billDate      : parseDate(data.billDate as String) ?: new Date(),
            dueDate       : parseDate(data.dueDate as String),
            vendor        : data.vendorId ? Vendor.get(data.vendorId as Long) : null,
            invoice       : data.invoiceId ? Invoice.get(data.invoiceId as Long) : null,
            billType      : data.billType ?: 'VENDOR',
            status        : 'UNPAID',
            amount        : amount,
            paidAmount    : 0,
            balanceAmount : amount,
            description   : data.description,
            remarks       : data.remarks,
            createdBy     : data.createdBy
        )
        bill.save(failOnError: true)
        toMap(bill)
    }

    Map recordPayment(Long id, Map data) {
        Bill bill = Bill.get(id)
        if (!bill || bill.deleted) throw new RuntimeException('Bill not found')
        if (bill.status == 'PAID') throw new RuntimeException('Bill is already paid')

        BigDecimal paymentAmount = data.amount as BigDecimal
        if (paymentAmount > bill.balanceAmount) {
            throw new RuntimeException('Payment exceeds balance amount')
        }

        bill.paidAmount += paymentAmount
        bill.balanceAmount = bill.amount - bill.paidAmount
        bill.paymentMode = data.paymentMode
        bill.paymentDate = new Date()
        bill.paymentReference = data.paymentReference
        bill.status = bill.balanceAmount <= 0 ? 'PAID' : 'PARTIALLY_PAID'
        bill.updatedBy = data.updatedBy
        bill.save(failOnError: true)
        toMap(bill)
    }

    void delete(Long id) {
        Bill bill = Bill.get(id)
        if (!bill || bill.deleted) throw new RuntimeException('Bill not found')
        if (bill.status == 'PAID') throw new RuntimeException('Paid bills cannot be deleted')
        bill.deleted = true
        bill.deletedAt = new Date()
        bill.save(failOnError: true)
    }

    private Date parseDate(String dateStr) {
        if (!dateStr) return null
        try { return new SimpleDateFormat('yyyy-MM-dd').parse(dateStr) } catch (Exception e) { return null }
    }

    private Map toMap(Bill bill) {
        [
            id              : bill.id,
            billNumber      : bill.billNumber,
            billDate        : bill.billDate,
            dueDate         : bill.dueDate,
            vendorId        : bill.vendor?.id,
            vendorName      : bill.vendor?.name,
            invoiceNumber   : bill.invoice?.invoiceNumber,
            billType        : bill.billType,
            status          : bill.status,
            amount          : bill.amount,
            paidAmount      : bill.paidAmount,
            balanceAmount   : bill.balanceAmount,
            paymentMode     : bill.paymentMode,
            paymentDate     : bill.paymentDate,
            paymentReference: bill.paymentReference,
            description     : bill.description,
            remarks         : bill.remarks,
            dateCreated     : bill.dateCreated,
            lastUpdated     : bill.lastUpdated
        ]
    }
}
