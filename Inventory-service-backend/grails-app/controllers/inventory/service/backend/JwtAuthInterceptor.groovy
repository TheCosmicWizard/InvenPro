package inventory.service.backend

import inventory.service.backend.util.JwtUtil

/**
 * JwtAuthInterceptor - validates JWT tokens on all requests except public endpoints.
 * Uses Grails-style bean injection (no @Autowired).
 */
class JwtAuthInterceptor {

    // Grails auto-injects beans by name — no @Autowired needed
    JwtUtil jwtUtil

    int order = HIGHEST_PRECEDENCE

    JwtAuthInterceptor() {
        matchAll()
    }

    boolean before() {
        // Allow CORS preflight through without auth
        if (request.method == 'OPTIONS') return true

        String ctrlName   = controllerName ?: ''
        String actionName = actionName     ?: ''

        // Public endpoints — no token required
        if (ctrlName == 'auth' && actionName in ['login', 'logout', 'refresh']) return true
        if (ctrlName == 'application') return true

        // Static / view / actuator / swagger paths
        String uri = request.requestURI ?: ''
        if (uri == '/' || uri.endsWith('.gsp') || uri.endsWith('.css') ||
            uri.endsWith('.js')  || uri.endsWith('.ico') ||
            uri.startsWith('/actuator') || uri.startsWith('/swagger') ||
            uri.startsWith('/v3/api-docs') || uri.startsWith('/webjars')) {
            return true
        }

        // Require Bearer token for all /api/** routes
        String authHeader = request.getHeader('Authorization')
        if (!authHeader?.startsWith('Bearer ')) {
            sendUnauthorized('Authorization token required')
            return false
        }

        String token = authHeader.substring(7).trim()
        try {
            if (jwtUtil.isTokenExpired(token)) {
                sendUnauthorized('Token has expired')
                return false
            }

            String username = jwtUtil.extractUsername(token)
            if (!username) {
                sendUnauthorized('Invalid token')
                return false
            }

            User user = User.findByUsernameAndDeletedAndEnabled(username, false, true)
            if (!user) {
                sendUnauthorized('User account is inactive or not found')
                return false
            }

            if (user.accountLocked) {
                sendUnauthorized('Account is locked')
                return false
            }

            // Expose current user to controllers
            request.setAttribute('currentUser', username)
            request.setAttribute('currentUserId', user.id)
            return true

        } catch (io.jsonwebtoken.ExpiredJwtException e) {
            sendUnauthorized('Token has expired')
            return false
        } catch (Exception e) {
            sendUnauthorized('Invalid or malformed token')
            return false
        }
    }

    boolean after() { true }

    void afterView() {}

    private void sendUnauthorized(String message) {
        response.status = 401
        response.contentType = 'application/json;charset=UTF-8'
        response.writer.write(
            """{"success":false,"message":"${message}","statusCode":401,"timestamp":${System.currentTimeMillis()}}"""
        )
        response.writer.flush()
    }
}
