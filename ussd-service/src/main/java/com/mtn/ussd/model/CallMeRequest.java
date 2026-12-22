package com.mtn.ussd.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * ============================================================
 * CALL ME REQUEST
 * ============================================================
 * Saved when a user selects the CALL_ME service and types
 * the number they want to be called back from.
 *
 * One row per request — a user may submit multiple requests.
 * ============================================================
 */
@Entity
@Table(name = "call_me_requests")
public class CallMeRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // The phone number of the user who made the request
    @Column(nullable = false)
    private String requesterPhone;

    // The number the user wants to call them back
    @Column(nullable = false)
    private String callBackPhone;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    // ---- No-arg constructor ----
    public CallMeRequest() {}

    public CallMeRequest(String requesterPhone, String callBackPhone) {
        this.requesterPhone = requesterPhone;
        this.callBackPhone  = callBackPhone;
        this.createdAt      = LocalDateTime.now();
    }

    // ---- Getters ----
    public Long getId()               { return id; }
    public String getRequesterPhone() { return requesterPhone; }
    public String getCallBackPhone()  { return callBackPhone; }
    public LocalDateTime getCreatedAt(){ return createdAt; }

    // ---- Setters ----
    public void setRequesterPhone(String requesterPhone){ this.requesterPhone = requesterPhone; }
    public void setCallBackPhone(String callBackPhone)  { this.callBackPhone = callBackPhone; }
}
