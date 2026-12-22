package com.mtn.ussd.dto;

/**
 * What we send back to the telecom gateway — this text appears on the user's phone.
 *
 * continueSession = true  → menu stays open, user can keep pressing keys
 * continueSession = false → session closes, the call ends
 */
public class UssdResponse {

    private String message;
    private boolean continueSession;

    public UssdResponse(String message, boolean continueSession) {
        this.message         = message;
        this.continueSession = continueSession;
    }

    public UssdResponse() {}

    // ---- Factory helpers — make calling code more readable ----

    /** Keep the session open and show this message. */
    public static UssdResponse continueWith(String message) {
        return new UssdResponse(message, true);
    }

    /** Close the session and show this final message. */
    public static UssdResponse endWith(String message) {
        return new UssdResponse(message, false);
    }

    // ---- Getters ----
    public String getMessage()        { return message; }
    public boolean isContinueSession(){ return continueSession; }

    // ---- Setters ----
    public void setMessage(String message)               { this.message = message; }
    public void setContinueSession(boolean continueSession){ this.continueSession = continueSession; }
}
