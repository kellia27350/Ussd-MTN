package com.mtn.ussd.dto;

/**
 * What the telecom gateway sends us on every key press.
 *
 * New session (user dials *140#):
 * { "sessionId": "123", "phoneNumber": "+250780000000", "input": "", "newSession": true }
 *
 * Continuing session (user presses a key):
 * { "sessionId": "123", "phoneNumber": "+250780000000", "input": "1", "newSession": false }
 */
public class UssdRequest {

    private String sessionId;
    private String phoneNumber;
    private String input;
    private boolean newSession;

    // ---- Getters ----
    public String getSessionId()   { return sessionId; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getInput()       { return input; }
    public boolean isNewSession()  { return newSession; }

    // ---- Setters ----
    public void setSessionId(String sessionId)     { this.sessionId = sessionId; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public void setInput(String input)             { this.input = input; }
    public void setNewSession(boolean newSession)  { this.newSession = newSession; }
}
