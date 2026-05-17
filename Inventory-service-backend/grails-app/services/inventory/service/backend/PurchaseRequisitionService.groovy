package inventory.service.backend

import grails.gorm.transactions.Transactional
import inventory.service.backend.util.NumberGenerator

import java.text.SimpleDateFormat

/**
 * PurchaseRequisitionService - internal purchase request management
 */
@Transactional
class PurchaseRequisitionService {

    NumberGenerator numberGenerator

    Map list(Map params) {
        int page = (params.page ?: 1) as int
        int pageSize = (params.pageSize ?: 10) as int
        String search = params.search ?: ''
        String status = params.status ?: ''
        String department = params.department ?: ''

        def criteria = PurchaseRequisition.createCriteria()
        def results = criteria.list(max: pageSize, offset: (page - 1) * pageSize) {
            eq('deleted', false)
            if (search) {
                or {
                    ilike('requisitionNumber', "%${search}%")
                    ilike('requestedBy', "%${search}%")
                    ilike('department', "%${search}%")
                }
            }
            if (status) eq('status', status.toUpperCase())
            if (department) ilike('department', "%${department}%")
            order('requisitionDate', 'desc')
        }

        long total = PurchaseRequisition.countByDeleted(false)
        [data: results.collect { toMap(it) }, total: total, page: page, pageSize: pageSize]
    }

    Map get(Long id) {
        PurchaseRequisition pr = PurchaseRequisition.get(id)
        if (!pr || pr.deleted) throw new RuntimeException('Purchase requisition not found')
        toDetailMap(pr)
    }

    Map create(Map data) {
        PurchaseRequisition pr = new PurchaseRequisition(
            requisitionNumber: numberGenerator.generatePRNumber(),
            requisitionDate  : new Date(),
            requiredDate     : parseDate(data.requiredDate as String),
            requestedBy      : data.requestedBy,
            department       : data.department,
            priority         : data.priority ?: 'NORMAL',
            status           : 'DRAFT',
            purpose          : data.purpose,
            remarks          : data.remarks,
            createdBy        : data.createdBy
        )
        pr.save(failOnError: true)

        BigDecimal estimatedValue = 0
        (data.items as List<Map>)?.each { itemData ->
            InventoryItem invItem = InventoryItem.get(itemData.itemId as Long)
            if (!invItem) throw new RuntimeException("Item ${itemData.itemId} not found")

            BigDecimal qty = itemData.quantity as BigDecimal
            BigDecimal unitPrice = (itemData.estimatedUnitPrice ?: invItem.unitPrice ?: 0) as BigDecimal

            new PurchaseRequisitionItem(
                purchaseRequisition: pr,
                inventoryItem      : invItem,
                requestedQuantity  : qty,
                estimatedUnitPrice : unitPrice,
                estimatedTotalPrice: qty * unitPrice,
                justification      : itemData.justification,
                remarks            : itemData.remarks
            ).save(failOnError: true)

            estimatedValue += qty * unitPrice
        }

        pr.estimatedValue = estimatedValue
        pr.save(failOnError: true)
        toDetailMap(pr)
    }

    Map approve(Long id, Map data) {
        PurchaseRequisition pr = PurchaseRequisition.get(id)
        if (!pr || pr.deleted) throw new RuntimeException('Purchase requisition not found')
        if (pr.status != 'SUBMITTED') throw new RuntimeException('Only SUBMITTED requisitions can be approved')

        pr.status = 'APPROVED'
        pr.approvedBy = data.approvedBy
        pr.approvedDate = new Date()
        pr.updatedBy = data.updatedBy
        pr.save(failOnError: true)
        toMap(pr)
    }

    Map reject(Long id, Map data) {
        PurchaseRequisition pr = PurchaseRequisition.get(id)
        if (!pr || pr.deleted) throw new RuntimeException('Purchase requisition not found')
        if (pr.status != 'SUBMITTED') throw new RuntimeException('Only SUBMITTED requisitions can be rejected')

        pr.status = 'REJECTED'
        pr.rejectionReason = data.rejectionReason
        pr.approvedBy = data.approvedBy
        pr.approvedDate = new Date()
        pr.updatedBy = data.updatedBy
        pr.save(failOnError: true)
        toMap(pr)
    }

    Map submit(Long id, Map data) {
        PurchaseRequisition pr = PurchaseRequisition.get(id)
        if (!pr || pr.deleted) throw new RuntimeException('Purchase requisition not found')
        if (pr.status != 'DRAFT') throw new RuntimeException('Only DRAFT requisitions can be submitted')

        pr.status = 'SUBMITTED'
        pr.updatedBy = data.updatedBy
        pr.save(failOnError: true)
        toMap(pr)
    }

    void delete(Long id) {
        PurchaseRequisition pr = PurchaseRequisition.get(id)
        if (!pr || pr.deleted) throw new RuntimeException('Purchase requisition not found')
        if (!['DRAFT', 'REJECTED'].contains(pr.status)) {
            throw new RuntimeException('Only DRAFT or REJECTED requisitions can be deleted')
        }
        pr.deleted = true
        pr.deletedAt = new Date()
        pr.save(failOnError: true)
    }

    private Date parseDate(String dateStr) {
        if (!dateStr) return null
        try { return new SimpleDateFormat('yyyy-MM-dd').parse(dateStr) } catch (Exception e) { return null }
    }

    private Map toMap(PurchaseRequisition pr) {
        [
            id               : pr.id,
            requisitionNumber: pr.requisitionNumber,
            requisitionDate  : pr.requisitionDate,
            requiredDate     : pr.requiredDate,
            requestedBy      : pr.requestedBy,
            department       : pr.department,
            priority         : pr.priority,
            status           : pr.status,
            estimatedValue   : pr.estimatedValue,
            approvedBy       : pr.approvedBy,
            approvedDate     : pr.approvedDate,
            dateCreated      : pr.dateCreated
        ]
    }

    private Map toDetailMap(PurchaseRequisition pr) {
        List<Map> items = PurchaseRequisitionItem.findAllByPurchaseRequisition(pr).collect { item ->
            [
                id                 : item.id,
                itemId             : item.inventoryItem?.id,
                itemCode           : item.inventoryItem?.itemCode,
                itemName           : item.inventoryItem?.name,
                unit               : item.inventoryItem?.unit,
                requestedQuantity  : item.requestedQuantity,
                approvedQuantity   : item.approvedQuantity,
                estimatedUnitPrice : item.estimatedUnitPrice,
                estimatedTotalPrice: item.estimatedTotalPrice,
                justification      : item.justification,
                remarks            : item.remarks
            ]
        }
        toMap(pr) + [
            purpose        : pr.purpose,
            rejectionReason: pr.rejectionReason,
            remarks        : pr.remarks,
            items          : items
        ]
    }
}
