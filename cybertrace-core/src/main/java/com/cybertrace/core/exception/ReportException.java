package com.cybertrace.core.exception;

public class ReportException extends CyberTraceException {
    public enum Code {
        GENERATION_FAILED,
        TEMPLATE_MISSING,
        FORMAT_UNSUPPORTED,
        FILE_WRITE_FAILED
    }

    public final Code code;

    public ReportException(Code code, String message) {
        super(message);
        this.code = code;
    }

    public ReportException(Code code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
    }
}