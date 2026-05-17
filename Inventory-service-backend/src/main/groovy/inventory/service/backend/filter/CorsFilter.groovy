package inventory.service.backend.filter

import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.beans.factory.annotation.Value
import org.springframework.core.Ordered
import org.springframework.core.annotation.Order
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

/**
 * CorsFilter — adds CORS headers to every response.
 * Runs at highest precedence so it fires before Spring Security.
 * Allowed origins are configured via application.yml (cors.allowed-origins).
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
class CorsFilter extends OncePerRequestFilter {

    @Value('${cors.allowed-origins:http://localhost:5173}')
    String allowedOrigins

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws IOException {

        String origin = request.getHeader('Origin')

        // Only set the header if the request origin is in the allowed list
        if (origin && isAllowedOrigin(origin)) {
            response.setHeader('Access-Control-Allow-Origin', origin)
        } else if (!origin) {
            // Non-browser requests (e.g. curl, Postman) — allow through
            response.setHeader('Access-Control-Allow-Origin', allowedOrigins.split(',')[0].trim())
        }

        response.setHeader('Access-Control-Allow-Methods', 'GET, POST, PUT, DELETE, PATCH, OPTIONS')
        response.setHeader('Access-Control-Allow-Headers',
            'Authorization, Content-Type, Accept, X-Requested-With, Origin')
        response.setHeader('Access-Control-Max-Age', '3600')
        response.setHeader('Access-Control-Expose-Headers', 'Authorization')
        response.setHeader('Vary', 'Origin')

        // Short-circuit preflight requests
        if ('OPTIONS'.equalsIgnoreCase(request.getMethod())) {
            response.setStatus(HttpServletResponse.SC_OK)
            return
        }

        chain.doFilter(request, response)
    }

    private boolean isAllowedOrigin(String origin) {
        allowedOrigins.split(',').any { it.trim() == origin || it.trim() == '*' }
    }
}
