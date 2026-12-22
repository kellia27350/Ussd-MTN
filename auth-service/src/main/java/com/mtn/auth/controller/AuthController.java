package com.mtn.auth.controller;

import com.mtn.auth.dto.AuthResponse;
import com.mtn.auth.dto.LoginRequest;
import com.mtn.auth.dto.RegisterRequest;
import com.mtn.auth.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * ============================================================
 * AUTH CONTROLLER
 * ============================================================
 * Front door of the Auth Service.
 *
 *   POST /auth/register  → create a new account
 *   POST /auth/login     → login and receive a JWT token
 *   GET  /auth/health    → check if the service is running
 * ============================================================
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    // Constructor injection
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * POST /auth/register
     * Creates a new user. Returns 201 Created with JWT token.
     */
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    /**
     * POST /auth/login
     * Logs in. Returns 200 OK with JWT token.
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    /**
     * GET /auth/health
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "Auth Service is running on port 8081 ✅"));
    }
}
