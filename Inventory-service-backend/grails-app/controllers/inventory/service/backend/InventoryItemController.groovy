package inventory.service.backend

import inventory.service.backend.controller.BaseApiController

/**
 * InventoryItemController - inventory master item management
 *
 * GET    /api/inventory/items
 * POST   /api/inventory/items
 * GET    /api/inventory/items/{id}
 * PUT    /api/inventory/items/{id}
 * DELETE /api/inventory/items/{id}
 * GET    /api/inventory/items/{id}/stock
 * GET    /api/inventory/items/low-stock
 */
class InventoryItemController extends BaseApiController {

    InventoryItemService inventoryItemService

    static allowedMethods = [
        index   : 'GET',
        show    : 'GET',
        save    : 'POST',
        update  : 'PUT',
        delete  : 'DELETE',
        stock   : 'GET',
        lowStock: 'GET'
    ]

    def index() {
        try {
            Map result = inventoryItemService.list(params)
            renderPaginated(result.data as List, result.total as long, result.page as int, result.pageSize as int)
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def show(Long id) {
        try {
            renderOk(inventoryItemService.get(id))
        } catch (Exception e) {
            renderNotFound(e.message)
        }
    }

    def save() {
        try {
            Map body = getRequestBody()
            body.createdBy = getCurrentUsername()
            renderCreated(inventoryItemService.create(body))
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def update(Long id) {
        try {
            Map body = getRequestBody()
            body.updatedBy = getCurrentUsername()
            renderOk(inventoryItemService.update(id, body))
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def delete(Long id) {
        try {
            inventoryItemService.delete(id)
            renderNoContent('Item deleted successfully')
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def stock(Long id) {
        try {
            renderOk(inventoryItemService.getStockSummary(id))
        } catch (Exception e) {
            renderNotFound(e.message)
        }
    }

    def lowStock() {
        try {
            renderOk(inventoryItemService.getLowStockItems())
        } catch (Exception e) {
            renderError(e.message)
        }
    }
}
