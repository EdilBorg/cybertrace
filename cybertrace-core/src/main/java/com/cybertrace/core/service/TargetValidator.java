package com.cybertrace.core.service;

public interface TargetValidator {
    ValidationResult validate(String url);

    record ValidationResult(boolean valid, String errorCode, String errorMessage) {}
}