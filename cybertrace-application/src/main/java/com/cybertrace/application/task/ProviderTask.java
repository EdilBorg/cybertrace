package com.cybertrace.application.task;

import com.cybertrace.core.domain.Scan;
import com.cybertrace.core.domain.ProviderConfig;
import com.cybertrace.core.domain.ScanScope;
import com.cybertrace.integration.provider.ProviderClient;
import com.cybertrace.core.port.ScanRepository;
import com.cybertrace.core.port.ScanResultRepository;
import com.cybertrace.core.port.HistoryRepository;
import com.cybertrace.core.service.LogSanitizer;
import com.cybertrace.core.domain.ScanResult;
import com.cybertrace.core.domain.HistoryEntry;
import com.cybertrace.core.exception.ProviderException;
import com.cybertrace.integration.provider.ProviderRegistry;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.Callable;

import com.fasterxml.jackson.databind.ObjectMapper;

public class ProviderTask implements Callable<ProviderTask.ProviderResult> {
    private final Scan scan;
    private final ProviderConfig config;
    private final ScanScope scope;
    private final ProviderClient client;
    private final ScanRepository scanRepo;
    private final ScanResultRepository scanResultRepo;
    private final HistoryRepository historyRepo;
    private final LogSanitizer logSanitizer;
    private static final ObjectMapper MAPPER = new ObjectMapper();

    public ProviderTask(Scan scan, ProviderConfig config, ScanScope scope, ProviderClient client,
                        ScanRepository scanRepo, ScanResultRepository scanResultRepo,
                        HistoryRepository historyRepo, LogSanitizer logSanitizer) {
        this.scan = scan;
        this.config = config;
        this.scope = scope;
        this.client = client;
        this.scanRepo = scanRepo;
        this.scanResultRepo = scanResultRepo;
        this.historyRepo = historyRepo;
        this.logSanitizer = logSanitizer;
    }

    @Override
    public ProviderResult call() {
        ScanResult scanResult = ScanResult.create(scan.id(), client.providerId());
        scanResult = scanResultRepo.save(scanResult);

        try {
            // Start scan
            ProviderClient.ProviderScanResult startResult = client.startScan(config, "", ScanScope.defaultScope(), null).join();
            scanResult = scanResult.withProviderScanId(startResult.providerScanId());
            scanResult = scanResult.withStatus(ScanResult.ScanResultStatus.RUNNING);
            scanResultRepo.save(scanResult);

            // Poll for completion
            ProviderClient.ProviderScanStatus status;
            do {
                try {
                    Thread.sleep(2000); // Poll every 2 seconds
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new ProviderException(ProviderException.Code.PROVIDER_ERROR, "Scan interrupted");
                }
                status = client.pollStatus(config, startResult.providerScanId()).join();

                if (status.status() == ProviderClient.ScanStatus.FAILED) {
                    throw new ProviderException(ProviderException.Code.PROVIDER_ERROR, status.message());
                } else if (status.status() == ProviderClient.ScanStatus.QUOTA_EXCEEDED) {
                    scanResult = scanResult.withStatus(ScanResult.ScanResultStatus.QUOTA_EXCEEDED);
                    scanResultRepo.save(scanResult);
                    return new ProviderResult(scanResult.id(), startResult.providerScanId(),
                        ProviderClient.ScanStatus.QUOTA_EXCEEDED, List.of(),
                        "Quota exceeded", Duration.ZERO);
                } else if (status.status() == ProviderClient.ScanStatus.CANCELLED) {
                    throw new ProviderException(ProviderException.Code.PROVIDER_ERROR, "Scan cancelled");
                }
            } while (status.status() != ProviderClient.ScanStatus.COMPLETED);

            // Get final results
            ProviderClient.ProviderScanResult result = client.getResult(config, startResult.providerScanId());

            // Save scan result with findings
            scanResult = scanResult.withStatus(ScanResult.ScanResultStatus.COMPLETED)
                .withFindings(MAPPER.writeValueAsString(result.findings()))
                .withDuration(result.duration().toMillis());
            scanResultRepo.save(scanResult);

            // Log history entry (sanitized)
            String sanitizedRequest = logSanitizer.sanitize("POST /api/v3/scan with target URL");
            String sanitizedResponse = logSanitizer.sanitize("Scan completed with " + result.findings().size() + " findings");
            HistoryEntry history = HistoryEntry.create(
                scan.id(), config.providerId(), "POST", "/api/v3/scan",
                200, result.duration().toMillis(), sanitizedRequest, sanitizedResponse, null
            );
            historyRepo.save(history);

            return new ProviderResult(scanResult.id(), startResult.providerScanId(),
                ProviderClient.ScanStatus.COMPLETED, result.findings(), null, result.duration());

        } catch (ProviderException e) {
            throw e;
        } catch (Exception e) {
            String errorMsg = e.getMessage();
            String sanitizedError = logSanitizer.sanitize(errorMsg);
            return new ProviderResult(scanResult.id(), null,
                ProviderClient.ScanStatus.FAILED, List.of(), sanitizedError, Duration.ZERO);
        }
    }

    public record ProviderResult(
        String scanResultId,
        String providerScanId,
        ProviderClient.ScanStatus status,
        List<ProviderClient.ProviderFinding> findings,
        String error,
        Duration duration
    ) {}
}