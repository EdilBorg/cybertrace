package com.cybertrace.application.usecase;

import com.cybertrace.core.domain.Scan;
import com.cybertrace.core.domain.ScanProfile;
import com.cybertrace.core.domain.ScanScope;
import com.cybertrace.core.domain.ScanTrigger;
import com.cybertrace.core.port.ScanOrchestrator;
import com.cybertrace.core.port.ScanRepository;
import com.cybertrace.core.port.AssetRepository;
import com.cybertrace.core.service.AuthorizationEnforcer;
import com.cybertrace.core.exception.AuthorizationException;
import com.cybertrace.core.exception.ValidationException;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public class ScanUseCases {
    private final ScanOrchestrator orchestrator;
    private final ScanRepository scanRepo;
    private final AssetRepository assetRepo;
    private final AuthorizationEnforcer authEnforcer;

    public ScanUseCases(ScanOrchestrator orchestrator, ScanRepository scanRepo,
                        AssetRepository assetRepo, AuthorizationEnforcer authEnforcer) {
        this.orchestrator = orchestrator;
        this.scanRepo = scanRepo;
        this.assetRepo = assetRepo;
        this.authEnforcer = authEnforcer;
    }

    public CompletableFuture<Scan> startScan(String assetId, List<String> providerIds,
                                             ScanProfile profile, ScanTrigger trigger) {
        Optional<com.cybertrace.core.domain.Asset> assetOpt = assetRepo.findById(assetId);
        if (assetOpt.isEmpty()) {
            return CompletableFuture.failedFuture(new ValidationException("Asset not found: " + assetId));
        }
        
        ScanScope authorizedScope = ScanScope.defaultScope();
        com.cybertrace.core.domain.Asset asset = assetOpt.get();
        
        try {
            authEnforcer.enforceCanScan(asset, new AuthorizationEnforcer.ScanRequest(
                asset.value(), false, authorizedScope
            ));
        } catch (com.cybertrace.core.exception.AuthorizationException e) {
            return CompletableFuture.failedFuture(new AuthorizationException(e.code, e.getMessage()));
        }
        
        return orchestrator.startScan(assetId, providerIds, profile, trigger, authorizedScope);
    }

    public CompletableFuture<Void> cancelScan(String scanId) {
        return scanRepo.findById(scanId)
            .map(scan -> orchestrator.cancelScan(scanId))
            .orElseGet(() -> CompletableFuture.failedFuture(new ValidationException("Scan not found: " + scanId)));
    }

    public CompletableFuture<Scan> getScanStatus(String scanId) {
        return scanRepo.findById(scanId)
            .map(scan -> orchestrator.getScanStatus(scanId))
            .orElseGet(() -> CompletableFuture.failedFuture(new ValidationException("Scan not found: " + scanId)));
    }

    public List<Scan> listScans(String assetId) {
        return scanRepo.findByAssetId(assetId);
    }

    public List<Scan> getRecentScans(int limit) {
        return scanRepo.findRecent(limit);
    }
}