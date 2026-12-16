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
    private final String scannersUsed;
    private static final ObjectMapper MAPPER = new ObjectMapper();

    public ProviderTask(Scan scan, String assetUrl, ProviderConfig config, ScanScope scope, ScanProfile profile, ProviderClient client,
                        ScanRepository scanRepo, ScanResultRepository scanResultRepo,
                        HistoryRepository historyRepo, LogSanitizer logSanitizer, String scannersUsed) {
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
        this.scannersUsed = scannersUsed;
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

            // Check if provider is synchronous (immediately COMPLETED)
            ProviderClient.ProviderScanStatus initialStatus = client.pollStatus(config, startResult.providerScanId()).join();
            
            if (initialStatus.status() == ProviderClient.ScanStatus.COMPLETED) {
                // Synchronous provider (e.g., Shodan) - result already available
                ProviderClient.ProviderScanResult result = client.getResult(config, startResult.providerScanId());
                return handleCompletedResult(scanResult, startResult, result);
            }

            // Asynchronous provider (e.g., VulnRadar) - poll until completion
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
                    return handleFailedResult(scanResult, startResult, status.message());
                } else if (status.status() == ProviderClient.ScanStatus.QUOTA_EXCEEDED) {
                    return handleQuotaExceeded(scanResult, startResult);
                } else if (status.status() == ProviderClient.ScanStatus.CANCELLED) {
                    return handleCancelled(scanResult, startResult);
                }
            } while (status.status() != ProviderClient.ScanStatus.COMPLETED);

            // Completed - get results
            ProviderClient.ProviderScanResult result = client.getResult(config, startResult.providerScanId());
            return handleCompletedResult(scanResult, startResult, result);

        } catch (ProviderException e) {
            return handleProviderException(scanResult, e);
        } catch (Exception e) {
            return handleGenericException(scanResult, e);
        }
    }

    private ProviderResult handleCompletedResult(ScanResult scanResult, ProviderClient.ProviderScanResult startResult, ProviderClient.ProviderScanResult result) {
        String findingsJson;
        try {
            findingsJson = MAPPER.writeValueAsString(result.findings());
        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
            findingsJson = "[]";
        }
        scanResult = scanResult.withStatus(ScanResult.ScanResultStatus.COMPLETED)
            .withFindings(findingsJson)
            .withDuration(result.duration().toMillis());
        scanResultRepo.save(scanResult);

        String requestBody = buildRequestBody();
        String sanitizedRequest = logSanitizer.sanitize(requestBody);
        String sanitizedResponse = logSanitizer.sanitize("Scan completed with " + result.findings().size() + " findings in " + result.duration().toMillis() + "ms");
        HistoryEntry history = HistoryEntry.create(
            scan.id(), config.providerId(), getProviderHttpMethod(config.providerId()), getProviderEndpoint(config.providerId()),
            200, result.duration().toMillis(), sanitizedRequest, sanitizedResponse, null
        );
        historyRepo.save(history);

        return new ProviderResult(scanResult.id(), startResult.providerScanId(),
            ProviderClient.ScanStatus.COMPLETED, result.findings(), null, result.duration());
    }

    private ProviderResult handleFailedResult(ScanResult scanResult, ProviderClient.ProviderScanResult startResult, String errorMessage) {
        scanResult = scanResult.withStatus(ScanResult.ScanResultStatus.FAILED)
            .withError(errorMessage);
        scanResultRepo.save(scanResult);

        String requestBody = buildRequestBody();
        String sanitizedRequest = logSanitizer.sanitize(requestBody);
        String sanitizedError = logSanitizer.sanitize(errorMessage);
        HistoryEntry history = HistoryEntry.create(
            scan.id(), config.providerId(), getProviderHttpMethod(config.providerId()), getProviderEndpoint(config.providerId()),
            500, 0, sanitizedRequest, "", sanitizedError
        );
        historyRepo.save(history);

        return new ProviderResult(scanResult.id(), startResult.providerScanId(),
            ProviderClient.ScanStatus.FAILED, List.of(), errorMessage, Duration.ZERO);
    }

    private ProviderResult handleQuotaExceeded(ScanResult scanResult, ProviderClient.ProviderScanResult startResult) {
        scanResult = scanResult.withStatus(ScanResult.ScanResultStatus.QUOTA_EXCEEDED);
        scanResultRepo.save(scanResult);
        String requestBody = buildRequestBody();
        String sanitizedRequest = logSanitizer.sanitize(requestBody);
        String sanitizedError = logSanitizer.sanitize("Quota exceeded");
        HistoryEntry history = HistoryEntry.create(
            scan.id(), config.providerId(), getProviderHttpMethod(config.providerId()), getProviderEndpoint(config.providerId()),
            429, 0, sanitizedRequest, "", sanitizedError
        );
        historyRepo.save(history);
        return new ProviderResult(scanResult.id(), startResult.providerScanId(),
            ProviderClient.ScanStatus.QUOTA_EXCEEDED, List.of(),
            "Quota exceeded", Duration.ZERO);
    }

    private ProviderResult handleCancelled(ScanResult scanResult, ProviderClient.ProviderScanResult startResult) {
        scanResult = scanResult.withStatus(ScanResult.ScanResultStatus.CANCELLED);
        scanResultRepo.save(scanResult);
        String requestBody = buildRequestBody();
        String sanitizedRequest = logSanitizer.sanitize(requestBody);
        String sanitizedError = logSanitizer.sanitize("Scan cancelled");
        HistoryEntry history = HistoryEntry.create(
            scan.id(), config.providerId(), getProviderHttpMethod(config.providerId()), getProviderEndpoint(config.providerId()),
            499, 0, sanitizedRequest, "", sanitizedError
        );
        historyRepo.save(history);
        return new ProviderResult(scanResult.id(), startResult.providerScanId(),
            ProviderClient.ScanStatus.CANCELLED, List.of(),
            "Scan cancelled", Duration.ZERO);
    }

    private ProviderResult handleProviderException(ScanResult scanResult, ProviderException e) {
        String errorMsg = e.getMessage();
        String sanitizedError = logSanitizer.sanitize(errorMsg);
        String requestBody = buildRequestBody();
        String sanitizedRequest = logSanitizer.sanitize(requestBody);
        HistoryEntry history = HistoryEntry.create(
            scan.id(), config.providerId(), getProviderHttpMethod(config.providerId()), getProviderEndpoint(config.providerId()),
            500, 0, sanitizedRequest, "", sanitizedError
        );
        historyRepo.save(history);
        throw e;
    }

    private ProviderResult handleGenericException(ScanResult scanResult, Exception e) {
        String errorMsg = e.getMessage();
        String sanitizedError = logSanitizer.sanitize(errorMsg);
        String requestBody = buildRequestBody();
        String sanitizedRequest = logSanitizer.sanitize(requestBody);
        HistoryEntry history = HistoryEntry.create(
            scan.id(), config.providerId(), getProviderHttpMethod(config.providerId()), getProviderEndpoint(config.providerId()),
            500, 0, sanitizedRequest, "", sanitizedError
        );
        historyRepo.save(history);
        return new ProviderResult(scanResult.id(), null,
            ProviderClient.ScanStatus.FAILED, List.of(), sanitizedError, Duration.ZERO);
    }

    private String getProviderHttpMethod(String providerId) {
        return switch (providerId) {
            case "shodan" -> "GET";
            case "vulnradar" -> "POST";
            case "guardr" -> "POST";
            default -> "GET";
        };
    }

    private String getProviderEndpoint(String providerId) {
        return switch (providerId) {
            case "shodan" -> "/shodan/host";
            case "vulnradar" -> "/api/v3/scan";
            case "guardr" -> "/api/v1/scan";
            default -> "/api/scan";
        };
    }

    private String buildRequestBody() {
        try {
            return String.format("{\"url\":\"%s\",\"scanners\":%s}", assetUrl, MAPPER.writeValueAsString(scannersUsed));
        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
            return String.format("{\"url\":\"%s\"}", assetUrl);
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