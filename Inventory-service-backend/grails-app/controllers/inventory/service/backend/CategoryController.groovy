package inventory.service.backend

import inventory.service.backend.controller.BaseApiController

/**
 * CategoryController - inventory category management
 *
 * GET    /api/categories
 * GET    /api/categories/tree
 * POST   /api/categories
 * GET    /api/categories/{id}
 * PUT    /api/categories/{id}
 * DELETE /api/categories/{id}
 */
class CategoryController extends BaseApiController {

    CategoryService categoryService

    static allowedMethods = [
        index : 'GET',
        tree  : 'GET',
        show  : 'GET',
        save  : 'POST',
        update: 'PUT',
        delete: 'DELETE'
    ]

    def index() {
        try {
            Map result = categoryService.list(params)
            renderPaginated(result.data as List, result.total as long, result.page as int, result.pageSize as int)
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def tree() {
        try {
            renderOk(categoryService.getTree())
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def show(Long id) {
        try {
            renderOk(categoryService.get(id))
        } catch (Exception e) {
            renderNotFound(e.message)
        }
    }

    def save() {
        try {
            Map body = getRequestBody()
            body.createdBy = getCurrentUsername()
            renderCreated(categoryService.create(body))
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def update(Long id) {
        try {
            Map body = getRequestBody()
            body.updatedBy = getCurrentUsername()
            renderOk(categoryService.update(id, body))
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def delete(Long id) {
        try {
            categoryService.delete(id)
            renderNoContent('Category deleted successfully')
        } catch (Exception e) {
            renderError(e.message)
        }
    }
}
