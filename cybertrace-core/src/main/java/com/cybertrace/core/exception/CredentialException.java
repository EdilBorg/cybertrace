package com.cybertrace.core.exception;

public class CredentialException extends CyberTraceException {
    public enum Code {
        KEYSTORE_ERROR,
        MASTER_PASSWORD_INVALID,
        ENCRYPTION_FAILED,
        DECRYPTION_FAILED,
        KEY_NOT_FOUND
    }

    public final Code code;

    public CredentialException(Code code, String message) {
        super(message);
        this.code = code;
    }

    public CredentialException(Code code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
    }
}