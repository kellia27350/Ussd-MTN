package com.mtn.auth.dto;

import com.mtn.auth.model.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * ============================================================
 * REGISTER REQUEST DTO
 * ============================================================
 * Shape of the JSON body for POST /auth/register.
 *
 * Example:
 * {
 *   "fullName":    "John Doe",
 *   "phoneNumber": "+250780000000",
 *   "email":       "john@example.com",
 *   "password":    "mySecret123",
 *   "role":        "CUSTOMER"
 * }
 * ============================================================
 */
public class RegisterRequest {

    @NotBlank(message = "Full name is required")
    private String fullName;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^\\+?[0-9]{10,15}$",
             message = "Phone number must be 10-15 digits, optionally starting with +")
    private String phoneNumber;

    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid email address")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;

    private User.Role role = User.Role.CUSTOMER;  // defaults to CUSTOMER if not specified

    // ---- Getters ----
    public String getFullName()    { return fullName; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getEmail()       { return email; }
    public String getPassword()    { return password; }
    public User.Role getRole()     { return role; }

    // ---- Setters ----
    public void setFullName(String fullName)       { this.fullName = fullName; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public void setEmail(String email)             { this.email = email; }
    public void setPassword(String password)       { this.password = password; }
    public void setRole(User.Role role)            { this.role = role; }
}
