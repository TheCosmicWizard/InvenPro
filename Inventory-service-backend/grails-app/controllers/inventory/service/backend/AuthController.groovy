package inventory.service.backend

import grails.rest.RestfulController
import inventory.service.backend.controller.BaseApiController

/**
 * AuthController - handles login, logout, token refresh, and password management
 *
 * POST /api/auth/login
 * POST /api/auth/logout
 * POST /api/auth/refresh
 * GET  /api/auth/me
 * POST /api/auth/change-password
 */
class AuthController extends BaseApiController {

    AuthService authService

    static allowedMethods = [
        login         : 'POST',
        logout        : 'POST',
        refresh       : 'POST',
        me            : 'GET',
        changePassword: 'POST'
    ]

    def login() {
        try {
            Map body = getRequestBody()
            if (!body.username || !body.password) {
                renderError('Username and password are required', 400)
                return
            }
            Map result = authService.login(body.username as String, body.password as String)
            renderOk(result, 'Login successful')
        } catch (Exception e) {
            renderError(e.message, 401)
        }
    }

    def logout() {
        // JWT is stateless; client discards token. Log the event.
        renderOk(null, 'Logged out successfully')
    }

    def refresh() {
        try {
            Map body = getRequestBody()
            if (!body.refreshToken) {
                renderError('Refresh token is required', 400)
                return
            }
            Map result = authService.refreshToken(body.refreshToken as String)
            renderOk(result, 'Token refreshed')
        } catch (Exception e) {
            renderError(e.message, 401)
        }
    }

    def me() {
        try {
            String username = getCurrentUsername()
            if (!username) {
                renderUnauthorized()
                return
            }
            Map user = authService.getCurrentUser(username)
            renderOk(user)
        } catch (Exception e) {
            renderError(e.message, 404)
        }
    }

    def changePassword() {
        try {
            Map body = getRequestBody()
            String username = getCurrentUsername()
            if (!username) {
                renderUnauthorized()
                return
            }
            Map result = authService.changePassword(username, body.currentPassword as String, body.newPassword as String)
            renderOk(result)
        } catch (Exception e) {
            renderError(e.message, 400)
        }
    }
}
