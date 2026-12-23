package com.mtn.auth.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

@Component
public class JwtTokenProvider {

    // These values come from application.properties
    @Value("${app.jwt.secret}")
    private String jwtSecret;

    @Value("${app.jwt.expiration-ms}")
    private long jwtExpirationMs;

    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(jwtSecret.getBytes());
    }

    /**
     * GENERATE a new JWT token for a logged-in user.
     *
     * @param userId
     * @param phoneNumber
     * @param role        the user's role: ADMIN or CUSTOMER
     * @return a JWT string like "eyJhbGci..."
     */
    public String generateToken(Long userId, String phoneNumber, String role) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + jwtExpirationMs); // 24 hours from now

        return Jwts.builder()
                .setSubject(phoneNumber)
                .claim("userId", userId)
                .claim("role", role)
                .setIssuedAt(now)
                .setExpiration(expiry)
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * VALIDATE a JWT token.
     * Returns true if the token is valid, false if it's expired or fake.
     *
     * @param token the JWT string to check
     */
    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token); // throws exception if invalid
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            // Token is expired, malformed, or has wrong signature
            return false;
        }
    }

    public String getPhoneNumberFromToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    public Long getUserIdFromToken(String token) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();

        return claims.get("userId", Long.class);
    }

    public String getRoleFromToken(String token) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();

        return claims.get("role", String.class);
    }
}
