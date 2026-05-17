package inventory.service.backend

import grails.gorm.transactions.Transactional

/**
 * NotificationService - system notification management
 */
@Transactional
class NotificationService {

    Map list(Map params) {
        int page = (params.page ?: 1) as int
        int pageSize = (params.pageSize ?: 20) as int
        Long userId = params.userId as Long
        boolean unreadOnly = params.unreadOnly == 'true'

        User user = User.get(userId)
        if (!user) throw new RuntimeException('User not found')

        def criteria = Notification.createCriteria()
        def results = criteria.list(max: pageSize, offset: (page - 1) * pageSize) {
            eq('user', user)
            if (unreadOnly) eq('isRead', false)
            order('dateCreated', 'desc')
        }

        long total = unreadOnly ?
            Notification.countByUserAndIsRead(user, false) :
            Notification.countByUser(user)

        [data: results.collect { toMap(it) }, total: total, page: page, pageSize: pageSize,
         unreadCount: Notification.countByUserAndIsRead(user, false)]
    }

    Map markAsRead(Long id, Long userId) {
        Notification notification = Notification.get(id)
        if (!notification || notification.user.id != userId) {
            throw new RuntimeException('Notification not found')
        }
        notification.isRead = true
        notification.readAt = new Date()
        notification.save(failOnError: true)
        toMap(notification)
    }

    void markAllAsRead(Long userId) {
        User user = User.get(userId)
        if (!user) throw new RuntimeException('User not found')
        Notification.findAllByUserAndIsRead(user, false).each { n ->
            n.isRead = true
            n.readAt = new Date()
            n.save(failOnError: true)
        }
    }

    void sendNotification(Long userId, String title, String message, String type = 'INFO',
                          String module = null, String refType = null, Long refId = null) {
        User user = User.get(userId)
        if (!user) return

        new Notification(
            user         : user,
            title        : title,
            message      : message,
            type         : type,
            module       : module,
            referenceType: refType,
            referenceId  : refId
        ).save(failOnError: true)
    }

    void broadcastNotification(String title, String message, String type = 'INFO', String module = null) {
        User.findAllByDeletedAndEnabled(false, true).each { user ->
            sendNotification(user.id, title, message, type, module)
        }
    }

    void sendLowStockAlerts() {
        List<InventoryItem> lowStockItems = InventoryItem.findAllByDeletedAndActive(false, true).findAll { item ->
            if (!item.reorderLevel) return false
            StockEntry stock = StockEntry.findByInventoryItem(item)
            stock && stock.currentQuantity <= item.reorderLevel
        }

        if (lowStockItems) {
            // Notify all admins
            List<User> admins = UserRole.findAllByRole(Role.findByName('ROLE_ADMIN'))*.user
            admins.each { admin ->
                lowStockItems.each { item ->
                    StockEntry stock = StockEntry.findByInventoryItem(item)
                    sendNotification(
                        admin.id,
                        "Low Stock Alert: ${item.name}",
                        "Item ${item.itemCode} - ${item.name} has only ${stock?.currentQuantity} ${item.unit} remaining (reorder level: ${item.reorderLevel})",
                        'WARNING',
                        'INVENTORY',
                        'INVENTORY_ITEM',
                        item.id
                    )
                }
            }
        }
    }

    void delete(Long id) {
        Notification notification = Notification.get(id)
        if (notification) notification.delete()
    }

    private Map toMap(Notification n) {
        [
            id           : n.id,
            title        : n.title,
            message      : n.message,
            type         : n.type,
            module       : n.module,
            referenceType: n.referenceType,
            referenceId  : n.referenceId,
            isRead       : n.isRead,
            readAt       : n.readAt,
            priority     : n.priority,
            dateCreated  : n.dateCreated
        ]
    }
}
