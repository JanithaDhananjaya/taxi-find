package com.uberapp.apigateway.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;

/**
 * Gateway-side JWT utility — validates tokens only, never generates them.
 * Uses the same secret as user-service so tokens can be verified without
 * calling user-service on every request.
 */
@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secretKey;

    /**
     * Validates the token's signature and expiry.
     * Throws JwtException (or its subtypes) if the token is invalid or expired.
     * Callers should treat any exception as "token rejected".
     */
    public void validateToken(String token) {
        // parseClaimsJws throws:
        //   ExpiredJwtException    — token is past its expiration date
        //   SignatureException     — token was tampered with
        //   MalformedJwtException  — token is not a valid JWT
        Jwts.parserBuilder()
                .setSigningKey(getSignInKey())
                .build()
                .parseClaimsJws(token);
    }

    public String extractUsername(String token) {
        return extractAllClaims(token).getSubject();
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSignInKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    private Key getSignInKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
