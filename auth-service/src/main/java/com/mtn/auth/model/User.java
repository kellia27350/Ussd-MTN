package com.mtn.auth.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * ============================================================
 * USER MODEL
 * ============================================================
 * Represents a row in the "users" table in the auth_db database.
 *
 * Two types of users:
 *   ADMIN    — can create/edit/delete categories and products
 *   CUSTOMER — can browse and buy products via USSD *140#
 * ============================================================
 */
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String fullName;

    @Column(unique = true, nullable = false)
    private String phoneNumber;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;             // stored hashed — never plain text

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Column(nullable = false)
    private boolean active = true;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    // ---- No-arg constructor — required by JPA ----
    public User() {}

    // ---- Getters ----
    public Long getId()                    { return id; }
    public String getFullName()            { return fullName; }
    public String getPhoneNumber()         { return phoneNumber; }
    public String getEmail()               { return email; }
    public String getPassword()            { return password; }
    public Role getRole()                  { return role; }
    public boolean isActive()              { return active; }
    public LocalDateTime getCreatedAt()    { return createdAt; }

    // ---- Setters ----
    public void setFullName(String fullName)       { this.fullName = fullName; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public void setEmail(String email)             { this.email = email; }
    public void setPassword(String password)       { this.password = password; }
    public void setRole(Role role)                 { this.role = role; }
    public void setActive(boolean active)          { this.active = active; }

    // ---- Role enum ----
    public enum Role {
        ADMIN,
        CUSTOMER
    }
}
