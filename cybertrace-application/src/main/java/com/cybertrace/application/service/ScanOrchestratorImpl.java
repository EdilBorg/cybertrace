package com.cybertrace.application.service;

import com.cybertrace.core.domain.Asset;
import com.cybertrace.core.domain.Scan;
import com.cybertrace.core.domain.ScanProfile;
import com.cybertrace.core.domain.ScanScope;
import com.cybertrace.core.domain.ScanTrigger;
import com.cybertrace.core.port.ScanOrchestrator;
import com.cybertrace.core.port.ScanRepository;
import com.cybertrace.core.port.ScanResultRepository;
import com.cybertrace.core.port.FindingRepository;
import com.cybertrace.core.port.HistoryRepository;
import com.cybertrace.core.port.AssetRepository;
import com.cybertrace.core.port.CredentialStore;
import com.cybertrace.core.service.FindingCorrelator;
import com.cybertrace.core.port.EventPublisher;
import com.cybertrace.integration.provider.ProviderClient;
import com.cybertrace.integration.provider.ProviderRegistry;
import com.cybertrace.core.domain.ProviderConfig;
import com.cybertrace.core.domain.ScanResult;
import com.cybertrace.core.exception.AuthorizationException;
import com.cybertrace.core.exception.ProviderException;
import com.cybertrace.core.service.LogSanitizer;
import com.cybertrace.core.domain.SecurityEvent;
import com.cybertrace.application.task.ProviderTask;
import com.cybertrace.core.service.AuthorizationEnforcer;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.stream.Collectors;

public class ScanOrchestratorImpl implements ScanOrchestrator {
    private final AuthorizationEnforcer authEnforcer;
    private final ScanRepository scanRepo;
    private final AssetRepository assetRepo;
    private final ProviderRegistry providerRegistry;
    private final ScanResultRepository scanResultRepo;
    private final FindingRepository findingRepo;
    private final HistoryRepository historyRepo;
    private final FindingCorrelator correlator;
    private final EventPublisher auditLogger;
    private final CredentialStore credentialStore;
    private final LogSanitizer logSanitizer;
    private final ExecutorService executor;

    private final Map<String, CompletableFuture<Scan>> runningScans = new ConcurrentHashMap<>();
    private final Map<String, List<CompletableFuture<ProviderTask.ProviderResult>>> runningProviderTasks = new ConcurrentHashMap<>();

    public ScanOrchestratorImpl(AuthorizationEnforcer authEnforcer, ScanRepository scanRepo,
                                AssetRepository assetRepo,
                                ProviderRegistry providerRegistry, ScanResultRepository scanResultRepo,
                                FindingRepository findingRepo, HistoryRepository historyRepo,
                                FindingCorrelator correlator, EventPublisher auditLogger,
                                CredentialStore credentialStore, ExecutorService executor) {
        this.authEnforcer = authEnforcer;
        this.scanRepo = scanRepo;
        this.assetRepo = assetRepo;
        this.providerRegistry = providerRegistry;
        this.scanResultRepo = scanResultRepo;
        this.findingRepo = findingRepo;
        this.historyRepo = historyRepo;
        this.correlator = correlator;
        this.auditLogger = auditLogger;
        this.credentialStore = credentialStore;
        this.executor = executor;
        this.logSanitizer = new com.cybertrace.security.LogSanitizerImpl();
    }

    @Override
    public CompletableFuture<Scan> startScan(String assetId, List<String> providerIds,
                                             ScanProfile profile, ScanTrigger trigger, ScanScope scope) {
        return startScan(assetId, providerIds, profile, trigger, scope, false, null);
    }

    public CompletableFuture<Scan> startScan(String assetId, List<String> providerIds,
                                             ScanProfile profile, ScanTrigger trigger, ScanScope scope,
                                             boolean authorizationAttested, Long authorizationAttestedAt) {
        // Create and save scan synchronously to get the scan ID immediately
        Scan scan;
        if (authorizationAttested && authorizationAttestedAt != null) {
            scan = new Scan(
                UUID.randomUUID().toString(),
                assetId,
                Scan.ScanStatus.PENDING,
                System.currentTimeMillis(),
                null,
                List.copyOf(providerIds),
                trigger,
                scope,
                profile,
                true,
                authorizationAttestedAt
            );
        } else {
            scan = Scan.create(assetId, providerIds, trigger, scope, profile);
        }
        scan = scanRepo.save(scan);

        Scan currentScan = scan.withStatus(Scan.ScanStatus.RUNNING);
        scanRepo.save(currentScan);

        String assetUrl = assetRepo.findById(assetId)
            .map(Asset::value)
            .orElseThrow(() -> new IllegalArgumentException("Asset not found: " + assetId));

        // Validate providers before starting async work
        List<String> missingProviders = providerIds.stream()
            .filter(id -> providerRegistry.get(id) == null)
            .toList();
        if (!missingProviders.isEmpty()) {
            Scan failedScan = currentScan.withStatus(Scan.ScanStatus.FAILED);
            scanRepo.save(failedScan);
            return CompletableFuture.failedFuture(
                new ProviderException(ProviderException.Code.PROVIDER_ERROR,
                    "Providers not registered: " + missingProviders));
        }

        List<ProviderConfig> providerConfigs = providerIds.stream()
            .map(id -> {
                String apiKey = credentialStore.retrieve(id);
                if (apiKey == null || apiKey.isBlank()) {
                    throw new ProviderException(ProviderException.Code.UNAUTHORIZED,
                        "No API key configured for provider: " + id);
                }
                return new ProviderConfig(id, true, apiKey, List.of(), 0, 0);
            })
            .toList();

        // Register this scan as running BEFORE starting async work
        CompletableFuture<Scan> future = new CompletableFuture<>();
        runningScans.put(currentScan.id(), future);

        // Start async execution
        CompletableFuture.runAsync(() -> {
            try {
                List<CompletableFuture<ProviderTask.ProviderResult>> providerFutures = providerConfigs.stream()
                    .map(config -> CompletableFuture.supplyAsync(() -> {
                        ProviderClient client = providerRegistry.get(config.providerId());
                        String scannersUsed = getScannersForProvider(config, profile);
                        ProviderTask task = new ProviderTask(
                            currentScan, assetUrl, config, scope, profile, client,
                            scanRepo, scanResultRepo, historyRepo, logSanitizer, scannersUsed
                        );
                        return task.call();
                    }, executor))
                    .toList();

                runningProviderTasks.put(currentScan.id(), providerFutures);

                List<ProviderTask.ProviderResult> results = providerFutures.stream()
                    .map(futureResult -> {
                        try {
                            return futureResult.join();
                        } catch (Exception e) {
                            Throwable cause = e.getCause() != null ? e.getCause() : e;
                            String errorMsg = cause.getMessage();
                            String sanitizedError = logSanitizer.sanitize(errorMsg);
                            String providerId = "unknown";
                            try {
                                ProviderTask.ProviderResult partial = (ProviderTask.ProviderResult) futureResult.getNow(null);
                                if (partial != null) {
                                    providerId = partial.providerScanId() != null ? partial.providerScanId() : "unknown";
                                }
                            } catch (Exception ignored) {}
                            return new ProviderTask.ProviderResult(
                                null, providerId,
                                com.cybertrace.integration.provider.ProviderClient.ScanStatus.FAILED,
                                List.of(), sanitizedError, Duration.ZERO
                            );
                        }
                    })
                    .toList();

                processFindings(currentScan, results);

                Scan.ScanStatus finalStatus = determineFinalStatus(results);
                Scan finalScan = currentScan.withStatus(finalStatus);
                scanRepo.save(finalScan);

                auditLogger.publish(new com.cybertrace.core.domain.SecurityEvent(
                    java.util.UUID.randomUUID().toString(),
                    com.cybertrace.core.domain.SecurityEvent.EventType.SCAN_COMPLETED,
                    System.currentTimeMillis(),
                    "system",
                    finalScan.id(),
                    "scan",
                    Map.of("status", finalStatus.name(), "providers", providerIds.size(), "findings", countFindings(results)),
                    null
                ));

                future.complete(finalScan);
            } catch (Exception e) {
                Scan failedScan = currentScan.withStatus(Scan.ScanStatus.FAILED);
                scanRepo.save(failedScan);
                auditLogger.publish(new com.cybertrace.core.domain.SecurityEvent(
                    java.util.UUID.randomUUID().toString(),
                    com.cybertrace.core.domain.SecurityEvent.EventType.SCAN_FAILED,
                    System.currentTimeMillis(),
                    "system",
                    currentScan.id(),
                    "scan",
                    Map.of("error", e.getMessage()),
                    null
                ));
                future.completeExceptionally(e);
            } finally {
                runningScans.remove(currentScan.id());
                runningProviderTasks.remove(currentScan.id());
            }
        }, executor);

        return future;
    }

    private void processFindings(Scan scan, List<ProviderTask.ProviderResult> results) {
        for (ProviderTask.ProviderResult result : results) {
            if (result.findings() == null || result.findings().isEmpty()) continue;

            for (com.cybertrace.integration.provider.ProviderClient.ProviderFinding pf : result.findings()) {
                com.cybertrace.core.domain.Finding finding = com.cybertrace.core.domain.Finding.create(
                    result.scanResultId(),
                    pf.providerFindingId(),
                    pf.title(),
                    pf.description(),
                    pf.severity(),
                    pf.confidence(),
                    pf.category(),
                    pf.cweId(),
                    pf.cvssVector()
                );

                if (pf.evidence() != null && !pf.evidence().isBlank()) {
                }

                findingRepo.save(finding);
            }
        }

        List<ScanResult> scanResults = scanResultRepo.findByScanId(scan.id());
        List<com.cybertrace.core.domain.Finding> allFindings = scanResults.stream()
            .flatMap(sr -> findingRepo.findByScanResultId(sr.id()).stream())
            .toList();
        Map<String, String> correlations = correlator.correlate(allFindings);
        for (Map.Entry<String, String> entry : correlations.entrySet()) {
            findingRepo.findById(entry.getKey())
                .ifPresent(f -> findingRepo.save(f.withCorrelation(entry.getValue())));
        }
    }

    private Scan.ScanStatus determineFinalStatus(List<ProviderTask.ProviderResult> results) {
        boolean allCompleted = results.stream().allMatch(r -> r.status() == com.cybertrace.integration.provider.ProviderClient.ScanStatus.COMPLETED);
        boolean anyFailed = results.stream().anyMatch(r -> r.status() == com.cybertrace.integration.provider.ProviderClient.ScanStatus.FAILED);
        boolean anyQuotaExceeded = results.stream().anyMatch(r -> r.status() == com.cybertrace.integration.provider.ProviderClient.ScanStatus.QUOTA_EXCEEDED);
        boolean anyCancelled = results.stream().anyMatch(r -> r.status() == com.cybertrace.integration.provider.ProviderClient.ScanStatus.CANCELLED);

        if (allCompleted) return Scan.ScanStatus.COMPLETED;
        if (anyCancelled) return Scan.ScanStatus.CANCELLED;
        if (anyQuotaExceeded) return Scan.ScanStatus.QUOTA_EXCEEDED;
        if (anyFailed) return Scan.ScanStatus.PARTIAL;
        return Scan.ScanStatus.PARTIAL;
    }

    private long countFindings(List<ProviderTask.ProviderResult> results) {
        return results.stream()
            .mapToLong(r -> r.findings() != null ? r.findings().size() : 0)
            .sum();
    }

    private String getScannersForProvider(ProviderConfig config, ScanProfile profile) {
        List<String> scanners = config.defaultScanners();
        if (scanners != null && !scanners.isEmpty()) {
            return String.join(",", scanners);
        }
        // Use profile-based defaults matching VulnRadarClient
        return switch (profile) {
            case QUICK -> "headers,tls,cookies";
            case STANDARD -> "headers,ssl,tls,content,cookies,config,info-disclosure,dns";
            case DEEP -> "headers,ssl,tls,content,cookies,config,info-disclosure,dns,email,api,code,secrets,ai-code,client-side,supply-chain,host-validation,reputation";
        };
    }

    @Override
    public CompletableFuture<Void> cancelScan(String scanId) {
        return CompletableFuture.runAsync(() -> {
            Optional<Scan> scanOpt = scanRepo.findById(scanId);
            if (scanOpt.isEmpty()) return;

            Scan scan = scanOpt.get();
            if (scan.status().isTerminal()) return;

            List<CompletableFuture<ProviderTask.ProviderResult>> providerFutures = runningProviderTasks.get(scanId);
            if (providerFutures != null) {
                for (CompletableFuture<ProviderTask.ProviderResult> future : providerFutures) {
                    future.cancel(true);
                }
            }

            List<ScanResult> scanResults = scanResultRepo.findByScanId(scanId);
            for (ScanResult sr : scanResults) {
                if (!sr.status().isTerminal() && sr.providerScanId() != null) {
                    ProviderClient client = providerRegistry.get(sr.provider());
                    if (client != null) {
                        try {
                            String apiKey = credentialStore.retrieve(sr.provider());
                            if (apiKey != null && !apiKey.isBlank()) {
                                ProviderConfig config = new ProviderConfig(
                                    sr.provider(), true, apiKey, List.of(), 0, 0
                                );
                                client.cancelScan(config, sr.providerScanId());
                            }
                        } catch (Exception ignored) {
                        }
                    }
                }
            }

            Scan cancelled = scan.withStatus(Scan.ScanStatus.CANCELLED);
            if (cancelled != null) {
                scan = cancelled;
            }
            scanRepo.save(scan);
            int providerCount = scan.providersRequested() == null ? 0 : scan.providersRequested().size();

            auditLogger.publish(new com.cybertrace.core.domain.SecurityEvent(
                java.util.UUID.randomUUID().toString(),
                com.cybertrace.core.domain.SecurityEvent.EventType.SCAN_CANCELLED,
                System.currentTimeMillis(),
                "system",
                scanId,
                "scan",
                Map.of("providers", providerCount),
                null
            ));
        }, executor);
    }

    @Override
    public CompletableFuture<Scan> getScanStatus(String scanId) {
        return CompletableFuture.supplyAsync(() -> {
            return scanRepo.findById(scanId)
                .orElseThrow(() -> new IllegalArgumentException("Scan not found: " + scanId));
        }, executor);
    }
}