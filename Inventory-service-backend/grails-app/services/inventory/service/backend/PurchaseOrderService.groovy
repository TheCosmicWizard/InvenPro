package inventory.service.backend

import grails.gorm.transactions.Transactional
import inventory.service.backend.util.NumberGenerator

import java.text.SimpleDateFormat

/**
 * PurchaseOrderService - purchase order lifecycle management
 */
@Transactional
class PurchaseOrderService {

    NumberGenerator numberGenerator

    Map list(Map params) {
        int page = (params.page ?: 1) as int
        int pageSize = (params.pageSize ?: 10) as int
        String search = params.search ?: ''
        String status = params.status ?: ''
        Long vendorId = params.vendorId ? params.vendorId as Long : null

        def criteria = PurchaseOrder.createCriteria()
        def results = criteria.list(max: pageSize, offset: (page - 1) * pageSize) {
            eq('deleted', false)
            if (search) {
                or {
                    ilike('poNumber', "%${search}%")
                    vendor { ilike('name', "%${search}%") }
                }
            }
            if (status) eq('status', status.toUpperCase())
            if (vendorId) vendor { eq('id', vendorId) }
            order(params.sort ?: 'poDate', params.order ?: 'desc')
        }

        long total = PurchaseOrder.countByDeleted(false)
        [data: results.collect { toMap(it) }, total: total, page: page, pageSize: pageSize]
    }

    Map get(Long id) {
        PurchaseOrder po = PurchaseOrder.get(id)
        if (!po || po.deleted) throw new RuntimeException('Purchase order not found')
        toDetailMap(po)
    }

    Map create(Map data) {
        Vendor vendor = Vendor.get(data.vendorId as Long)
        if (!vendor) throw new RuntimeException('Vendor not found')

        PurchaseOrder po = new PurchaseOrder(
            poNumber            : numberGenerator.generatePONumber(),
            poDate              : parseDate(data.poDate as String) ?: new Date(),
            expectedDeliveryDate: parseDate(data.expectedDeliveryDate as String),
            vendor              : vendor,
            purchaseRequisition : data.requisitionId ? PurchaseRequisition.get(data.requisitionId as Long) : null,
            quotation           : data.quotationId ? Quotation.get(data.quotationId as Long) : null,
            status              : 'DRAFT',
            paymentTerms        : data.paymentTerms,
            deliveryAddress     : data.deliveryAddress,
            shippingMethod      : data.shippingMethod,
            remarks             : data.remarks,
            createdBy           : data.createdBy
        )
        po.save(failOnError: true)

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

            new PurchaseOrderItem(
                purchaseOrder  : po,
                inventoryItem  : invItem,
                orderedQuantity: qty,
                pendingQuantity: qty,
                unitPrice      : unitPrice,
                discountPercent: discount,
                taxPercent     : tax,
                totalPrice     : lineTotal,
                remarks        : itemData.remarks
            ).save(failOnError: true)

            subtotal += qty * unitPrice * (1 - discount / 100)
            taxTotal += qty * unitPrice * (1 - discount / 100) * (tax / 100)
        }

        po.subtotal = subtotal
        po.taxAmount = taxTotal
        po.discountAmount = data.discountAmount ? data.discountAmount as BigDecimal : 0
        po.shippingCharges = data.shippingCharges ? data.shippingCharges as BigDecimal : 0
        po.totalAmount = subtotal + taxTotal + po.shippingCharges - po.discountAmount
        po.save(failOnError: true)

        toDetailMap(po)
    }

    Map updateStatus(Long id, String status, Map data) {
        PurchaseOrder po = PurchaseOrder.get(id)
        if (!po || po.deleted) throw new RuntimeException('Purchase order not found')

        List<String> validTransitions = [
            'DRAFT->APPROVED', 'DRAFT->CANCELLED',
            'APPROVED->SENT', 'APPROVED->CANCELLED',
            'SENT->PARTIAL', 'SENT->RECEIVED', 'SENT->CANCELLED',
            'PARTIAL->RECEIVED', 'PARTIAL->CANCELLED',
            'RECEIVED->CLOSED'
        ]

        String transition = "${po.status}->${status.toUpperCase()}"
        if (!validTransitions.contains(transition)) {
            throw new RuntimeException("Invalid status transition: ${transition}")
        }

        po.status = status.toUpperCase()
        if (status.toUpperCase() == 'APPROVED') {
            po.approvedBy = data.approvedBy
            po.approvedDate = new Date()
        }
        if (status.toUpperCase() == 'CANCELLED') {
            po.cancelReason = data.cancelReason
        }
        po.updatedBy = data.updatedBy
        po.save(failOnError: true)
        toMap(po)
    }

    void delete(Long id) {
        PurchaseOrder po = PurchaseOrder.get(id)
        if (!po || po.deleted) throw new RuntimeException('Purchase order not found')
        if (po.status != 'DRAFT') throw new RuntimeException('Only DRAFT purchase orders can be deleted')
        po.deleted = true
        po.deletedAt = new Date()
        po.save(failOnError: true)
    }

    private Date parseDate(String dateStr) {
        if (!dateStr) return null
        try { return new SimpleDateFormat('yyyy-MM-dd').parse(dateStr) } catch (Exception e) { return null }
    }

    private Map toMap(PurchaseOrder po) {
        [
            id                  : po.id,
            poNumber            : po.poNumber,
            poDate              : po.poDate,
            expectedDeliveryDate: po.expectedDeliveryDate,
            vendorId            : po.vendor?.id,
            vendorName          : po.vendor?.name,
            status              : po.status,
            totalAmount         : po.totalAmount,
            itemCount           : PurchaseOrderItem.countByPurchaseOrder(po),
            createdBy           : po.createdBy,
            dateCreated         : po.dateCreated,
            lastUpdated         : po.lastUpdated
        ]
    }

    private Map toDetailMap(PurchaseOrder po) {
        List<Map> items = PurchaseOrderItem.findAllByPurchaseOrder(po).collect { item ->
            [
                id             : item.id,
                itemId         : item.inventoryItem?.id,
                itemCode       : item.inventoryItem?.itemCode,
                itemName       : item.inventoryItem?.name,
                unit           : item.inventoryItem?.unit,
                orderedQuantity: item.orderedQuantity,
                receivedQty    : item.receivedQuantity,
                pendingQty     : item.pendingQuantity,
                unitPrice      : item.unitPrice,
                discountPercent: item.discountPercent,
                taxPercent     : item.taxPercent,
                totalPrice     : item.totalPrice,
                remarks        : item.remarks
            ]
        }
        toMap(po) + [
            subtotal       : po.subtotal,
            taxAmount      : po.taxAmount,
            discountAmount : po.discountAmount,
            shippingCharges: po.shippingCharges,
            paymentTerms   : po.paymentTerms,
            deliveryAddress: po.deliveryAddress,
            shippingMethod : po.shippingMethod,
            approvedBy     : po.approvedBy,
            approvedDate   : po.approvedDate,
            remarks        : po.remarks,
            items          : items
        ]
    }
}
