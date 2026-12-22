package com.mtn.auth.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * ============================================================
 * LOGIN REQUEST DTO
 * ============================================================
 * Shape of the JSON body for POST /auth/login.
 *
 * Example:
 * {
 *   "phoneNumber": "+250780000000",
 *   "password":    "mySecret123"
 * }
 * ============================================================
 */
public class LoginRequest {

    @NotBlank(message = "Phone number is required")
    private String phoneNumber;

    @NotBlank(message = "Password is required")
    private String password;

    // ---- Getters ----
    public String getPhoneNumber() { return phoneNumber; }
    public String getPassword()    { return password; }

    // ---- Setters ----
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public void setPassword(String password)       { this.password = password; }
}
