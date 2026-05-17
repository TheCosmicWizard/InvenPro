import inventory.service.backend.util.JwtUtil
import inventory.service.backend.util.NumberGenerator
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder

/**
 * Spring bean definitions.
 * All shared utilities and encoders are declared here so Grails DI
 * can inject them into interceptors, services, and controllers.
 */
beans = {
    jwtUtil(JwtUtil)
    numberGenerator(NumberGenerator)
    // Single shared BCryptPasswordEncoder instance (thread-safe, expensive to create)
    passwordEncoder(BCryptPasswordEncoder)
}
