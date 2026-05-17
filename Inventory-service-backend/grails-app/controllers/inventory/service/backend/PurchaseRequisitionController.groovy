package inventory.service.backend

import inventory.service.backend.controller.BaseApiController

/**
 * PurchaseRequisitionController
 *
 * GET    /api/purchase/requisitions
 * POST   /api/purchase/requisitions
 * GET    /api/purchase/requisitions/{id}
 * PUT    /api/purchase/requisitions/{id}
 * DELETE /api/purchase/requisitions/{id}
 * POST   /api/purchase/requisitions/{id}/submit
 * POST   /api/purchase/requisitions/{id}/approve
 * POST   /api/purchase/requisitions/{id}/reject
 */
class PurchaseRequisitionController extends BaseApiController {

    PurchaseRequisitionService purchaseRequisitionService

    static allowedMethods = [
        index  : 'GET',
        show   : 'GET',
        save   : 'POST',
        delete : 'DELETE',
        submit : 'POST',
        approve: 'POST',
        reject : 'POST'
    ]

    def index() {
        try {
            Map result = purchaseRequisitionService.list(params)
            renderPaginated(result.data as List, result.total as long, result.page as int, result.pageSize as int)
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def show(Long id) {
        try {
            renderOk(purchaseRequisitionService.get(id))
        } catch (Exception e) {
            renderNotFound(e.message)
        }
    }

    def save() {
        try {
            Map body = getRequestBody()
            body.createdBy = getCurrentUsername()
            renderCreated(purchaseRequisitionService.create(body))
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def delete(Long id) {
        try {
            purchaseRequisitionService.delete(id)
            renderNoContent('Requisition deleted successfully')
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def submit(Long id) {
        try {
            Map body = getRequestBody()
            body.updatedBy = getCurrentUsername()
            renderOk(purchaseRequisitionService.submit(id, body), 'Requisition submitted for approval')
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def approve(Long id) {
        try {
            Map body = getRequestBody()
            body.approvedBy = getCurrentUsername()
            body.updatedBy = getCurrentUsername()
            renderOk(purchaseRequisitionService.approve(id, body), 'Requisition approved')
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def reject(Long id) {
        try {
            Map body = getRequestBody()
            body.approvedBy = getCurrentUsername()
            body.updatedBy = getCurrentUsername()
            renderOk(purchaseRequisitionService.reject(id, body), 'Requisition rejected')
        } catch (Exception e) {
            renderError(e.message)
        }
    }
}
