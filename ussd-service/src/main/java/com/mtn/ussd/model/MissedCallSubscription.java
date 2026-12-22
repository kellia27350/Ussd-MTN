package com.mtn.ussd.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * ============================================================
 * MISSED CALL SUBSCRIPTION
 * ============================================================
 * Tracks whether a phone number is subscribed to MTN's
 * Missed Call Alert service.
 *
 * One row per phone number — upserted on every MC_ON / MC_OFF.
 * ============================================================
 */
@Entity
@Table(name = "missed_call_subscriptions")
public class MissedCallSubscription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // One row per phone number
    @Column(nullable = false, unique = true)
    private String phoneNumber;

    // true = subscribed (MC_ON), false = unsubscribed (MC_OFF)
    @Column(nullable = false)
    private boolean subscribed;

    @Column(nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();

    // ---- No-arg constructor ----
    public MissedCallSubscription() {}

    public MissedCallSubscription(String phoneNumber, boolean subscribed) {
        this.phoneNumber = phoneNumber;
        this.subscribed  = subscribed;
        this.updatedAt   = LocalDateTime.now();
    }

    // ---- Getters ----
    public Long getId()                  { return id; }
    public String getPhoneNumber()       { return phoneNumber; }
    public boolean isSubscribed()        { return subscribed; }
    public LocalDateTime getUpdatedAt()  { return updatedAt; }

    // ---- Setters ----
    public void setPhoneNumber(String phoneNumber){ this.phoneNumber = phoneNumber; }
    public void setSubscribed(boolean subscribed) { this.subscribed = subscribed; }
    public void setUpdatedAt(LocalDateTime t)     { this.updatedAt = t; }
}
