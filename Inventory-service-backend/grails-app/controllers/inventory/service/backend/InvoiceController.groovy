package inventory.service.backend

import inventory.service.backend.controller.BaseApiController

/**
 * InvoiceController - vendor invoice management
 *
 * GET    /api/invoices
 * POST   /api/invoices
 * GET    /api/invoices/{id}
 * DELETE /api/invoices/{id}
 * POST   /api/invoices/{id}/approve
 * POST   /api/invoices/{id}/payment
 */
class InvoiceController extends BaseApiController {

    InvoiceService invoiceService

    static allowedMethods = [
        index  : 'GET',
        show   : 'GET',
        save   : 'POST',
        delete : 'DELETE',
        approve: 'POST',
        payment: 'POST'
    ]

    def index() {
        try {
            Map result = invoiceService.list(params)
            renderPaginated(result.data as List, result.total as long, result.page as int, result.pageSize as int)
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def show(Long id) {
        try {
            renderOk(invoiceService.get(id))
        } catch (Exception e) {
            renderNotFound(e.message)
        }
    }

    def save() {
        try {
            Map body = getRequestBody()
            body.createdBy = getCurrentUsername()
            renderCreated(invoiceService.create(body))
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def delete(Long id) {
        try {
            invoiceService.delete(id)
            renderNoContent('Invoice deleted successfully')
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def approve(Long id) {
        try {
            Map body = getRequestBody()
            body.approvedBy = getCurrentUsername()
            body.updatedBy = getCurrentUsername()
            renderOk(invoiceService.approve(id, body), 'Invoice approved')
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def payment(Long id) {
        try {
            Map body = getRequestBody()
            body.updatedBy = getCurrentUsername()
            renderOk(invoiceService.recordPayment(id, body), 'Payment recorded successfully')
        } catch (Exception e) {
            renderError(e.message)
        }
    }
}
