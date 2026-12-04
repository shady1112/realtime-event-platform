package com.realtime.eventplatform.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Minimal HS256 JWT handling. The subject of the token IS the tenant id —
 * keeping identity and tenancy in one claim is what lets the API layer
 * derive the tenant without trusting client input.
 *
 * <p>For a portfolio project this is enough; in production the secret would
 * come from a vault and tokens would carry expiry/issuer checks.
 */
@Service
public class JwtService {

    private final SecretKey signingKey;
    private final long expirationMs;

    public JwtService(
            @Value("${app.jwt.secret}") String secret, @Value("${app.jwt.expiration-ms}") long expirationMs) {
        this.signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationMs = expirationMs;
    }

    public String generateToken(String tenantId) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .subject(tenantId)
                .issuedAt(new Date(now))
                .expiration(new Date(now + expirationMs))
                .signWith(signingKey)
                .compact();
    }

    public String extractTenantId(String token) {
        return parseClaims(token).getSubject();
    }

    public boolean isValid(String token, String tenantId) {
        Claims claims = parseClaims(token);
        return tenantId.equals(claims.getSubject()) && claims.getExpiration().after(new Date());
    }

    private Claims parseClaims(String token) {
        return Jwts.parser().verifyWith(signingKey).build().parseSignedClaims(token).getPayload();
    }
}
