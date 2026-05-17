package inventory.service.backend

import inventory.service.backend.controller.BaseApiController

/**
 * NotificationController - user notification management
 *
 * GET    /api/notifications
 * POST   /api/notifications/{id}/read
 * POST   /api/notifications/read-all
 * DELETE /api/notifications/{id}
 */
class NotificationController extends BaseApiController {

    NotificationService notificationService

    static allowedMethods = [
        index  : 'GET',
        markRead: 'POST',
        readAll: 'POST',
        delete : 'DELETE'
    ]

    def index() {
        try {
            String username = getCurrentUsername()
            User user = User.findByUsername(username)
            if (!user) {
                renderUnauthorized()
                return
            }
            params.userId = user.id
            Map result = notificationService.list(params)
            renderPaginated(result.data as List, result.total as long, result.page as int, result.pageSize as int,
                "Notifications retrieved")
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def markRead(Long id) {
        try {
            String username = getCurrentUsername()
            User user = User.findByUsername(username)
            if (!user) {
                renderUnauthorized()
                return
            }
            renderOk(notificationService.markAsRead(id, user.id), 'Notification marked as read')
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def readAll() {
        try {
            String username = getCurrentUsername()
            User user = User.findByUsername(username)
            if (!user) {
                renderUnauthorized()
                return
            }
            notificationService.markAllAsRead(user.id)
            renderOk(null, 'All notifications marked as read')
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def delete(Long id) {
        try {
            notificationService.delete(id)
            renderNoContent('Notification deleted')
        } catch (Exception e) {
            renderError(e.message)
        }
    }
}
