package com.mtn.auth.dto;

import com.mtn.auth.model.User;

public class AuthResponse {

    private String token;
    private String tokenType;
    private Long userId;
    private String fullName;
    private String phoneNumber;
    private User.Role role;

    // ---- Main constructor ----
    public AuthResponse(String token, Long userId, String fullName,
            String phoneNumber, User.Role role) {
        this.token = token;
        this.tokenType = "Bearer"; // always "Bearer" — this is the HTTP standard
        this.userId = userId;
        this.fullName = fullName;
        this.phoneNumber = phoneNumber;
        this.role = role;
    }

    // ---- No-arg constructor (needed by Jackson for JSON serialization) ----
    public AuthResponse() {
    }

    // ---- Getters ----
    public String getToken() {
        return token;
    }

    public String getTokenType() {
        return tokenType;
    }

    public Long getUserId() {
        return userId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public User.Role getRole() {
        return role;
    }

    // ---- Setters ----
    public void setToken(String token) {
        this.token = token;
    }

    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public void setRole(User.Role role) {
        this.role = role;
    }
}
