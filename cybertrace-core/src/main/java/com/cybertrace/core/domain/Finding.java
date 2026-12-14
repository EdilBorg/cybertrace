package com.cybertrace.core.domain;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record Finding(
    String id,
    @NotBlank String scanResultId,
    @NotBlank String providerFindingId,
    @NotBlank String title,
    String description,
    @NotNull Severity severity,
    @NotNull Confidence confidence,
    String category,
    String cweId,
    String cvssVector,
    @NotNull FindingStatus status,
    long firstSeen,
    long lastSeen,
    String correlatedFindingId
) {
    public enum Severity { CRITICAL, HIGH, MEDIUM, LOW, INFO }
    public enum Confidence { HIGH, MEDIUM, LOW, FALSE_POSITIVE }
    public enum FindingStatus { NEW, INVESTIGATING, CONFIRMED, FALSE_POSITIVE, FIXED, REGRESSED }

    public static Finding create(
        String scanResultId, String providerFindingId, String title, String description,
        Severity severity, Confidence confidence, String category, String cweId, String cvssVector
    ) {
        long now = System.currentTimeMillis();
        return new Finding(
            UUID.randomUUID().toString(),
            scanResultId,
            providerFindingId,
            title,
            description,
            severity,
            confidence,
            category,
            cweId,
            cvssVector,
            FindingStatus.NEW,
            now,
            now,
            null
        );
    }

    public Finding withStatus(FindingStatus status) {
        return new Finding(id, scanResultId, providerFindingId, title, description, severity, confidence, category, cweId, cvssVector, status, firstSeen, System.currentTimeMillis(), correlatedFindingId);
    }

    public Finding withCorrelation(String correlatedFindingId) {
        return new Finding(id, scanResultId, providerFindingId, title, description, severity, confidence, category, cweId, cvssVector, status, firstSeen, lastSeen, correlatedFindingId);
    }

    public Finding withUpdatedTimestamp() {
        return new Finding(id, scanResultId, providerFindingId, title, description, severity, confidence, category, cweId, cvssVector, status, firstSeen, System.currentTimeMillis(), correlatedFindingId);
    }
}