package inventory.service.backend

import inventory.service.backend.controller.BaseApiController

/**
 * MaterialInwardController - goods receipt management
 *
 * GET    /api/material/inwards
 * POST   /api/material/inwards
 * GET    /api/material/inwards/{id}
 * DELETE /api/material/inwards/{id}
 * POST   /api/material/inwards/{id}/accept
 */
class MaterialInwardController extends BaseApiController {

    MaterialInwardService materialInwardService

    static allowedMethods = [
        index : 'GET',
        show  : 'GET',
        save  : 'POST',
        delete: 'DELETE',
        accept: 'POST'
    ]

    def index() {
        try {
            Map result = materialInwardService.list(params)
            renderPaginated(result.data as List, result.total as long, result.page as int, result.pageSize as int)
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def show(Long id) {
        try {
            renderOk(materialInwardService.get(id))
        } catch (Exception e) {
            renderNotFound(e.message)
        }
    }

    def save() {
        try {
            Map body = getRequestBody()
            body.createdBy = getCurrentUsername()
            renderCreated(materialInwardService.create(body))
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def delete(Long id) {
        try {
            materialInwardService.delete(id)
            renderNoContent('Material inward deleted successfully')
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def accept(Long id) {
        try {
            Map body = getRequestBody()
            body.updatedBy = getCurrentUsername()
            renderOk(materialInwardService.accept(id, body), 'Material inward accepted and stock updated')
        } catch (Exception e) {
            renderError(e.message)
        }
    }
}
