package inventory.service.backend

import grails.gorm.transactions.Transactional
import inventory.service.backend.util.JwtUtil
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder

/**
 * AuthService - handles login, token refresh, and password management.
 * BCryptPasswordEncoder is Spring-injected via resources.groovy (not new'd).
 */
@Transactional
class AuthService {

    JwtUtil jwtUtil

    // Spring-injected — declared in resources.groovy
    BCryptPasswordEncoder passwordEncoder

    Map login(String username, String password) {
        User user = User.findByUsernameAndDeletedAndEnabled(username, false, true)
        if (!user) {
            user = User.findByEmailAndDeletedAndEnabled(username, false, true)
        }
        if (!user) {
            throw new RuntimeException('Invalid credentials')
        }
        if (user.accountLocked) {
            throw new RuntimeException('Account is locked. Please contact administrator.')
        }
        if (!passwordEncoder.matches(password, user.password)) {
            throw new RuntimeException('Invalid credentials')
        }

        List<String> roles = user.getAuthorities()*.name
        String token        = jwtUtil.generateToken(user.username, roles)
        String refreshToken = jwtUtil.generateRefreshToken(user.username)

        return [
            token       : token,
            refreshToken: refreshToken,
            user        : userToMap(user),
            roles       : roles,
            expiresIn   : 86400
        ]
    }

    Map refreshToken(String refreshToken) {
        String username = jwtUtil.extractUsername(refreshToken)
        if (!username) throw new RuntimeException('Invalid refresh token')

        User user = User.findByUsernameAndDeletedAndEnabled(username, false, true)
        if (!user) throw new RuntimeException('User not found')

        List<String> roles = user.getAuthorities()*.name
        String newToken    = jwtUtil.generateToken(username, roles)
        return [token: newToken, expiresIn: 86400]
    }

    Map getCurrentUser(String username) {
        User user = User.findByUsername(username)
        if (!user) throw new RuntimeException('User not found')
        return userToMap(user)
    }

    Map changePassword(String username, String currentPassword, String newPassword) {
        User user = User.findByUsername(username)
        if (!user) throw new RuntimeException('User not found')
        if (!passwordEncoder.matches(currentPassword, user.password)) {
            throw new RuntimeException('Current password is incorrect')
        }
        if (!newPassword || newPassword.length() < 8) {
            throw new RuntimeException('New password must be at least 8 characters')
        }
        user.password = passwordEncoder.encode(newPassword)
        user.save(failOnError: true)
        return [message: 'Password changed successfully']
    }

    private Map userToMap(User user) {
        [
            id        : user.id,
            username  : user.username,
            email     : user.email,
            fullName  : user.fullName,
            phone     : user.phone,
            department: user.department,
            roles     : user.getAuthorities()*.name
        ]
    }
}
