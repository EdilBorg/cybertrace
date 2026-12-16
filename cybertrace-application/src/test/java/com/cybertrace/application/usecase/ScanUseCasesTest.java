package com.cybertrace.application.usecase;

import com.cybertrace.core.domain.*;
import com.cybertrace.core.port.*;
import com.cybertrace.core.service.*;
import com.cybertrace.core.exception.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ScanUseCasesTest {

    @Mock
    private ScanOrchestrator orchestrator;
    @Mock
    private ScanRepository scanRepo;
    @Mock
    private ScanResultRepository scanResultRepo;
    @Mock
    private AssetRepository assetRepo;
    @Mock
    private ProjectRepository projectRepo;
    @Mock
    private AuthorizationEnforcer authEnforcer;
    @Mock
    private TargetValidator targetValidator;
    @Mock
    private Asset asset;
    @Mock
    private Scan scan;

    private ScanUseCases scanUseCases;

    @BeforeEach
    void setUp() {
        scanUseCases = new ScanUseCases(orchestrator, scanRepo, scanResultRepo, assetRepo, projectRepo, authEnforcer, targetValidator);
    }

    @Test
    void startScan_withValidAssetAndAuthorization_returnsScanFuture() throws Exception {
        // Given
        String assetId = "asset-1";
        List<String> providerIds = List.of("vulnradar");
        ScanProfile profile = ScanProfile.STANDARD;
        ScanTrigger trigger = ScanTrigger.MANUAL;

        when(assetRepo.findById(assetId)).thenReturn(Optional.of(asset));
        when(asset.value()).thenReturn("https://example.com");
        doNothing().when(authEnforcer).enforceCanScan(any(), any());
        when(orchestrator.startScan(any(), any(), any(), any(), any())).thenReturn(CompletableFuture.completedFuture(scan));

        // When
        CompletableFuture<Scan> future = scanUseCases.startScan(assetId, providerIds, profile, trigger);

        // Then
        Scan result = future.get();
        assertSame(scan, result);
        verify(authEnforcer).enforceCanScan(eq(asset), any());
        verify(orchestrator).startScan(eq(assetId), eq(providerIds), eq(profile), eq(trigger), any());
    }

    @Test
    void startScan_withAssetNotFound_completesExceptionally() {
        // Given
        String assetId = "non-existent";
        List<String> providerIds = List.of("vulnradar");
        ScanProfile profile = ScanProfile.STANDARD;
        ScanTrigger trigger = ScanTrigger.MANUAL;

        when(assetRepo.findById(assetId)).thenReturn(Optional.empty());

        // When
        CompletableFuture<Scan> future = scanUseCases.startScan(assetId, providerIds, profile, trigger);

        // Then
        Exception exception = assertThrows(Exception.class, () -> future.get());
        assertTrue(exception.getCause() instanceof ValidationException);
    }

    @Test
    void startScan_withAuthorizationFailure_completesExceptionally() {
        // Given
        String assetId = "asset-1";
        List<String> providerIds = List.of("vulnradar");
        ScanProfile profile = ScanProfile.STANDARD;
        ScanTrigger trigger = ScanTrigger.MANUAL;

        when(assetRepo.findById(assetId)).thenReturn(Optional.of(asset));
        doThrow(new com.cybertrace.core.exception.AuthorizationException(
            com.cybertrace.core.exception.AuthorizationException.Code.NO_AUTHORIZATION,
            "No authorization"
        )).when(authEnforcer).enforceCanScan(any(), any());

        // When
        CompletableFuture<Scan> future = scanUseCases.startScan(assetId, providerIds, profile, trigger);

        // Then
        Exception exception = assertThrows(Exception.class, () -> future.get());
        assertTrue(exception.getCause() instanceof com.cybertrace.core.exception.AuthorizationException);
    }

    @Test
    void cancelScan_withValidScan_callsOrchestrator() throws Exception {
        // Given
        String scanId = "scan-1";
        when(scanRepo.findById(scanId)).thenReturn(Optional.of(scan));
        when(orchestrator.cancelScan(scanId)).thenReturn(CompletableFuture.completedFuture(null));

        // When
        CompletableFuture<Void> future = scanUseCases.cancelScan(scanId);

        // Then
        future.get();
        verify(orchestrator).cancelScan(scanId);
    }

    @Test
    void cancelScan_withScanNotFound_completesExceptionally() {
        // Given
        String scanId = "non-existent";
        when(scanRepo.findById(scanId)).thenReturn(Optional.empty());

        // When
        CompletableFuture<Void> future = scanUseCases.cancelScan(scanId);

        // Then
        Exception exception = assertThrows(Exception.class, () -> future.get());
        assertTrue(exception.getCause() instanceof ValidationException);
    }

    @Test
    void getScanStatus_withValidScan_callsOrchestrator() throws Exception {
        // Given
        String scanId = "scan-1";
        when(scanRepo.findById(scanId)).thenReturn(Optional.of(scan));
        when(orchestrator.getScanStatus(scanId)).thenReturn(CompletableFuture.completedFuture(scan));

        // When
        CompletableFuture<Scan> future = scanUseCases.getScanStatus(scanId);

        // Then
        assertSame(scan, future.get());
        verify(orchestrator).getScanStatus(scanId);
    }
}