package com.mtn.auth.service;

import com.mtn.auth.dto.AuthResponse;
import com.mtn.auth.dto.LoginRequest;
import com.mtn.auth.dto.RegisterRequest;
import com.mtn.auth.model.User;
import com.mtn.auth.repository.UserRepository;
import com.mtn.auth.security.JwtTokenProvider;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * ============================================================
 * AUTH SERVICE (Business Logic)
 * ============================================================
 * Handles:
 *   register() — create a new user account
 *   login()    — verify credentials and return a JWT token
 * ============================================================
 */
@Service
public class AuthService {

    private final UserRepository   userRepository;
    private final PasswordEncoder  passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    // Constructor injection — Spring provides all three beans automatically
    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtTokenProvider jwtTokenProvider) {
        this.userRepository   = userRepository;
        this.passwordEncoder  = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    /**
     * Register a new user.
     * Hashes the password, saves to DB, returns a JWT token.
     */
    public AuthResponse register(RegisterRequest request) {

        if (userRepository.existsByPhoneNumber(request.getPhoneNumber())) {
            throw new RuntimeException(
                "Phone number " + request.getPhoneNumber() + " is already registered."
            );
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException(
                "Email " + request.getEmail() + " is already registered."
            );
        }

        User newUser = new User();
        newUser.setFullName(request.getFullName());
        newUser.setPhoneNumber(request.getPhoneNumber());
        newUser.setEmail(request.getEmail());
        newUser.setPassword(passwordEncoder.encode(request.getPassword())); // hashed!
        newUser.setRole(request.getRole());
        newUser.setActive(true);

        User saved = userRepository.save(newUser);

        String token = jwtTokenProvider.generateToken(
            saved.getId(), saved.getPhoneNumber(), saved.getRole().name()
        );

        return new AuthResponse(token, saved.getId(), saved.getFullName(),
                                saved.getPhoneNumber(), saved.getRole());
    }

    /**
     * Login an existing user.
     * Verifies password against stored hash, returns a JWT token.
     */
    public AuthResponse login(LoginRequest request) {

        User user = userRepository.findByPhoneNumber(request.getPhoneNumber())
            .orElseThrow(() -> new RuntimeException(
                "No account found for phone: " + request.getPhoneNumber()
            ));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Incorrect password.");
        }

        if (!user.isActive()) {
            throw new RuntimeException("Account is suspended. Contact support.");
        }

        String token = jwtTokenProvider.generateToken(
            user.getId(), user.getPhoneNumber(), user.getRole().name()
        );

        return new AuthResponse(token, user.getId(), user.getFullName(),
                                user.getPhoneNumber(), user.getRole());
    }
}
