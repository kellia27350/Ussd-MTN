package com.mtn.auth.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * ============================================================
 * SECURITY CONFIGURATION
 * ============================================================
 * This class configures Spring Security for our auth service.
 *
 * Key decisions made here:
 * 1. We use STATELESS sessions — no cookies, no server-side sessions.
 *    Every request must carry a JWT token. This is the microservice way.
 *
 * 2. The /auth/register and /auth/login endpoints are PUBLIC —
 *    anyone can call them (they don't need a token yet, they're getting one).
 *
 * 3. All other endpoints require a valid JWT token.
 *
 * 4. Passwords are hashed with BCrypt before storing in the database.
 *    BCrypt adds a random "salt" so even identical passwords look different.
 * ============================================================
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /**
     * Defines which endpoints are open to the public and which require a token.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Disable CSRF — not needed for REST APIs that use tokens (not cookies)
            .csrf(csrf -> csrf.disable())

            // Stateless: don't create server-side sessions (we use JWT tokens instead)
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            // Define which endpoints are public vs protected
            .authorizeHttpRequests(auth -> auth
                // These endpoints are PUBLIC — no token needed
                .requestMatchers("/auth/register", "/auth/login", "/auth/health").permitAll()
                // All other endpoints require authentication
                .anyRequest().authenticated()
            );

        return http.build();
    }

    /**
     * BCrypt password encoder.
     * When a user registers, we hash their password with this.
     * When they log in, we compare the input against the stored hash.
     * We NEVER store or compare plain-text passwords.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * AuthenticationManager — used internally by Spring Security
     * to perform the actual login check (find user, verify password).
     */
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }
}
