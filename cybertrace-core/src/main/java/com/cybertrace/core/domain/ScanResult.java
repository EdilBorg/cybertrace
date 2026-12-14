package com.cybertrace.core.domain;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record ScanResult(
    String id,
    @NotBlank String scanId,
    @NotBlank String provider,
    String providerScanId,
    @NotNull ScanResultStatus status,
    long startedAt,
    Long completedAt,
    String findingsJson,
    String error,
    Long durationMs
) {
    public enum ScanResultStatus {
        PENDING, RUNNING, COMPLETED, FAILED, QUOTA_EXCEEDED, CANCELLED;

        public boolean isTerminal() {
            return this == COMPLETED || this == FAILED || this == QUOTA_EXCEEDED || this == CANCELLED;
        }
    }

    public static ScanResult create(String scanId, String provider) {
        return new ScanResult(
            UUID.randomUUID().toString(),
            scanId,
            provider,
            null,
            ScanResultStatus.PENDING,
            System.currentTimeMillis(),
            null,
            null,
            null,
            null
        );
    }

    public ScanResult withProviderScanId(String providerScanId) {
        return new ScanResult(id, scanId, provider, providerScanId, status, startedAt, completedAt, findingsJson, error, durationMs);
    }

    public ScanResult withStatus(ScanResultStatus status) {
        return new ScanResult(id, scanId, provider, providerScanId, status, startedAt, status.isTerminal() ? System.currentTimeMillis() : null, findingsJson, error, durationMs);
    }

    public ScanResult withFindings(String findingsJson) {
        return new ScanResult(id, scanId, provider, providerScanId, status, startedAt, completedAt, findingsJson, error, durationMs);
    }

    public ScanResult withError(String error) {
        return new ScanResult(id, scanId, provider, providerScanId, status, startedAt, completedAt, findingsJson, error, durationMs);
    }

    public ScanResult withDuration(long durationMs) {
        return new ScanResult(id, scanId, provider, providerScanId, status, startedAt, completedAt, findingsJson, error, durationMs);
    }
}