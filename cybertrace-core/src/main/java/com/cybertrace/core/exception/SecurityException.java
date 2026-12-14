package com.cybertrace.core.exception;

public class SecurityException extends CyberTraceException {
    public enum Code {
        SANITIZATION_FAILED,
        AUDIT_LOG_FAILED,
        DNS_REBINDING_DETECTED,
        SSRF_ATTEMPT
    }

    public final Code code;

    public SecurityException(Code code, String message) {
        super(message);
        this.code = code;
    }

    public SecurityException(Code code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
    }
}