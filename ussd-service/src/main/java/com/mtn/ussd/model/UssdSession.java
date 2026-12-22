package com.mtn.ussd.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * ============================================================
 * USSD SESSION MODEL
 * ============================================================
 * Tracks where a user is in the *140# menu at any given moment.
 *
 * Session steps:
 *   MAIN_MENU    → user is seeing the category list
 *   PRODUCT_LIST → user picked a category, seeing products
 *   CONFIRM_BUY  → user picked a product, asked to confirm
 *   COMPLETED    → session finished
 * ============================================================
 */
@Entity
@Table(name = "ussd_sessions")
public class UssdSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String sessionId;

    @Column(nullable = false)
    private String phoneNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SessionStep currentStep;

    @Column
    private Long selectedCategoryId;

    @Column
    private Long selectedProductId;

    // Which page of the main menu the user is currently on.
    // 0 = page 1 (items 1-6 + Next), 1 = page 2 (items 7+).
    // Null is treated as 0 — safe for existing rows in the database.
    @Column
    private Integer menuPage = 0;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SessionStatus status = SessionStatus.ACTIVE;

    @Column(nullable = false, updatable = false)
    private LocalDateTime startedAt = LocalDateTime.now();

    @Column
    private LocalDateTime lastActivityAt = LocalDateTime.now();

    @Column
    private LocalDateTime endedAt;

    // ---- No-arg constructor ----
    public UssdSession() {}

    // ---- Getters ----
    public Long getId()                        { return id; }
    public String getSessionId()               { return sessionId; }
    public String getPhoneNumber()             { return phoneNumber; }
    public SessionStep getCurrentStep()        { return currentStep; }
    public Long getSelectedCategoryId()        { return selectedCategoryId; }
    public Long getSelectedProductId()         { return selectedProductId; }
    public Integer getMenuPage()               { return menuPage; }
    public SessionStatus getStatus()           { return status; }
    public LocalDateTime getStartedAt()        { return startedAt; }
    public LocalDateTime getLastActivityAt()   { return lastActivityAt; }
    public LocalDateTime getEndedAt()          { return endedAt; }

    // ---- Setters ----
    public void setSessionId(String sessionId)               { this.sessionId = sessionId; }
    public void setPhoneNumber(String phoneNumber)           { this.phoneNumber = phoneNumber; }
    public void setCurrentStep(SessionStep currentStep)      { this.currentStep = currentStep; }
    public void setSelectedCategoryId(Long selectedCategoryId){ this.selectedCategoryId = selectedCategoryId; }
    public void setSelectedProductId(Long selectedProductId) { this.selectedProductId = selectedProductId; }
    public void setMenuPage(Integer menuPage)                { this.menuPage = menuPage; }
    public void setStatus(SessionStatus status)              { this.status = status; }
    public void setLastActivityAt(LocalDateTime t)           { this.lastActivityAt = t; }
    public void setEndedAt(LocalDateTime endedAt)            { this.endedAt = endedAt; }

    // ---- Enums ----
    public enum SessionStep   { MAIN_MENU, PRODUCT_LIST, CONFIRM_BUY, COMPLETED }
    public enum SessionStatus { ACTIVE, COMPLETED, EXPIRED }
}
