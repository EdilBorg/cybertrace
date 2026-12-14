package com.cybertrace.core.domain;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record HistoryEntry(
    String id,
    @NotBlank String scanId,
    @NotBlank String provider,
    @NotBlank String method,
    @NotBlank String endpoint,
    Integer statusCode,
    long durationMs,
    String requestSanitized,
    String responseSanitized,
    String error,
    long createdAt
) {
    public static HistoryEntry create(
        String scanId, String provider, String method, String endpoint,
        Integer statusCode, long durationMs, String requestSanitized, String responseSanitized, String error
    ) {
        return new HistoryEntry(
            UUID.randomUUID().toString(),
            scanId,
            provider,
            method,
            endpoint,
            statusCode,
            durationMs,
            requestSanitized,
            responseSanitized,
            error,
            System.currentTimeMillis()
        );
    }
}