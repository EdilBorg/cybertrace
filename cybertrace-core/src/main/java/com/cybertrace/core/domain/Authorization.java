package com.cybertrace.core.domain;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record Authorization(
    String id,
    @NotBlank String assetId,
    @NotBlank String authorizedBy,
    @NotNull AuthType authType,
    String reference,
    String evidencePath,
    @NotBlank String scopeJson,
    long confirmedAt,
    Long expiresAt,
    boolean activeScanAllowed,
    Long activeScanConfirmedAt,
    String activeScanConfirmedBy
) {
    public enum AuthType { WRITTEN, VERBAL, TICKET_REFERENCE, CONTRACT }

    public static Authorization create(
        String assetId, String authorizedBy, AuthType authType, String reference,
        String evidencePath, ScanScope scope, long expiresAt
    ) {
        long now = System.currentTimeMillis();
        return new Authorization(
            UUID.randomUUID().toString(),
            assetId,
            requireNonBlank(authorizedBy),
            authType,
            reference,
            evidencePath,
            scope.toJson(),
            now,
            expiresAt > 0 ? expiresAt : null,
            false,
            null,
            null
        );
    }

    public Authorization withActiveScanAllowed(boolean allowed, String confirmedBy) {
        return new Authorization(
            id, assetId, authorizedBy, authType, reference, evidencePath, scopeJson,
            confirmedAt, expiresAt, allowed,
            allowed ? System.currentTimeMillis() : null,
            allowed ? confirmedBy : null
        );
    }

    public ScanScope scope() {
        return ScanScope.fromJson(scopeJson);
    }

    public boolean isExpired() {
        return expiresAt != null && System.currentTimeMillis() > expiresAt;
    }

    private static String requireNonBlank(String s) {
        if (s == null || s.isBlank()) {
            throw new com.cybertrace.core.exception.ValidationException("Value cannot be blank");
        }
        return s.strip();
    }
}