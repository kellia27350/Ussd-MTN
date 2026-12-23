package com.mtn.ussd.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.security.Key;
import java.util.List;


public class JwtAuthFilter extends OncePerRequestFilter {

    private final String jwtSecret;

    public JwtAuthFilter(String jwtSecret) {
        this.jwtSecret = jwtSecret;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest  request,
            HttpServletResponse response,
            FilterChain         filterChain
    ) throws ServletException, IOException {

        // Step 1: Get the Authorization header
        String authHeader = request.getHeader("Authorization");

        // Step 2: Check if the header exists and starts with "Bearer "
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            // No token — pass the request along, it will fail at the endpoint if protected
            filterChain.doFilter(request, response);
            return;
        }

        // Step 3: Extract the token (remove "Bearer " prefix)
        String token = authHeader.substring(7);

        try {
            // Step 4: Validate and parse the token
            Key signingKey = Keys.hmacShaKeyFor(jwtSecret.getBytes());
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(signingKey)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            // Step 5: Extract user info from the token payload
            String phoneNumber = claims.getSubject();
            String role        = claims.get("role", String.class);  // "ADMIN" or "CUSTOMER"

            // Step 6: Tell Spring Security this user is authenticated
            // Spring uses this to allow or deny access to protected endpoints
            var authentication = new UsernamePasswordAuthenticationToken(
                    phoneNumber,
                    null,
                    List.of(new SimpleGrantedAuthority("ROLE_" + role))
                    // Spring Security expects roles prefixed with "ROLE_"
                    // So "ADMIN" becomes "ROLE_ADMIN"
            );
            SecurityContextHolder.getContext().setAuthentication(authentication);

        } catch (JwtException e) {
            
            System.out.println("⚠️ Invalid JWT token: " + e.getMessage());
        }

        // Pass the request to the next filter or the actual endpoint
        filterChain.doFilter(request, response);
    }
}
