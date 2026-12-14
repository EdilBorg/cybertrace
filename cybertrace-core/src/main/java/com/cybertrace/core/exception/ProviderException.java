package com.cybertrace.core.exception;

public class ProviderException extends CyberTraceException {
    public enum Code {
        UNAUTHORIZED,
        QUOTA_EXCEEDED,
        RATE_LIMITED,
        NETWORK_ERROR,
        PROVIDER_ERROR,
        NOT_CONFIGURED
    }

    public final Code code;

    public ProviderException(Code code, String message) {
        super(message);
        this.code = code;
    }

    public ProviderException(Code code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
    }
}