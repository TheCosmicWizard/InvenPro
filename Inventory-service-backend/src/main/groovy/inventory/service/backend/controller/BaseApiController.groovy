package inventory.service.backend.controller

import grails.converters.JSON

/**
 * Base controller — standardised JSON response helpers.
 * Uses grails.converters.JSON for safe serialisation.
 */
class BaseApiController {

    protected void renderOk(Object data, String message = 'Success') {
        def resp = [success: true, message: message, data: data,
                    statusCode: 200, timestamp: System.currentTimeMillis()]
        render(status: 200, contentType: 'application/json', text: (resp as JSON).toString())
    }

    protected void renderCreated(Object data, String message = 'Created successfully') {
        def resp = [success: true, message: message, data: data,
                    statusCode: 201, timestamp: System.currentTimeMillis()]
        render(status: 201, contentType: 'application/json', text: (resp as JSON).toString())
    }

    protected void renderNoContent(String message = 'Deleted successfully') {
        def resp = [success: true, message: message,
                    statusCode: 200, timestamp: System.currentTimeMillis()]
        render(status: 200, contentType: 'application/json', text: (resp as JSON).toString())
    }

    protected void renderPaginated(List data, long total, int page, int pageSize,
                                   String message = 'Success') {
        long totalPages = pageSize > 0 ? (long) Math.ceil((double) total / pageSize) : 0
        def resp = [
            success  : true,
            message  : message,
            data     : data,
            meta     : [
                total     : total,
                page      : page,
                pageSize  : pageSize,
                totalPages: totalPages,
                hasNext   : (long) page * pageSize < total,
                hasPrev   : page > 1
            ],
            statusCode: 200,
            timestamp : System.currentTimeMillis()
        ]
        render(status: 200, contentType: 'application/json', text: (resp as JSON).toString())
    }

    protected void renderError(String message, int statusCode = 400, List errors = []) {
        def resp = [success: false, message: message, errors: errors,
                    statusCode: statusCode, timestamp: System.currentTimeMillis()]
        render(status: statusCode, contentType: 'application/json', text: (resp as JSON).toString())
    }

    protected void renderNotFound(String message = 'Resource not found') {
        renderError(message, 404)
    }

    protected void renderUnauthorized(String message = 'Unauthorized') {
        renderError(message, 401)
    }

    protected void renderForbidden(String message = 'Access denied') {
        renderError(message, 403)
    }

    protected Map getRequestBody() {
        try {
            request.JSON as Map ?: [:]
        } catch (Exception e) {
            [:]
        }
    }

    protected String getCurrentUsername() {
        request.getAttribute('currentUser') as String ?: ''
    }

    protected Long getCurrentUserId() {
        request.getAttribute('currentUserId') as Long
    }
}
