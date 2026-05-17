package inventory.service.backend

import inventory.service.backend.controller.BaseApiController

/**
 * UserController - user management CRUD
 *
 * GET    /api/users
 * POST   /api/users
 * GET    /api/users/{id}
 * PUT    /api/users/{id}
 * DELETE /api/users/{id}
 */
class UserController extends BaseApiController {

    UserService userService

    static allowedMethods = [
        index : 'GET',
        show  : 'GET',
        save  : 'POST',
        update: 'PUT',
        delete: 'DELETE'
    ]

    def index() {
        try {
            Map result = userService.list(params)
            renderPaginated(result.data as List, result.total as long, result.page as int, result.pageSize as int)
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def show(Long id) {
        try {
            renderOk(userService.get(id))
        } catch (Exception e) {
            renderNotFound(e.message)
        }
    }

    def save() {
        try {
            Map body = getRequestBody()
            body.createdBy = getCurrentUsername()
            renderCreated(userService.create(body))
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def update(Long id) {
        try {
            Map body = getRequestBody()
            body.updatedBy = getCurrentUsername()
            renderOk(userService.update(id, body))
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def delete(Long id) {
        try {
            userService.delete(id)
            renderNoContent('User deleted successfully')
        } catch (Exception e) {
            renderError(e.message)
        }
    }
}
