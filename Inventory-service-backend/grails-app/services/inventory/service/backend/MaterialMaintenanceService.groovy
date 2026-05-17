package inventory.service.backend

import grails.gorm.transactions.Transactional
import inventory.service.backend.util.NumberGenerator

import java.text.SimpleDateFormat

/**
 * MaterialMaintenanceService - asset/equipment maintenance tracking
 */
@Transactional
class MaterialMaintenanceService {

    NumberGenerator numberGenerator

    Map list(Map params) {
        int page = (params.page ?: 1) as int
        int pageSize = (params.pageSize ?: 10) as int
        String search = params.search ?: ''
        String status = params.status ?: ''
        Long itemId = params.itemId ? params.itemId as Long : null

        def criteria = MaterialMaintenance.createCriteria()
        def results = criteria.list(max: pageSize, offset: (page - 1) * pageSize) {
            eq('deleted', false)
            if (search) {
                or {
                    ilike('maintenanceNumber', "%${search}%")
                    ilike('performedBy', "%${search}%")
                    inventoryItem { ilike('name', "%${search}%") }
                }
            }
            if (status) eq('status', status.toUpperCase())
            if (itemId) inventoryItem { eq('id', itemId) }
            order('maintenanceDate', 'desc')
        }

        long total = MaterialMaintenance.countByDeleted(false)
        [data: results.collect { toMap(it) }, total: total, page: page, pageSize: pageSize]
    }

    Map get(Long id) {
        MaterialMaintenance mm = MaterialMaintenance.get(id)
        if (!mm || mm.deleted) throw new RuntimeException('Maintenance record not found')
        toMap(mm)
    }

    Map create(Map data) {
        InventoryItem item = InventoryItem.get(data.itemId as Long)
        if (!item) throw new RuntimeException('Inventory item not found')

        MaterialMaintenance mm = new MaterialMaintenance(
            maintenanceNumber  : numberGenerator.generateMaintenanceNumber(),
            maintenanceDate    : parseDate(data.maintenanceDate as String) ?: new Date(),
            nextMaintenanceDate: parseDate(data.nextMaintenanceDate as String),
            inventoryItem      : item,
            maintenanceType    : data.maintenanceType ?: 'PREVENTIVE',
            status             : data.status ?: 'SCHEDULED',
            performedBy        : data.performedBy,
            vendorName         : data.vendorName ?: data.vendor,
            maintenanceCost    : data.maintenanceCost ? data.maintenanceCost as BigDecimal : 0,
            description        : data.description,
            workDone           : data.workDone,
            partsReplaced      : data.partsReplaced,
            remarks            : data.remarks,
            createdBy          : data.createdBy
        )
        mm.save(failOnError: true)
        toMap(mm)
    }

    Map update(Long id, Map data) {
        MaterialMaintenance mm = MaterialMaintenance.get(id)
        if (!mm || mm.deleted) throw new RuntimeException('Maintenance record not found')

        mm.status               = data.status ?: mm.status
        mm.performedBy          = data.performedBy ?: mm.performedBy
        mm.vendorName           = data.vendorName ?: data.vendor ?: mm.vendorName
        mm.maintenanceCost      = data.maintenanceCost != null ? data.maintenanceCost as BigDecimal : mm.maintenanceCost
        mm.workDone             = data.workDone ?: mm.workDone
        mm.partsReplaced        = data.partsReplaced ?: mm.partsReplaced
        mm.nextMaintenanceDate  = parseDate(data.nextMaintenanceDate as String) ?: mm.nextMaintenanceDate
        mm.remarks              = data.remarks ?: mm.remarks
        mm.updatedBy            = data.updatedBy

        mm.save(failOnError: true)
        toMap(mm)
    }

    void delete(Long id) {
        MaterialMaintenance mm = MaterialMaintenance.get(id)
        if (!mm || mm.deleted) throw new RuntimeException('Maintenance record not found')
        mm.deleted = true
        mm.deletedAt = new Date()
        mm.save(failOnError: true)
    }

    List<Map> getUpcomingMaintenance(int days = 7) {
        Calendar cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_MONTH, days)
        Date cutoff = cal.getTime()
        MaterialMaintenance.createCriteria().list {
            eq('deleted', false)
            isNotNull('nextMaintenanceDate')
            le('nextMaintenanceDate', cutoff)
            order('nextMaintenanceDate', 'asc')
        }.collect { toMap(it) }
    }

    private Date parseDate(String dateStr) {
        if (!dateStr) return null
        try { return new SimpleDateFormat('yyyy-MM-dd').parse(dateStr) } catch (Exception e) { return null }
    }

    private Map toMap(MaterialMaintenance mm) {
        [
            id                 : mm.id,
            maintenanceNumber  : mm.maintenanceNumber,
            maintenanceDate    : mm.maintenanceDate,
            nextMaintenanceDate: mm.nextMaintenanceDate,
            itemId             : mm.inventoryItem?.id,
            itemCode           : mm.inventoryItem?.itemCode,
            itemName           : mm.inventoryItem?.name,
            maintenanceType    : mm.maintenanceType,
            status             : mm.status,
            performedBy        : mm.performedBy,
            vendor             : mm.vendorName,
            maintenanceCost    : mm.maintenanceCost,
            description        : mm.description,
            workDone           : mm.workDone,
            partsReplaced      : mm.partsReplaced,
            remarks            : mm.remarks,
            dateCreated        : mm.dateCreated,
            lastUpdated        : mm.lastUpdated
        ]
    }
}
