package inventory.service.backend

import grails.gorm.transactions.Transactional
import inventory.service.backend.util.NumberGenerator

import java.text.SimpleDateFormat

/**
 * QuotationService - vendor quotation management
 */
@Transactional
class QuotationService {

    NumberGenerator numberGenerator

    Map list(Map params) {
        int page = (params.page ?: 1) as int
        int pageSize = (params.pageSize ?: 10) as int
        String search = params.search ?: ''
        String status = params.status ?: ''
        Long vendorId = params.vendorId ? params.vendorId as Long : null

        def criteria = Quotation.createCriteria()
        def results = criteria.list(max: pageSize, offset: (page - 1) * pageSize) {
            eq('deleted', false)
            if (search) {
                or {
                    ilike('quotationNumber', "%${search}%")
                    vendor { ilike('name', "%${search}%") }
                }
            }
            if (status) eq('status', status.toUpperCase())
            if (vendorId) vendor { eq('id', vendorId) }
            order('quotationDate', 'desc')
        }

        long total = Quotation.countByDeleted(false)
        [data: results.collect { toMap(it) }, total: total, page: page, pageSize: pageSize]
    }

    Map get(Long id) {
        Quotation q = Quotation.get(id)
        if (!q || q.deleted) throw new RuntimeException('Quotation not found')
        toDetailMap(q)
    }

    Map create(Map data) {
        Vendor vendor = Vendor.get(data.vendorId as Long)
        if (!vendor) throw new RuntimeException('Vendor not found')

        Quotation q = new Quotation(
            quotationNumber    : numberGenerator.generateQuotationNumber(),
            quotationDate      : new Date(),
            validUntil         : parseDate(data.validUntil as String),
            vendor             : vendor,
            purchaseRequisition: data.requisitionId ? PurchaseRequisition.get(data.requisitionId as Long) : null,
            status             : 'DRAFT',
            paymentTerms       : data.paymentTerms,
            deliveryTerms      : data.deliveryTerms,
            remarks            : data.remarks,
            createdBy          : data.createdBy
        )
        q.save(failOnError: true)

        BigDecimal subtotal = 0
        BigDecimal taxTotal = 0

        (data.items as List<Map>)?.each { itemData ->
            InventoryItem invItem = InventoryItem.get(itemData.itemId as Long)
            if (!invItem) throw new RuntimeException("Item ${itemData.itemId} not found")

            BigDecimal qty = itemData.quantity as BigDecimal
            BigDecimal unitPrice = itemData.unitPrice as BigDecimal
            BigDecimal discount = (itemData.discountPercent ?: 0) as BigDecimal
            BigDecimal tax = (itemData.taxPercent ?: 0) as BigDecimal
            BigDecimal lineTotal = qty * unitPrice * (1 - discount / 100) * (1 + tax / 100)

            new QuotationItem(
                quotation      : q,
                inventoryItem  : invItem,
                quantity       : qty,
                unitPrice      : unitPrice,
                discountPercent: discount,
                taxPercent     : tax,
                totalPrice     : lineTotal,
                deliveryDays   : itemData.deliveryDays,
                remarks        : itemData.remarks
            ).save(failOnError: true)

            subtotal += qty * unitPrice * (1 - discount / 100)
            taxTotal += qty * unitPrice * (1 - discount / 100) * (tax / 100)
        }

        q.subtotal = subtotal
        q.taxAmount = taxTotal
        q.discountAmount = data.discountAmount ? data.discountAmount as BigDecimal : 0
        q.totalAmount = subtotal + taxTotal - q.discountAmount
        q.save(failOnError: true)
        toDetailMap(q)
    }

    Map approve(Long id, Map data) {
        Quotation q = Quotation.get(id)
        if (!q || q.deleted) throw new RuntimeException('Quotation not found')
        q.status = 'APPROVED'
        q.approvedBy = data.approvedBy
        q.approvedDate = new Date()
        q.updatedBy = data.updatedBy
        q.save(failOnError: true)
        toMap(q)
    }

    void delete(Long id) {
        Quotation q = Quotation.get(id)
        if (!q || q.deleted) throw new RuntimeException('Quotation not found')
        q.deleted = true
        q.deletedAt = new Date()
        q.save(failOnError: true)
    }

    private Date parseDate(String dateStr) {
        if (!dateStr) return null
        try { return new SimpleDateFormat('yyyy-MM-dd').parse(dateStr) } catch (Exception e) { return null }
    }

    private Map toMap(Quotation q) {
        [
            id             : q.id,
            quotationNumber: q.quotationNumber,
            quotationDate  : q.quotationDate,
            validUntil     : q.validUntil,
            vendorId       : q.vendor?.id,
            vendorName     : q.vendor?.name,
            status         : q.status,
            totalAmount    : q.totalAmount,
            dateCreated    : q.dateCreated
        ]
    }

    private Map toDetailMap(Quotation q) {
        List<Map> items = QuotationItem.findAllByQuotation(q).collect { item ->
            [
                id             : item.id,
                itemId         : item.inventoryItem?.id,
                itemCode       : item.inventoryItem?.itemCode,
                itemName       : item.inventoryItem?.name,
                unit           : item.inventoryItem?.unit,
                quantity       : item.quantity,
                unitPrice      : item.unitPrice,
                discountPercent: item.discountPercent,
                taxPercent     : item.taxPercent,
                totalPrice     : item.totalPrice,
                deliveryDays   : item.deliveryDays,
                remarks        : item.remarks
            ]
        }
        toMap(q) + [
            subtotal      : q.subtotal,
            taxAmount     : q.taxAmount,
            discountAmount: q.discountAmount,
            paymentTerms  : q.paymentTerms,
            deliveryTerms : q.deliveryTerms,
            approvedBy    : q.approvedBy,
            approvedDate  : q.approvedDate,
            remarks       : q.remarks,
            items         : items
        ]
    }
}
