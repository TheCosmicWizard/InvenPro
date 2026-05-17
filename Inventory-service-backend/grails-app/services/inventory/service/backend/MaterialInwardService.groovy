package inventory.service.backend

import grails.gorm.transactions.Transactional
import inventory.service.backend.util.NumberGenerator

import java.text.SimpleDateFormat

/**
 * MaterialInwardService - goods receipt and stock update on inward
 */
@Transactional
class MaterialInwardService {

    NumberGenerator numberGenerator

    Map list(Map params) {
        int page = (params.page ?: 1) as int
        int pageSize = (params.pageSize ?: 10) as int
        String search = params.search ?: ''
        String status = params.status ?: ''

        def criteria = MaterialInward.createCriteria()
        def results = criteria.list(max: pageSize, offset: (page - 1) * pageSize) {
            eq('deleted', false)
            if (search) {
                or {
                    ilike('inwardNumber', "%${search}%")
                    ilike('deliveryNoteNumber', "%${search}%")
                    vendor { ilike('name', "%${search}%") }
                }
            }
            if (status) eq('status', status.toUpperCase())
            order('inwardDate', 'desc')
        }

        long total = MaterialInward.countByDeleted(false)
        [data: results.collect { toMap(it) }, total: total, page: page, pageSize: pageSize]
    }

    Map get(Long id) {
        MaterialInward inward = MaterialInward.get(id)
        if (!inward || inward.deleted) throw new RuntimeException('Material inward not found')
        toDetailMap(inward)
    }

    Map create(Map data) {
        Vendor vendor = Vendor.get(data.vendorId as Long)
        if (!vendor) throw new RuntimeException('Vendor not found')

        MaterialInward inward = new MaterialInward(
            inwardNumber      : numberGenerator.generateInwardNumber(),
            inwardDate        : parseDate(data.inwardDate as String) ?: new Date(),
            vendor            : vendor,
            purchaseOrder     : data.poId ? PurchaseOrder.get(data.poId as Long) : null,
            deliveryNoteNumber: data.deliveryNoteNumber,
            vehicleNumber     : data.vehicleNumber,
            receivedBy        : data.receivedBy,
            inspectedBy       : data.inspectedBy,
            status            : 'PENDING',
            remarks           : data.remarks,
            createdBy         : data.createdBy
        )
        inward.save(failOnError: true)

        BigDecimal totalValue = 0
        (data.items as List<Map>)?.each { itemData ->
            InventoryItem invItem = InventoryItem.get(itemData.itemId as Long)
            if (!invItem) throw new RuntimeException("Item ${itemData.itemId} not found")

            BigDecimal receivedQty = itemData.receivedQuantity as BigDecimal
            BigDecimal unitPrice = (itemData.unitPrice ?: invItem.unitPrice ?: 0) as BigDecimal
            BigDecimal lineTotal = receivedQty * unitPrice

            new MaterialInwardItem(
                materialInward  : inward,
                inventoryItem   : invItem,
                orderedQuantity : itemData.orderedQuantity ? itemData.orderedQuantity as BigDecimal : null,
                receivedQuantity: receivedQty,
                acceptedQuantity: receivedQty,
                rejectedQuantity: 0,
                unitPrice       : unitPrice,
                totalPrice      : lineTotal,
                batchNumber     : itemData.batchNumber,
                expiryDate      : parseDate(itemData.expiryDate as String),
                remarks         : itemData.remarks
            ).save(failOnError: true)

            totalValue += lineTotal
        }

        inward.totalValue = totalValue
        inward.save(failOnError: true)
        toDetailMap(inward)
    }

    Map accept(Long id, Map data) {
        MaterialInward inward = MaterialInward.get(id)
        if (!inward || inward.deleted) throw new RuntimeException('Material inward not found')
        if (!['PENDING', 'INSPECTED'].contains(inward.status)) {
            throw new RuntimeException('Only PENDING or INSPECTED inwards can be accepted')
        }

        inward.status = 'ACCEPTED'
        inward.inspectedBy = data.inspectedBy ?: inward.inspectedBy
        inward.updatedBy = data.updatedBy
        inward.save(failOnError: true)

        // Update stock for each accepted item
        MaterialInwardItem.findAllByMaterialInward(inward).each { item ->
            BigDecimal acceptedQty = item.acceptedQuantity ?: item.receivedQuantity
            updateStock(item.inventoryItem, acceptedQty, item.unitPrice, inward.inwardNumber, data.updatedBy)

            // Update PO received quantities
            if (inward.purchaseOrder) {
                PurchaseOrderItem poItem = PurchaseOrderItem.findByPurchaseOrderAndInventoryItem(
                    inward.purchaseOrder, item.inventoryItem)
                if (poItem) {
                    poItem.receivedQuantity = (poItem.receivedQuantity ?: 0) + acceptedQty
                    poItem.pendingQuantity = poItem.orderedQuantity - poItem.receivedQuantity
                    poItem.save(failOnError: true)
                }
            }
        }

        // Update PO status
        if (inward.purchaseOrder) {
            updatePOStatus(inward.purchaseOrder)
        }

        toMap(inward)
    }

    private void updateStock(InventoryItem item, BigDecimal qty, BigDecimal unitPrice,
                             String refNumber, String updatedBy) {
        StockEntry stock = StockEntry.findByInventoryItem(item)
        if (!stock) {
            stock = new StockEntry(
                inventoryItem   : item,
                currentQuantity : 0,
                reservedQuantity: 0,
                availableQuantity: 0
            )
        }
        BigDecimal prevQty = stock.currentQuantity
        stock.currentQuantity += qty
        stock.availableQuantity = stock.currentQuantity - stock.reservedQuantity
        stock.updatedBy = updatedBy
        stock.save(failOnError: true)

        new StockTransaction(
            inventoryItem   : item,
            transactionType : 'INWARD',
            quantity        : qty,
            previousQuantity: prevQty,
            newQuantity     : stock.currentQuantity,
            unitPrice       : unitPrice,
            totalValue      : qty * (unitPrice ?: 0),
            referenceType   : 'MATERIAL_INWARD',
            referenceNumber : refNumber,
            transactionDate : new Date(),
            createdBy       : updatedBy
        ).save(failOnError: true)
    }

    private void updatePOStatus(PurchaseOrder po) {
        List<PurchaseOrderItem> items = PurchaseOrderItem.findAllByPurchaseOrder(po)
        boolean allReceived = items.every { (it.pendingQuantity ?: 0) <= 0 }
        boolean anyReceived = items.any { (it.receivedQuantity ?: 0) > 0 }

        if (allReceived) po.status = 'RECEIVED'
        else if (anyReceived) po.status = 'PARTIAL'
        po.save(failOnError: true)
    }

    void delete(Long id) {
        MaterialInward inward = MaterialInward.get(id)
        if (!inward || inward.deleted) throw new RuntimeException('Material inward not found')
        if (inward.status == 'ACCEPTED') throw new RuntimeException('Accepted inwards cannot be deleted')
        inward.deleted = true
        inward.deletedAt = new Date()
        inward.save(failOnError: true)
    }

    private Date parseDate(String dateStr) {
        if (!dateStr) return null
        try { return new SimpleDateFormat('yyyy-MM-dd').parse(dateStr) } catch (Exception e) { return null }
    }

    private Map toMap(MaterialInward inward) {
        [
            id                : inward.id,
            inwardNumber      : inward.inwardNumber,
            inwardDate        : inward.inwardDate,
            vendorId          : inward.vendor?.id,
            vendorName        : inward.vendor?.name,
            poNumber          : inward.purchaseOrder?.poNumber,
            deliveryNoteNumber: inward.deliveryNoteNumber,
            vehicleNumber     : inward.vehicleNumber,
            receivedBy        : inward.receivedBy,
            status            : inward.status,
            totalValue        : inward.totalValue,
            dateCreated       : inward.dateCreated
        ]
    }

    private Map toDetailMap(MaterialInward inward) {
        List<Map> items = MaterialInwardItem.findAllByMaterialInward(inward).collect { item ->
            [
                id              : item.id,
                itemId          : item.inventoryItem?.id,
                itemCode        : item.inventoryItem?.itemCode,
                itemName        : item.inventoryItem?.name,
                unit            : item.inventoryItem?.unit,
                orderedQuantity : item.orderedQuantity,
                receivedQuantity: item.receivedQuantity,
                acceptedQuantity: item.acceptedQuantity,
                rejectedQuantity: item.rejectedQuantity,
                unitPrice       : item.unitPrice,
                totalPrice      : item.totalPrice,
                batchNumber     : item.batchNumber,
                expiryDate      : item.expiryDate,
                rejectionReason : item.rejectionReason,
                remarks         : item.remarks
            ]
        }
        toMap(inward) + [
            inspectedBy: inward.inspectedBy,
            remarks    : inward.remarks,
            items      : items
        ]
    }
}
