package inventory.service.backend

/**
 * MaterialMaintenance domain - maintenance records for assets/equipment
 */
class MaterialMaintenance {

    String maintenanceNumber
    Date maintenanceDate
    Date nextMaintenanceDate
    InventoryItem inventoryItem
    String maintenanceType    // PREVENTIVE, CORRECTIVE, BREAKDOWN, SCHEDULED
    String status = 'SCHEDULED'  // SCHEDULED, IN_PROGRESS, COMPLETED, CANCELLED
    String performedBy
    String vendorName         // renamed from 'vendor' to avoid conflict with Vendor domain
    BigDecimal maintenanceCost = 0
    String description
    String workDone
    String partsReplaced
    String remarks

    // Audit
    Date dateCreated
    Date lastUpdated
    String createdBy
    String updatedBy
    boolean deleted = false
    Date deletedAt

    static constraints = {
        maintenanceNumber   blank: false, unique: true, maxSize: 50
        inventoryItem       nullable: false
        nextMaintenanceDate nullable: true
        maintenanceType     nullable: true, maxSize: 50
        performedBy         nullable: true, maxSize: 150
        vendorName          nullable: true, maxSize: 200
        maintenanceCost     min: 0.0
        description         nullable: true, maxSize: 1000
        workDone            nullable: true, maxSize: 1000
        partsReplaced       nullable: true, maxSize: 500
        remarks             nullable: true, maxSize: 1000
        createdBy           nullable: true, maxSize: 100
        updatedBy           nullable: true, maxSize: 100
        deletedAt           nullable: true
    }

    static mapping = {
        table 'material_maintenance'
        description type: 'text'
        workDone    type: 'text'
        inventoryItem column: 'inventory_item_id'
    }

    @Override
    String toString() { maintenanceNumber }
}
