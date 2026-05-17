package inventory.service.backend

import inventory.service.backend.controller.BaseApiController

/**
 * MaterialMaintenanceController - asset maintenance management
 *
 * GET    /api/material/maintenance
 * POST   /api/material/maintenance
 * GET    /api/material/maintenance/{id}
 * PUT    /api/material/maintenance/{id}
 * DELETE /api/material/maintenance/{id}
 * GET    /api/material/maintenance/upcoming
 */
class MaterialMaintenanceController extends BaseApiController {

    MaterialMaintenanceService materialMaintenanceService

    static allowedMethods = [
        index    : 'GET',
        show     : 'GET',
        save     : 'POST',
        update   : 'PUT',
        delete   : 'DELETE',
        upcoming : 'GET'
    ]

    def index() {
        try {
            Map result = materialMaintenanceService.list(params)
            renderPaginated(result.data as List, result.total as long, result.page as int, result.pageSize as int)
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def show(Long id) {
        try {
            renderOk(materialMaintenanceService.get(id))
        } catch (Exception e) {
            renderNotFound(e.message)
        }
    }

    def save() {
        try {
            Map body = getRequestBody()
            body.createdBy = getCurrentUsername()
            renderCreated(materialMaintenanceService.create(body))
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def update(Long id) {
        try {
            Map body = getRequestBody()
            body.updatedBy = getCurrentUsername()
            renderOk(materialMaintenanceService.update(id, body))
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def delete(Long id) {
        try {
            materialMaintenanceService.delete(id)
            renderNoContent('Maintenance record deleted successfully')
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def upcoming() {
        try {
            int days = (params.days ?: 7) as int
            renderOk(materialMaintenanceService.getUpcomingMaintenance(days))
        } catch (Exception e) {
            renderError(e.message)
        }
    }
}
