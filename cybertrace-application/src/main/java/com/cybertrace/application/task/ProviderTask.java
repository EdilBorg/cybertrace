package com.cybertrace.application.task;

import com.cybertrace.core.domain.Scan;
import com.cybertrace.core.domain.ProviderConfig;
import com.cybertrace.core.domain.ScanScope;
import com.cybertrace.core.domain.ScanProfile;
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
    private final String assetUrl;
    private final ProviderConfig config;
    private final ScanScope scope;
    private final ScanProfile profile;
    private final ProviderClient client;
    private final ScanRepository scanRepo;
    private final ScanResultRepository scanResultRepo;
    private final HistoryRepository historyRepo;
    private final LogSanitizer logSanitizer;
    private static final ObjectMapper MAPPER = new ObjectMapper();

    public ProviderTask(Scan scan, String assetUrl, ProviderConfig config, ScanScope scope, ScanProfile profile, ProviderClient client,
                        ScanRepository scanRepo, ScanResultRepository scanResultRepo,
                        HistoryRepository historyRepo, LogSanitizer logSanitizer) {
        this.scan = scan;
        this.assetUrl = assetUrl;
        this.config = config;
        this.scope = scope;
        this.profile = profile;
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
            ProviderClient.ProviderScanResult startResult = client.startScan(config, assetUrl, scope, profile).join();
            scanResult = scanResult.withProviderScanId(startResult.providerScanId());
            scanResult = scanResult.withStatus(ScanResult.ScanResultStatus.RUNNING);
            scanResultRepo.save(scanResult);

            ProviderClient.ProviderScanStatus status;
            do {
                try {
                    Thread.sleep(2000);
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
            String requestBody;
            try {
                requestBody = String.format("{\"url\":\"%s\",\"scanners\":%s}", assetUrl, MAPPER.writeValueAsString(config.defaultScanners()));
            } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
                requestBody = String.format("{\"url\":\"%s\"}", assetUrl);
            }
            String sanitizedRequest = logSanitizer.sanitize(requestBody);
            String sanitizedError = logSanitizer.sanitize("Quota exceeded");
            HistoryEntry history = HistoryEntry.create(
                scan.id(), config.providerId(), "POST", "/api/v3/scan",
                429, 0, sanitizedRequest, "", sanitizedError
            );
            historyRepo.save(history);
            return new ProviderResult(scanResult.id(), startResult.providerScanId(),
                ProviderClient.ScanStatus.QUOTA_EXCEEDED, List.of(),
                "Quota exceeded", Duration.ZERO);
                } else if (status.status() == ProviderClient.ScanStatus.CANCELLED) {
                    throw new ProviderException(ProviderException.Code.PROVIDER_ERROR, "Scan cancelled");
                }
            } while (status.status() != ProviderClient.ScanStatus.COMPLETED);

            ProviderClient.ProviderScanResult result = client.getResult(config, startResult.providerScanId());

            scanResult = scanResult.withStatus(ScanResult.ScanResultStatus.COMPLETED)
                .withFindings(MAPPER.writeValueAsString(result.findings()))
                .withDuration(result.duration().toMillis());
            scanResultRepo.save(scanResult);

            String requestBody = String.format("{\"url\":\"%s\",\"scanners\":%s}", assetUrl, MAPPER.writeValueAsString(config.defaultScanners()));
            String sanitizedRequest = logSanitizer.sanitize(requestBody);
            String sanitizedResponse = logSanitizer.sanitize("Scan completed with " + result.findings().size() + " findings in " + result.duration().toMillis() + "ms");
            HistoryEntry history = HistoryEntry.create(
                scan.id(), config.providerId(), "POST", "/api/v3/scan",
                200, result.duration().toMillis(), sanitizedRequest, sanitizedResponse, null
            );
            historyRepo.save(history);

            return new ProviderResult(scanResult.id(), startResult.providerScanId(),
                ProviderClient.ScanStatus.COMPLETED, result.findings(), null, result.duration());

        } catch (ProviderException e) {
            String errorMsg = e.getMessage();
            String sanitizedError = logSanitizer.sanitize(errorMsg);
            String requestBody;
            try {
                requestBody = String.format("{\"url\":\"%s\",\"scanners\":%s}", assetUrl, MAPPER.writeValueAsString(config.defaultScanners()));
            } catch (com.fasterxml.jackson.core.JsonProcessingException ex) {
                requestBody = String.format("{\"url\":\"%s\"}", assetUrl);
            }
            String sanitizedRequest = logSanitizer.sanitize(requestBody);
            HistoryEntry history = HistoryEntry.create(
                scan.id(), config.providerId(), "POST", "/api/v3/scan",
                500, 0, sanitizedRequest, "", sanitizedError
            );
            historyRepo.save(history);
            throw e;
        } catch (Exception e) {
            String errorMsg = e.getMessage();
            String sanitizedError = logSanitizer.sanitize(errorMsg);
            String requestBody;
            try {
                requestBody = String.format("{\"url\":\"%s\",\"scanners\":%s}", assetUrl, MAPPER.writeValueAsString(config.defaultScanners()));
            } catch (com.fasterxml.jackson.core.JsonProcessingException ex) {
                requestBody = String.format("{\"url\":\"%s\"}", assetUrl);
            }
            String sanitizedRequest = logSanitizer.sanitize(requestBody);
            HistoryEntry history = HistoryEntry.create(
                scan.id(), config.providerId(), "POST", "/api/v3/scan",
                500, 0, sanitizedRequest, "", sanitizedError
            );
            historyRepo.save(history);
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