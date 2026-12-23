package com.mtn.ussd.dto;

public class UssdResponse {

    private String message;
    private boolean continueSession;

    public UssdResponse(String message, boolean continueSession) {
        this.message = message;
        this.continueSession = continueSession;
    }

    public UssdResponse() {
    }

    public static UssdResponse continueWith(String message) {
        return new UssdResponse(message, true);
    }

    public static UssdResponse endWith(String message) {
        return new UssdResponse(message, false);
    }

    // ---- Getters ----
    public String getMessage() {
        return message;
    }

    public boolean isContinueSession() {
        return continueSession;
    }

    // ---- Setters ----
    public void setMessage(String message) {
        this.message = message;
    }

    public void setContinueSession(boolean continueSession) {
        this.continueSession = continueSession;
    }
}
