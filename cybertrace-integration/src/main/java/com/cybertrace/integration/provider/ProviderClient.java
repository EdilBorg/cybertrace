package com.cybertrace.integration.provider;

import com.cybertrace.core.domain.ProviderConfig;
import com.cybertrace.core.domain.ScanProfile;
import com.cybertrace.core.domain.ScanScope;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public interface ProviderClient {
    String providerId();
    String providerName();
    boolean isConfigured(ProviderConfig config);
    CompletableFuture<ProviderTestResult> testConnection(ProviderConfig config);
    CompletableFuture<ProviderScanResult> startScan(ProviderConfig config, String url, ScanScope scope, ScanProfile profile);
    CompletableFuture<ProviderScanStatus> pollStatus(ProviderConfig config, String providerScanId);
    ProviderScanResult getResult(ProviderConfig config, String providerScanId);
    void cancelScan(ProviderConfig config, String providerScanId);

    record ProviderTestResult(boolean success, String message, int quotaRemaining) {}

    record ProviderScanResult(
        String providerScanId,
        ScanStatus status,
        List<ProviderFinding> findings,
        String error,
        Duration duration
    ) {}

    record ProviderFinding(
        String providerFindingId,
        String title,
        String description,
        com.cybertrace.core.domain.Finding.Severity severity,
        com.cybertrace.core.domain.Finding.Confidence confidence,
        String category,
        String cweId,
        String cvssVector,
        String evidence,
        List<String> fixSteps,
        List<String> references
    ) {}

    enum ScanStatus { PENDING, RUNNING, COMPLETED, FAILED, QUOTA_EXCEEDED, CANCELLED }

    record ProviderScanStatus(ScanStatus status, String message, int progressPercent) {}
}