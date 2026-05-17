package inventory.service.backend.util

import io.jsonwebtoken.Claims
import io.jsonwebtoken.ExpiredJwtException
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.SignatureAlgorithm
import io.jsonwebtoken.security.Keys
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component

import javax.crypto.SecretKey
import java.nio.charset.StandardCharsets

/**
 * JWT utility — token generation and validation.
 * Registered as a Spring bean via resources.groovy.
 */
@Component
class JwtUtil {

    @Value('${jwt.secret}')
    String secret

    @Value('${jwt.expiration}')
    long expiration

    @Value('${jwt.refresh-expiration}')
    long refreshExpiration

    private SecretKey getSigningKey() {
        // Pad/truncate to exactly 32 bytes (256-bit) for HS256
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8)
        if (keyBytes.length < 32) {
            keyBytes = Arrays.copyOf(keyBytes, 32)
        } else if (keyBytes.length > 32) {
            keyBytes = Arrays.copyOf(keyBytes, 32)
        }
        return Keys.hmacShaKeyFor(keyBytes)
    }

    String generateToken(String username, List<String> roles) {
        Map<String, Object> claims = ['roles': roles]
        return buildToken(claims, username, expiration)
    }

    String generateRefreshToken(String username) {
        return buildToken([:], username, refreshExpiration)
    }

    private String buildToken(Map<String, Object> claims, String subject, long expirationMs) {
        Date now = new Date()
        Date expiry = new Date(now.time + expirationMs)
        return Jwts.builder()
            .setClaims(claims)
            .setSubject(subject)
            .setIssuedAt(now)
            .setExpiration(expiry)
            .signWith(getSigningKey(), SignatureAlgorithm.HS256)
            .compact()
    }

    String extractUsername(String token) {
        return extractAllClaims(token).getSubject()
    }

    Date extractExpiration(String token) {
        return extractAllClaims(token).getExpiration()
    }

    List<String> extractRoles(String token) {
        Claims claims = extractAllClaims(token)
        return (claims.get('roles', List.class) ?: []) as List<String>
    }

    boolean isTokenExpired(String token) {
        try {
            return extractExpiration(token).before(new Date())
        } catch (ExpiredJwtException e) {
            return true
        }
    }

    boolean validateToken(String token, String username) {
        try {
            String tokenUsername = extractUsername(token)
            return tokenUsername == username && !isTokenExpired(token)
        } catch (Exception e) {
            return false
        }
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
            .setSigningKey(getSigningKey())
            .build()
            .parseClaimsJws(token)
            .getBody()
    }
}
