package inventory.service.backend

import inventory.service.backend.controller.BaseApiController

/**
 * VendorController - vendor/supplier management
 *
 * GET    /api/vendors
 * POST   /api/vendors
 * GET    /api/vendors/{id}
 * PUT    /api/vendors/{id}
 * DELETE /api/vendors/{id}
 * GET    /api/vendors/{id}/stats
 */
class VendorController extends BaseApiController {

    VendorService vendorService

    static allowedMethods = [
        index : 'GET',
        show  : 'GET',
        save  : 'POST',
        update: 'PUT',
        delete: 'DELETE',
        stats : 'GET'
    ]

    def index() {
        try {
            Map result = vendorService.list(params)
            renderPaginated(result.data as List, result.total as long, result.page as int, result.pageSize as int)
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def show(Long id) {
        try {
            renderOk(vendorService.get(id))
        } catch (Exception e) {
            renderNotFound(e.message)
        }
    }

    def save() {
        try {
            Map body = getRequestBody()
            body.createdBy = getCurrentUsername()
            renderCreated(vendorService.create(body))
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def update(Long id) {
        try {
            Map body = getRequestBody()
            body.updatedBy = getCurrentUsername()
            renderOk(vendorService.update(id, body))
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def delete(Long id) {
        try {
            vendorService.delete(id)
            renderNoContent('Vendor deleted successfully')
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def stats(Long id) {
        try {
            renderOk(vendorService.getVendorStats(id))
        } catch (Exception e) {
            renderNotFound(e.message)
        }
    }
}
