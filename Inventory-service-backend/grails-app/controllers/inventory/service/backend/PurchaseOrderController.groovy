package inventory.service.backend

import inventory.service.backend.controller.BaseApiController

/**
 * PurchaseOrderController - purchase order management
 *
 * GET    /api/purchase/orders
 * POST   /api/purchase/orders
 * GET    /api/purchase/orders/{id}
 * DELETE /api/purchase/orders/{id}
 * POST   /api/purchase/orders/{id}/status
 */
class PurchaseOrderController extends BaseApiController {

    PurchaseOrderService purchaseOrderService

    static allowedMethods = [
        index       : 'GET',
        show        : 'GET',
        save        : 'POST',
        delete      : 'DELETE',
        updateStatus: 'POST'
    ]

    def index() {
        try {
            Map result = purchaseOrderService.list(params)
            renderPaginated(result.data as List, result.total as long, result.page as int, result.pageSize as int)
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def show(Long id) {
        try {
            renderOk(purchaseOrderService.get(id))
        } catch (Exception e) {
            renderNotFound(e.message)
        }
    }

    def save() {
        try {
            Map body = getRequestBody()
            body.createdBy = getCurrentUsername()
            renderCreated(purchaseOrderService.create(body))
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def delete(Long id) {
        try {
            purchaseOrderService.delete(id)
            renderNoContent('Purchase order deleted successfully')
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def updateStatus(Long id) {
        try {
            Map body = getRequestBody()
            String status = body.status ?: params.status
            if (!status) {
                renderError('Status is required', 400)
                return
            }
            body.updatedBy = getCurrentUsername()
            body.approvedBy = getCurrentUsername()
            renderOk(purchaseOrderService.updateStatus(id, status, body), "Status updated to ${status}")
        } catch (Exception e) {
            renderError(e.message)
        }
    }
}
