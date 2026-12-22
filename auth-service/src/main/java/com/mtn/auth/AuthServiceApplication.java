package com.mtn.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * ============================================================
 * AUTH SERVICE - Entry Point
 * ============================================================
 * This is the main class that starts the Auth Service.
 * When you run this, Spring Boot will:
 *   1. Connect to the auth_db PostgreSQL database
 *   2. Create the "users" table if it doesn't exist
 *   3. Start listening on port 8081
 *
 * Endpoints available:
 *   POST /auth/register  → create a new user account
 *   POST /auth/login     → login and receive a JWT token
 * ============================================================
 */
@SpringBootApplication
public class AuthServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthServiceApplication.class, args);
        System.out.println("✅ Auth Service is running on http://localhost:8081");
    }
}
