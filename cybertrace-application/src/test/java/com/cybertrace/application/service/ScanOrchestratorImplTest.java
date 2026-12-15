package com.cybertrace.application.service;

import com.cybertrace.core.domain.*;
import com.cybertrace.core.port.*;
import com.cybertrace.core.service.*;
import com.cybertrace.core.exception.*;
import com.cybertrace.integration.provider.ProviderClient;
import com.cybertrace.integration.provider.ProviderRegistry;
import com.cybertrace.application.task.ProviderTask;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ScanOrchestratorImplTest {

    @Mock
    private AuthorizationEnforcer authEnforcer;
    @Mock
    private ScanRepository scanRepo;
    @Mock
    private AssetRepository assetRepo;
    @Mock
    private ProviderRegistry providerRegistry;
    @Mock
    private ScanResultRepository scanResultRepo;
    @Mock
    private FindingRepository findingRepo;
    @Mock
    private HistoryRepository historyRepo;
    @Mock
    private FindingCorrelator correlator;
    @Mock
    private EventPublisher auditLogger;
    @Mock
    private CredentialStore credentialStore;
    @Mock
    private ProviderClient providerClient1;
    @Mock
    private Asset asset;
    @Mock
    private Scan scan;

    private ScanOrchestratorImpl orchestrator;
    private ExecutorService executor;

    @BeforeEach
    void setUp() {
        executor = Executors.newCachedThreadPool();
        orchestrator = new ScanOrchestratorImpl(
            authEnforcer, scanRepo, assetRepo, providerRegistry, scanResultRepo,
            findingRepo, historyRepo, correlator, auditLogger, credentialStore, executor
        );
    }

    @Test
    void startScan_withValidAsset_callsOrchestrator() throws Exception {
        // Given
        String assetId = "asset-1";
        List<String> providerIds = List.of("vulnradar");
        ScanProfile profile = ScanProfile.STANDARD;
        ScanTrigger trigger = ScanTrigger.MANUAL;
        ScanScope scope = ScanScope.defaultScope();
        String assetUrl = "https://example.com";

        when(assetRepo.findById(assetId)).thenReturn(Optional.of(asset));
        when(asset.value()).thenReturn(assetUrl);
        when(providerRegistry.get("vulnradar")).thenReturn(providerClient1);
        when(credentialStore.retrieve("vulnradar")).thenReturn("test-api-key");

        when(scanRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(scanResultRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(scanResultRepo.findByScanId(any())).thenReturn(List.of());

        when(providerClient1.startScan(any(), eq(assetUrl), eq(scope), eq(profile)))
            .thenReturn(CompletableFuture.completedFuture(
                new ProviderClient.ProviderScanResult("scan-1", ProviderClient.ScanStatus.PENDING, List.of(), null, Duration.ZERO)));
        when(providerClient1.pollStatus(any(), eq("scan-1")))
            .thenReturn(CompletableFuture.completedFuture(
                new ProviderClient.ProviderScanStatus(ProviderClient.ScanStatus.COMPLETED, "done", 100)));
        when(providerClient1.getResult(any(), eq("scan-1")))
            .thenReturn(new ProviderClient.ProviderScanResult(
                "scan-1", ProviderClient.ScanStatus.COMPLETED, List.of(), null, Duration.ofMillis(100)));

        // When
        CompletableFuture<Scan> future = orchestrator.startScan(assetId, providerIds, profile, trigger, scope);
        Scan result = future.get();

        // Then
        assertNotNull(result);
        assertEquals(Scan.ScanStatus.COMPLETED, result.status());
        verify(providerClient1).startScan(any(), eq(assetUrl), eq(scope), eq(profile));
    }

    @Test
    void cancelScan_inProgress_cancelsScan() throws Exception {
        // Given
        String scanId = "scan-1";
        when(scanRepo.findById(scanId)).thenReturn(Optional.of(scan));
        when(scan.status()).thenReturn(Scan.ScanStatus.RUNNING);
        when(scan.providersRequested()).thenReturn(List.of("vulnradar"));
        when(scanRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(scanResultRepo.findByScanId(scanId)).thenReturn(List.of());

        // When
        orchestrator.cancelScan(scanId).get();

        // Then
        verify(scan).withStatus(Scan.ScanStatus.CANCELLED);
        verify(scanRepo).save(scan);
    }

    @Test
    void cancelScan_alreadyCompleted_doesNothing() throws Exception {
        // Given
        String scanId = "scan-1";
        when(scanRepo.findById(scanId)).thenReturn(Optional.of(scan));
        when(scan.status()).thenReturn(Scan.ScanStatus.COMPLETED);

        // When
        orchestrator.cancelScan(scanId).get();

        // Then
        verify(scan, never()).withStatus(any());
        verify(scanRepo, never()).save(any());
    }
}