package inventory.service.backend

import inventory.service.backend.controller.BaseApiController

/**
 * BillController - bill/payment management
 *
 * GET    /api/bills
 * POST   /api/bills
 * GET    /api/bills/{id}
 * DELETE /api/bills/{id}
 * POST   /api/bills/{id}/payment
 */
class BillController extends BaseApiController {

    BillService billService

    static allowedMethods = [
        index  : 'GET',
        show   : 'GET',
        save   : 'POST',
        delete : 'DELETE',
        payment: 'POST'
    ]

    def index() {
        try {
            Map result = billService.list(params)
            renderPaginated(result.data as List, result.total as long, result.page as int, result.pageSize as int)
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def show(Long id) {
        try {
            renderOk(billService.get(id))
        } catch (Exception e) {
            renderNotFound(e.message)
        }
    }

    def save() {
        try {
            Map body = getRequestBody()
            body.createdBy = getCurrentUsername()
            renderCreated(billService.create(body))
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def delete(Long id) {
        try {
            billService.delete(id)
            renderNoContent('Bill deleted successfully')
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def payment(Long id) {
        try {
            Map body = getRequestBody()
            body.updatedBy = getCurrentUsername()
            renderOk(billService.recordPayment(id, body), 'Payment recorded successfully')
        } catch (Exception e) {
            renderError(e.message)
        }
    }
}
