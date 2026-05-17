package inventory.service.backend

import inventory.service.backend.controller.BaseApiController

/**
 * BudgetController - budget management
 *
 * GET    /api/budgets
 * POST   /api/budgets
 * GET    /api/budgets/{id}
 * PUT    /api/budgets/{id}
 * DELETE /api/budgets/{id}
 */
class BudgetController extends BaseApiController {

    BudgetService budgetService

    static allowedMethods = [
        index : 'GET',
        show  : 'GET',
        save  : 'POST',
        update: 'PUT',
        delete: 'DELETE'
    ]

    def index() {
        try {
            Map result = budgetService.list(params)
            renderPaginated(result.data as List, result.total as long, result.page as int, result.pageSize as int)
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def show(Long id) {
        try {
            renderOk(budgetService.get(id))
        } catch (Exception e) {
            renderNotFound(e.message)
        }
    }

    def save() {
        try {
            Map body = getRequestBody()
            body.createdBy = getCurrentUsername()
            renderCreated(budgetService.create(body))
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def update(Long id) {
        try {
            Map body = getRequestBody()
            body.updatedBy = getCurrentUsername()
            renderOk(budgetService.update(id, body))
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def delete(Long id) {
        try {
            budgetService.delete(id)
            renderNoContent('Budget deleted successfully')
        } catch (Exception e) {
            renderError(e.message)
        }
    }
}
