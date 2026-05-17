package inventory.service.backend

import inventory.service.backend.controller.BaseApiController

/**
 * AdvanceRequestController - advance payment request management
 *
 * GET    /api/advance-requests
 * POST   /api/advance-requests
 * GET    /api/advance-requests/{id}
 * DELETE /api/advance-requests/{id}
 * POST   /api/advance-requests/{id}/approve
 * POST   /api/advance-requests/{id}/reject
 * POST   /api/advance-requests/{id}/payment
 */
class AdvanceRequestController extends BaseApiController {

    AdvanceRequestService advanceRequestService

    static allowedMethods = [
        index  : 'GET',
        show   : 'GET',
        save   : 'POST',
        delete : 'DELETE',
        approve: 'POST',
        reject : 'POST',
        payment: 'POST'
    ]

    def index() {
        try {
            Map result = advanceRequestService.list(params)
            renderPaginated(result.data as List, result.total as long, result.page as int, result.pageSize as int)
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def show(Long id) {
        try {
            renderOk(advanceRequestService.get(id))
        } catch (Exception e) {
            renderNotFound(e.message)
        }
    }

    def save() {
        try {
            Map body = getRequestBody()
            body.createdBy = getCurrentUsername()
            renderCreated(advanceRequestService.create(body))
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def delete(Long id) {
        try {
            advanceRequestService.delete(id)
            renderNoContent('Advance request deleted successfully')
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def approve(Long id) {
        try {
            Map body = getRequestBody()
            body.approvedBy = getCurrentUsername()
            body.updatedBy = getCurrentUsername()
            renderOk(advanceRequestService.approve(id, body), 'Advance request approved')
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def reject(Long id) {
        try {
            Map body = getRequestBody()
            body.approvedBy = getCurrentUsername()
            body.updatedBy = getCurrentUsername()
            renderOk(advanceRequestService.reject(id, body), 'Advance request rejected')
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def payment(Long id) {
        try {
            Map body = getRequestBody()
            body.updatedBy = getCurrentUsername()
            renderOk(advanceRequestService.recordPayment(id, body), 'Payment recorded successfully')
        } catch (Exception e) {
            renderError(e.message)
        }
    }
}
