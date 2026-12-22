package com.mtn.ussd.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * ============================================================
 * USER LANGUAGE
 * ============================================================
 * Stores the preferred language for each phone number.
 * "rw" = Kinyarwanda (default)
 * "en" = English
 *
 * When a user selects category 9 ("Change Language") in the
 * main menu, we toggle their language here and show the menu
 * immediately in the new language. The choice is remembered
 * the next time they dial *140#.
 * ============================================================
 */
@Entity
@Table(name = "user_languages")
public class UserLanguage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // One row per phone number — must be unique
    @Column(nullable = false, unique = true)
    private String phoneNumber;

    // "rw" or "en" — default is "rw" (Kinyarwanda)
    @Column(nullable = false)
    private String language = "rw";

    @Column(nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();

    // ---- No-arg constructor — required by JPA ----
    public UserLanguage() {}

    // ---- Convenience constructor ----
    public UserLanguage(String phoneNumber, String language) {
        this.phoneNumber = phoneNumber;
        this.language    = language;
        this.updatedAt   = LocalDateTime.now();
    }

    // ---- Getters ----
    public Long getId()                  { return id; }
    public String getPhoneNumber()       { return phoneNumber; }
    public String getLanguage()          { return language; }
    public LocalDateTime getUpdatedAt()  { return updatedAt; }

    // ---- Setters ----
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public void setLanguage(String language)       { this.language = language; }
    public void setUpdatedAt(LocalDateTime t)      { this.updatedAt = t; }
}
