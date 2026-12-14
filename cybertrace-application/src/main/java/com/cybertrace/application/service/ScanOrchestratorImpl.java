package com.cybertrace.application.service;

import com.cybertrace.core.domain.Scan;
import com.cybertrace.core.domain.ScanProfile;
import com.cybertrace.core.domain.ScanTrigger;
import com.cybertrace.core.port.ScanOrchestrator;
import com.cybertrace.core.port.ScanRepository;
import com.cybertrace.core.port.ScanResultRepository;
import com.cybertrace.core.port.FindingRepository;
import com.cybertrace.core.port.HistoryRepository;
import com.cybertrace.core.service.FindingCorrelator;
import com.cybertrace.core.port.EventPublisher;
import com.cybertrace.integration.provider.ProviderClient;
import com.cybertrace.integration.provider.ProviderRegistry;
import com.cybertrace.core.domain.ProviderConfig;
import com.cybertrace.core.domain.ScanScope;
import com.cybertrace.core.domain.ScanResult;
import com.cybertrace.core.exception.AuthorizationException;
import com.cybertrace.core.exception.ProviderException;
import com.cybertrace.core.service.LogSanitizer;
import com.cybertrace.core.domain.SecurityEvent;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.stream.Collectors;

public class ScanOrchestratorImpl implements ScanOrchestrator {
    private final AuthorizationEnforcer authEnforcer;
    private final ScanRepository scanRepo;
    private final ProviderRegistry providerRegistry;
    private final ScanResultRepository scanResultRepo;
    private final FindingRepository findingRepo;
    private final HistoryRepository historyRepo;
    private final FindingCorrelator correlator;
    private final EventPublisher auditLogger;
    private final LogSanitizer logSanitizer;
    private final ExecutorService executor;

    private final Map<String, CompletableFuture<Scan>> runningScans = new ConcurrentHashMap<>();

    public ScanOrchestratorImpl(AuthorizationEnforcer authEnforcer, ScanRepository scanRepo,
                                ProviderRegistry providerRegistry, ScanResultRepository scanResultRepo,
                                FindingRepository findingRepo, HistoryRepository historyRepo,
                                FindingCorrelator correlator, EventPublisher auditLogger,
                                ExecutorService executor) {
        this.authEnforcer = authEnforcer;
        this.scanRepo = scanRepo;
        this.providerRegistry = providerRegistry;
        this.scanResultRepo = scanResultRepo;
        this.findingRepo = findingRepo;
        this.historyRepo = historyRepo;
        this.correlator = correlator;
        this.auditLogger = auditLogger;
        this.executor = executor;
        this.logSanitizer = new com.cybertrace.security.LogSanitizerImpl();
    }

    @Override
    public CompletableFuture<Scan> startScan(String assetId, List<String> providerIds,
                                             ScanProfile profile, ScanTrigger trigger) {
        CompletableFuture<Scan> future = CompletableFuture.supplyAsync(() -> {
            Scan scan = Scan.create(assetId, providerIds, trigger);
            scan = scanRepo.save(scan);

            // Update to RUNNING
            scan = scan.withStatus(Scan.ScanStatus.RUNNING);
            scanRepo.save(scan);

            runningScans.put(scan.id(), CompletableFuture.completedFuture(scan));

            try {
                // Execute scan for each provider
                List<ProviderConfig> providerConfigs = providerIds.stream()
                    .map(id -> providerRegistry.get(id))
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .map(client -> new ProviderConfig(
                        client.providerId(),
                        true,
                        null, // Will be filled by CredentialManager
                        List.of(),
                        0,
                        0
                    ))
                    .toList();

                // Submit provider tasks
                List<CompletableFuture<ProviderTask.ProviderResult>> providerFutures = providerConfigs.stream()
                    .map(config -> CompletableFuture.supplyAsync(() -> {
                        ProviderTask task = new ProviderTask(
                            scan, config, ScanScope.defaultScope(), providerRegistry.get(config.providerId()).orElseThrow(),
                            scanRepo, scanResultRepo, historyRepo, logSanitizer
                        );
                        return task.call();
                    }, executor))
                    .toList();

                // Wait for all providers to complete
                CompletableFuture.allOf(providerFutures.toArray(CompletableFuture[]::new)).join();

                // Collect results
                List<ProviderTask.ProviderResult> results = providerFutures.stream()
                    .map(CompletableFuture::join)
                    .toList();

                // Process findings and correlate
                processFindings(scan, results);

                // Determine final status
                Scan.ScanStatus finalStatus = determineFinalStatus(results);
                scan = scan.withStatus(finalStatus);
                scanRepo.save(scan);

                // Audit log
                auditLogger.publish(new com.cybertrace.core.domain.SecurityEvent(
                    java.util.UUID.randomUUID().toString(),
                    com.cybertrace.core.domain.SecurityEvent.EventType.SCAN_COMPLETED,
                    System.currentTimeMillis(),
                    "system",
                    scan.id(),
                    "scan",
                    Map.of("status", finalStatus.name(), "providers", providerIds.size(), "findings", countFindings(results)),
                    null
                ));

                return scan;
            } catch (Exception e) {
                Scan failedScan = scan.withStatus(Scan.ScanStatus.FAILED);
                scanRepo.save(failedScan);
                auditLogger.publish(new com.cybertrace.core.domain.SecurityEvent(
                    java.util.UUID.randomUUID().toString(),
                    com.cybertrace.core.domain.SecurityEvent.EventType.SCAN_FAILED,
                    System.currentTimeMillis(),
                    "system",
                    scan.id(),
                    "scan",
                    Map.of("error", e.getMessage()),
                    null
                ));
                throw new RuntimeException(e);
            } finally {
                runningScans.remove(scan.id());
            }
        }, executor);

        return future;
    }

    private void processFindings(Scan scan, List<ProviderTask.ProviderResult> results) {
        for (ProviderTask.ProviderResult result : results) {
            if (result.findings() == null || result.findings().isEmpty()) continue;

            for (ProviderClient.ProviderFinding pf : result.findings()) {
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

                // Add evidence
                if (pf.evidence() != null && !pf.evidence().isBlank()) {
                    // Evidence would be added here via a separate method
                }

                findingRepo.save(finding);
            }
        }

        // Correlate findings
        List<com.cybertrace.core.domain.Finding> allFindings = findingRepo.findByScanResultId(
            scanRepo.findById(scan.id()).orElseThrow().id()
        );
        correlator.correlate(allFindings);
    }

    private Scan.ScanStatus determineFinalStatus(List<ProviderTask.ProviderResult> results) {
        boolean allCompleted = results.stream().allMatch(r -> r.status() == ProviderClient.ScanStatus.COMPLETED);
        boolean anyFailed = results.stream().anyMatch(r -> r.status() == ProviderClient.ScanStatus.FAILED);
        boolean anyQuotaExceeded = results.stream().anyMatch(r -> r.status() == ProviderClient.ScanStatus.QUOTA_EXCEEDED);
        boolean anyCancelled = results.stream().anyMatch(r -> r.status() == ProviderClient.ScanStatus.CANCELLED);

        if (allCompleted) return Scan.ScanStatus.COMPLETED;
        if (anyCancelled) return Scan.ScanStatus.CANCELLED;
        if (anyQuotaExceeded) return Scan.ScanStatus.QUOTA_EXCEEDED;
        if (anyFailed) return Scan.ScanStatus.PARTIAL;
        return Scan.ScanStatus.PARTIAL;
    }

    private long countFindings(List<ProviderTask.ProviderResult> results) {
        return results.stream()
            .map(r -> r.findings() != null ? r.findings().size() : 0)
            .reduce(0L, Long::sum);
    }

    @Override
    public CompletableFuture<Void> cancelScan(String scanId) {
        return CompletableFuture.runAsync(() -> {
            Optional<Scan> scanOpt = scanRepo.findById(scanId);
            if (scanOpt.isEmpty()) return;

            Scan scan = scanOpt.get();
            if (!scan.status().isTerminal()) {
                scan = scan.withStatus(Scan.ScanStatus.CANCELLED);
                scanRepo.save(scan);
            }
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