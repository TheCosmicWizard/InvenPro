package inventory.service.backend

import inventory.service.backend.controller.BaseApiController

/**
 * QuotationController - vendor quotation management
 *
 * GET    /api/quotations
 * POST   /api/quotations
 * GET    /api/quotations/{id}
 * DELETE /api/quotations/{id}
 * POST   /api/quotations/{id}/approve
 */
class QuotationController extends BaseApiController {

    QuotationService quotationService

    static allowedMethods = [
        index  : 'GET',
        show   : 'GET',
        save   : 'POST',
        delete : 'DELETE',
        approve: 'POST'
    ]

    def index() {
        try {
            Map result = quotationService.list(params)
            renderPaginated(result.data as List, result.total as long, result.page as int, result.pageSize as int)
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def show(Long id) {
        try {
            renderOk(quotationService.get(id))
        } catch (Exception e) {
            renderNotFound(e.message)
        }
    }

    def save() {
        try {
            Map body = getRequestBody()
            body.createdBy = getCurrentUsername()
            renderCreated(quotationService.create(body))
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def delete(Long id) {
        try {
            quotationService.delete(id)
            renderNoContent('Quotation deleted successfully')
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def approve(Long id) {
        try {
            Map body = getRequestBody()
            body.approvedBy = getCurrentUsername()
            body.updatedBy = getCurrentUsername()
            renderOk(quotationService.approve(id, body), 'Quotation approved')
        } catch (Exception e) {
            renderError(e.message)
        }
    }
}
