package com.cybertrace.core.exception;

public class CyberTraceException extends RuntimeException {
    public CyberTraceException(String message) {
        super(message);
    }

    public CyberTraceException(String message, Throwable cause) {
        super(message, cause);
    }
}