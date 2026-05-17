package inventory.service.backend

import inventory.service.backend.controller.BaseApiController

/**
 * StockVerificationController - physical stock audit management
 *
 * GET    /api/stock/verifications
 * POST   /api/stock/verifications
 * GET    /api/stock/verifications/{id}
 * DELETE /api/stock/verifications/{id}
 * POST   /api/stock/verifications/{id}/counts
 * POST   /api/stock/verifications/{id}/complete
 * POST   /api/stock/verifications/{id}/approve
 */
class StockVerificationController extends BaseApiController {

    StockVerificationService stockVerificationService

    static allowedMethods = [
        index   : 'GET',
        show    : 'GET',
        save    : 'POST',
        delete  : 'DELETE',
        counts  : 'POST',
        complete: 'POST',
        approve : 'POST'
    ]

    def index() {
        try {
            Map result = stockVerificationService.list(params)
            renderPaginated(result.data as List, result.total as long, result.page as int, result.pageSize as int)
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def show(Long id) {
        try {
            renderOk(stockVerificationService.get(id))
        } catch (Exception e) {
            renderNotFound(e.message)
        }
    }

    def save() {
        try {
            Map body = getRequestBody()
            body.createdBy = getCurrentUsername()
            renderCreated(stockVerificationService.create(body))
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def delete(Long id) {
        try {
            stockVerificationService.delete(id)
            renderNoContent('Stock verification deleted successfully')
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def counts(Long id) {
        try {
            Map body = getRequestBody()
            List<Map> counts = body.counts as List<Map> ?: []
            Map meta = [updatedBy: getCurrentUsername()]
            renderOk(stockVerificationService.recordCounts(id, counts, meta), 'Counts recorded successfully')
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def complete(Long id) {
        try {
            Map body = getRequestBody()
            body.updatedBy = getCurrentUsername()
            renderOk(stockVerificationService.complete(id, body), 'Verification completed')
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def approve(Long id) {
        try {
            Map body = getRequestBody()
            body.approvedBy = getCurrentUsername()
            body.updatedBy = getCurrentUsername()
            renderOk(stockVerificationService.approve(id, body), 'Verification approved and stock adjusted')
        } catch (Exception e) {
            renderError(e.message)
        }
    }
}
