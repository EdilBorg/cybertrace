package com.cybertrace.core.exception;

public class PersistenceException extends CyberTraceException {
    public enum Code {
        DB_LOCKED,
        MIGRATION_FAILED,
        CONSTRAINT_VIOLATION,
        CONNECTION_FAILED
    }

    public final Code code;

    public PersistenceException(Code code, String message) {
        super(message);
        this.code = code;
    }

    public PersistenceException(Code code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
    }
}