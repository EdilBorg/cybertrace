package com.cybertrace.core.exception;

public class AuthorizationException extends CyberTraceException {
    public enum Code {
        NO_AUTHORIZATION,
        AUTHORIZATION_EXPIRED,
        OUT_OF_SCOPE,
        ACTIVE_SCAN_NOT_AUTHORIZED,
        ACTIVE_SCAN_NOT_CONFIRMED
    }

    public final Code code;

    public AuthorizationException(Code code, String message) {
        super(message);
        this.code = code;
    }
}