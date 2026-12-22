package com.mtn.auth.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

/**
 * ============================================================
 * JWT TOKEN PROVIDER
 * ============================================================
 * This class handles everything related to JWT tokens.
 *
 * What is a JWT?
 *   JWT = JSON Web Token. It's like a digital ID card.
 *   - When you log in, we give you a JWT token.
 *   - Every time you make a request, you show us that token.
 *   - We verify the token to know who you are without hitting the database.
 *
 * A JWT has 3 parts separated by dots:
 *   header.payload.signature
 *   - header:    says what algorithm was used
 *   - payload:   contains your userId, role, expiry time
 *   - signature: proves the token hasn't been tampered with
 * ============================================================
 */
@Component
public class JwtTokenProvider {

    // These values come from application.properties
    @Value("${app.jwt.secret}")
    private String jwtSecret;

    @Value("${app.jwt.expiration-ms}")
    private long jwtExpirationMs;

    /**
     * Creates the signing key from our secret string.
     * This key is used to both SIGN tokens we create and VERIFY tokens we receive.
     */
    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(jwtSecret.getBytes());
    }

    /**
     * GENERATE a new JWT token for a logged-in user.
     *
     * @param userId      the user's database ID (stored inside the token)
     * @param phoneNumber the user's phone number (stored inside the token)
     * @param role        the user's role: ADMIN or CUSTOMER
     * @return a JWT string like "eyJhbGci..."
     */
    public String generateToken(Long userId, String phoneNumber, String role) {
        Date now    = new Date();
        Date expiry = new Date(now.getTime() + jwtExpirationMs);  // 24 hours from now

        return Jwts.builder()
                .setSubject(phoneNumber)             // main identifier stored in the token
                .claim("userId", userId)             // extra data: the user's DB id
                .claim("role", role)                 // extra data: ADMIN or CUSTOMER
                .setIssuedAt(now)                    // when the token was created
                .setExpiration(expiry)               // when the token expires
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)  // sign it!
                .compact();                          // build the final token string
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
                    .parseClaimsJws(token);           // throws exception if invalid
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            // Token is expired, malformed, or has wrong signature
            return false;
        }
    }

    /**
     * Extract the phone number from a valid JWT token.
     * The phone number is stored in the "subject" field of the token.
     */
    public String getPhoneNumberFromToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    /**
     * Extract the user ID from a valid JWT token.
     */
    public Long getUserIdFromToken(String token) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();

        return claims.get("userId", Long.class);
    }

    /**
     * Extract the role (ADMIN/CUSTOMER) from a valid JWT token.
     */
    public String getRoleFromToken(String token) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();

        return claims.get("role", String.class);
    }
}
