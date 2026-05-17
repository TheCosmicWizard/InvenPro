package inventory.service.backend

import grails.gorm.transactions.Transactional
import inventory.service.backend.util.NumberGenerator

import java.text.SimpleDateFormat

/**
 * AdvanceRequestService - advance payment request management
 */
@Transactional
class AdvanceRequestService {

    NumberGenerator numberGenerator

    Map list(Map params) {
        int page = (params.page ?: 1) as int
        int pageSize = (params.pageSize ?: 10) as int
        String search = params.search ?: ''
        String status = params.status ?: ''

        def criteria = AdvanceRequest.createCriteria()
        def results = criteria.list(max: pageSize, offset: (page - 1) * pageSize) {
            eq('deleted', false)
            if (search) {
                or {
                    ilike('requestNumber', "%${search}%")
                    ilike('purpose', "%${search}%")
                }
            }
            if (status) eq('status', status.toUpperCase())
            order('requestDate', 'desc')
        }

        long total = AdvanceRequest.countByDeleted(false)
        [data: results.collect { toMap(it) }, total: total, page: page, pageSize: pageSize]
    }

    Map get(Long id) {
        AdvanceRequest ar = AdvanceRequest.get(id)
        if (!ar || ar.deleted) throw new RuntimeException('Advance request not found')
        toMap(ar)
    }

    Map create(Map data) {
        AdvanceRequest ar = new AdvanceRequest(
            requestNumber  : numberGenerator.generateAdvanceRequestNumber(),
            requestDate    : new Date(),
            vendor         : data.vendorId ? Vendor.get(data.vendorId as Long) : null,
            purchaseOrder  : data.poId ? PurchaseOrder.get(data.poId as Long) : null,
            requestedAmount: data.requestedAmount ? data.requestedAmount as BigDecimal : 0,
            approvedAmount : 0,
            paidAmount     : 0,
            purpose        : data.purpose,
            status         : 'PENDING',
            priority       : data.priority ?: 'NORMAL',
            remarks        : data.remarks,
            createdBy      : data.createdBy
        )
        ar.save(failOnError: true)
        toMap(ar)
    }

    Map approve(Long id, Map data) {
        AdvanceRequest ar = AdvanceRequest.get(id)
        if (!ar || ar.deleted) throw new RuntimeException('Advance request not found')
        if (ar.status != 'PENDING') throw new RuntimeException('Only PENDING requests can be approved')

        ar.status = 'APPROVED'
        ar.approvedAmount = data.approvedAmount ? data.approvedAmount as BigDecimal : ar.requestedAmount
        ar.approvedBy = data.approvedBy
        ar.approvedDate = new Date()
        ar.updatedBy = data.updatedBy
        ar.save(failOnError: true)
        toMap(ar)
    }

    Map reject(Long id, Map data) {
        AdvanceRequest ar = AdvanceRequest.get(id)
        if (!ar || ar.deleted) throw new RuntimeException('Advance request not found')
        if (ar.status != 'PENDING') throw new RuntimeException('Only PENDING requests can be rejected')

        ar.status = 'REJECTED'
        ar.rejectionReason = data.rejectionReason
        ar.approvedBy = data.approvedBy
        ar.approvedDate = new Date()
        ar.updatedBy = data.updatedBy
        ar.save(failOnError: true)
        toMap(ar)
    }

    Map recordPayment(Long id, Map data) {
        AdvanceRequest ar = AdvanceRequest.get(id)
        if (!ar || ar.deleted) throw new RuntimeException('Advance request not found')
        if (ar.status != 'APPROVED') throw new RuntimeException('Only APPROVED requests can be paid')

        ar.paidAmount = data.amount ? data.amount as BigDecimal : ar.approvedAmount
        ar.paymentMode = data.paymentMode
        ar.paymentDate = new Date()
        ar.paymentReference = data.paymentReference
        ar.status = 'PAID'
        ar.updatedBy = data.updatedBy
        ar.save(failOnError: true)
        toMap(ar)
    }

    void delete(Long id) {
        AdvanceRequest ar = AdvanceRequest.get(id)
        if (!ar || ar.deleted) throw new RuntimeException('Advance request not found')
        if (!['PENDING', 'REJECTED'].contains(ar.status)) {
            throw new RuntimeException('Only PENDING or REJECTED requests can be deleted')
        }
        ar.deleted = true
        ar.deletedAt = new Date()
        ar.save(failOnError: true)
    }

    private Date parseDate(String dateStr) {
        if (!dateStr) return null
        try { return new SimpleDateFormat('yyyy-MM-dd').parse(dateStr) } catch (Exception e) { return null }
    }

    private Map toMap(AdvanceRequest ar) {
        [
            id              : ar.id,
            requestNumber   : ar.requestNumber,
            requestDate     : ar.requestDate,
            vendorId        : ar.vendor?.id,
            vendorName      : ar.vendor?.name,
            poNumber        : ar.purchaseOrder?.poNumber,
            requestedAmount : ar.requestedAmount,
            approvedAmount  : ar.approvedAmount,
            paidAmount      : ar.paidAmount,
            purpose         : ar.purpose,
            status          : ar.status,
            priority        : ar.priority,
            approvedBy      : ar.approvedBy,
            approvedDate    : ar.approvedDate,
            rejectionReason : ar.rejectionReason,
            paymentMode     : ar.paymentMode,
            paymentDate     : ar.paymentDate,
            paymentReference: ar.paymentReference,
            remarks         : ar.remarks,
            dateCreated     : ar.dateCreated,
            lastUpdated     : ar.lastUpdated
        ]
    }
}
