package inventory.service.backend

/**
 * Notification domain - system notifications and alerts
 */
class Notification {

    User user
    String title
    String message
    String type        // INFO, WARNING, ALERT, SUCCESS, ERROR
    String module      // INVENTORY, PURCHASE, STOCK, VENDOR, BUDGET, etc.
    String referenceType
    Long referenceId
    boolean isRead = false
    Date readAt
    String priority = 'NORMAL'  // LOW, NORMAL, HIGH, URGENT

    // Audit
    Date dateCreated
    Date lastUpdated

    static constraints = {
        user          nullable: false
        title         blank: false, maxSize: 200
        message       blank: false, maxSize: 1000
        type          blank: false, maxSize: 20
        module        nullable: true, maxSize: 50
        referenceType nullable: true, maxSize: 50
        referenceId   nullable: true
        readAt        nullable: true
        priority      nullable: true, maxSize: 20
    }

    static mapping = {
        table 'notifications'
        message type: 'text'
        user    column: 'user_id'
    }
}
