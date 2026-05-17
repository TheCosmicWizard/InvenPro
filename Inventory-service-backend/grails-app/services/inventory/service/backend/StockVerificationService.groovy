package inventory.service.backend

import grails.gorm.transactions.Transactional
import inventory.service.backend.util.NumberGenerator

/**
 * StockVerificationService - physical stock audit management
 */
@Transactional
class StockVerificationService {

    NumberGenerator numberGenerator

    Map list(Map params) {
        int page = (params.page ?: 1) as int
        int pageSize = (params.pageSize ?: 10) as int
        String search = params.search ?: ''
        String status = params.status ?: ''

        def criteria = StockVerification.createCriteria()
        def results = criteria.list(max: pageSize, offset: (page - 1) * pageSize) {
            eq('deleted', false)
            if (search) {
                or {
                    ilike('verificationNumber', "%${search}%")
                    ilike('verifiedBy', "%${search}%")
                    ilike('location', "%${search}%")
                }
            }
            if (status) eq('status', status.toUpperCase())
            order('verificationDate', 'desc')
        }

        long total = StockVerification.countByDeleted(false)
        [data: results.collect { toMap(it) }, total: total, page: page, pageSize: pageSize]
    }

    Map get(Long id) {
        StockVerification sv = StockVerification.get(id)
        if (!sv || sv.deleted) throw new RuntimeException('Stock verification not found')
        toDetailMap(sv)
    }

    Map create(Map data) {
        StockVerification sv = new StockVerification(
            verificationNumber: numberGenerator.generateVerificationNumber(),
            verificationDate  : new Date(),
            verifiedBy        : data.verifiedBy,
            supervisedBy      : data.supervisedBy,
            location          : data.location,
            status            : 'PENDING',
            remarks           : data.remarks,
            createdBy         : data.createdBy
        )
        sv.save(failOnError: true)

        // Auto-populate items from current stock
        List<StockEntry> stockEntries = data.location ?
            StockEntry.findAllByLocation(data.location as String) :
            StockEntry.list()

        stockEntries.each { stock ->
            new StockVerificationItem(
                stockVerification: sv,
                inventoryItem    : stock.inventoryItem,
                systemQuantity   : stock.currentQuantity,
                physicalQuantity : null,
                variance         : null,
                status           : 'PENDING'
            ).save(failOnError: true)
        }

        toDetailMap(sv)
    }

    Map recordCounts(Long id, List<Map> counts, Map data) {
        StockVerification sv = StockVerification.get(id)
        if (!sv || sv.deleted) throw new RuntimeException('Stock verification not found')
        if (!['PENDING', 'IN_PROGRESS'].contains(sv.status)) {
            throw new RuntimeException('Verification is not in an editable state')
        }

        sv.status = 'IN_PROGRESS'
        sv.updatedBy = data.updatedBy
        sv.save(failOnError: true)

        counts.each { countData ->
            StockVerificationItem item = StockVerificationItem.get(countData.id as Long)
            if (item && item.stockVerification.id == sv.id) {
                BigDecimal physical = countData.physicalQuantity as BigDecimal
                item.physicalQuantity = physical
                item.variance = physical - (item.systemQuantity ?: 0)
                item.varianceReason = countData.varianceReason
                item.status = item.variance == 0 ? 'VERIFIED' : 'DISCREPANCY'
                item.remarks = countData.remarks
                item.save(failOnError: true)
            }
        }

        toDetailMap(sv)
    }

    Map complete(Long id, Map data) {
        StockVerification sv = StockVerification.get(id)
        if (!sv || sv.deleted) throw new RuntimeException('Stock verification not found')
        if (sv.status != 'IN_PROGRESS') throw new RuntimeException('Verification must be IN_PROGRESS to complete')

        sv.status = 'COMPLETED'
        sv.updatedBy = data.updatedBy
        sv.save(failOnError: true)
        toMap(sv)
    }

    Map approve(Long id, Map data) {
        StockVerification sv = StockVerification.get(id)
        if (!sv || sv.deleted) throw new RuntimeException('Stock verification not found')
        if (sv.status != 'COMPLETED') throw new RuntimeException('Only COMPLETED verifications can be approved')

        sv.status = 'APPROVED'
        sv.approvedBy = data.approvedBy
        sv.approvedDate = new Date()
        sv.updatedBy = data.updatedBy
        sv.save(failOnError: true)

        // Apply stock adjustments for discrepancies
        StockVerificationItem.findAllByStockVerificationAndStatus(sv, 'DISCREPANCY').each { item ->
            StockEntry stock = StockEntry.findByInventoryItem(item.inventoryItem)
            if (stock && item.physicalQuantity != null) {
                BigDecimal prevQty = stock.currentQuantity
                stock.currentQuantity = item.physicalQuantity
                stock.availableQuantity = stock.currentQuantity - stock.reservedQuantity
                stock.save(failOnError: true)

                new StockTransaction(
                    inventoryItem   : item.inventoryItem,
                    transactionType : 'ADJUSTMENT',
                    quantity        : item.variance.abs(),
                    previousQuantity: prevQty,
                    newQuantity     : stock.currentQuantity,
                    referenceType   : 'STOCK_VERIFICATION',
                    referenceNumber : sv.verificationNumber,
                    remarks         : "Stock verification adjustment: ${item.varianceReason ?: 'Physical count'}",
                    transactionDate : new Date(),
                    createdBy       : data.approvedBy
                ).save(failOnError: true)
            }
        }

        toMap(sv)
    }

    void delete(Long id) {
        StockVerification sv = StockVerification.get(id)
        if (!sv || sv.deleted) throw new RuntimeException('Stock verification not found')
        if (!['PENDING'].contains(sv.status)) throw new RuntimeException('Only PENDING verifications can be deleted')
        sv.deleted = true
        sv.deletedAt = new Date()
        sv.save(failOnError: true)
    }

    private Map toMap(StockVerification sv) {
        long totalItems = StockVerificationItem.countByStockVerification(sv)
        long discrepancies = StockVerificationItem.countByStockVerificationAndStatus(sv, 'DISCREPANCY')
        [
            id                : sv.id,
            verificationNumber: sv.verificationNumber,
            verificationDate  : sv.verificationDate,
            verifiedBy        : sv.verifiedBy,
            supervisedBy      : sv.supervisedBy,
            location          : sv.location,
            status            : sv.status,
            totalItems        : totalItems,
            discrepancies     : discrepancies,
            approvedBy        : sv.approvedBy,
            approvedDate      : sv.approvedDate,
            dateCreated       : sv.dateCreated
        ]
    }

    private Map toDetailMap(StockVerification sv) {
        List<Map> items = StockVerificationItem.findAllByStockVerification(sv).collect { item ->
            [
                id              : item.id,
                itemId          : item.inventoryItem?.id,
                itemCode        : item.inventoryItem?.itemCode,
                itemName        : item.inventoryItem?.name,
                unit            : item.inventoryItem?.unit,
                systemQuantity  : item.systemQuantity,
                physicalQuantity: item.physicalQuantity,
                variance        : item.variance,
                varianceReason  : item.varianceReason,
                status          : item.status,
                remarks         : item.remarks
            ]
        }
        toMap(sv) + [remarks: sv.remarks, items: items]
    }
}
