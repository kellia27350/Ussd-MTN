package com.mtn.ussd.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * ============================================================
 * SECURITY CONFIG — USSD SERVICE
 * ============================================================
 * This service does NOT manage users itself — that is auth-service's job.
 * We only validate JWT tokens that were issued by auth-service.
 *
 * Access rules:
 *   PUBLIC (no token needed):
 *     - POST /ussd          ← telecom gateway calls this
 *     - GET  /categories/** ← anyone can read categories
 *     - GET  /products/**   ← anyone can read products
 *
 *   ADMIN token required:
 *     - POST/PUT/DELETE /categories
 *     - POST/PUT/DELETE /products
 * ============================================================
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final String jwtSecret;

    public SecurityConfig(@Value("${app.jwt.secret}") String jwtSecret) {
        this.jwtSecret = jwtSecret;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Disable CSRF — not needed for stateless REST APIs
            .csrf(csrf -> csrf.disable())

            // Disable the default browser login popup
            .httpBasic(basic -> basic.disable())

            // Disable form-based login page
            .formLogin(form -> form.disable())

            // No server-side sessions — we rely entirely on JWT tokens
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            // ---- Define who can access what ----
            .authorizeHttpRequests(auth -> auth

                // USSD menu endpoint — open to the telecom gateway (no token)
                .requestMatchers("/ussd/**").permitAll()

                // Health check — open to everyone
                .requestMatchers("/health").permitAll()
                .requestMatchers("/ussd/health").permitAll()

                // READ categories and products — open to everyone
                .requestMatchers(HttpMethod.GET, "/categories").permitAll()
                .requestMatchers(HttpMethod.GET, "/categories/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/products").permitAll()
                .requestMatchers(HttpMethod.GET, "/products/**").permitAll()

                // WRITE categories — ADMIN only (must have valid JWT with role ADMIN)
                .requestMatchers(HttpMethod.POST,   "/categories/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT,    "/categories/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/categories/**").hasRole("ADMIN")

                // WRITE products — ADMIN only
                .requestMatchers(HttpMethod.POST,   "/products/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT,    "/products/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/products/**").hasRole("ADMIN")

                // Everything else requires authentication
                .anyRequest().authenticated()
            )

            // Run our JWT filter before Spring's default authentication filter
            .addFilterBefore(new JwtAuthFilter(jwtSecret), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * We must provide a UserDetailsService bean to prevent Spring Boot
     * from auto-generating a random password and blocking all requests.
     *
     * This service does NOT use username/password login — authentication
     * is handled entirely by JwtAuthFilter reading the Bearer token.
     * This bean is just a placeholder to satisfy Spring Security's requirements.
     */
    @Bean
    public UserDetailsService userDetailsService() {
        // Empty in-memory store — no actual users are managed here.
        // Real user management lives in auth-service.
        return new InMemoryUserDetailsManager();
    }
}
