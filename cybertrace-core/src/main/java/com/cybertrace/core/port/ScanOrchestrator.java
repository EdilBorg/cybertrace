package com.cybertrace.core.port;

import com.cybertrace.core.domain.Scan;
import com.cybertrace.core.domain.ScanProfile;
import com.cybertrace.core.domain.ScanScope;
import com.cybertrace.core.domain.ScanTrigger;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public interface ScanOrchestrator {
    CompletableFuture<Scan> startScan(String assetId, List<String> providerIds, ScanProfile profile, ScanTrigger trigger, ScanScope scope);
    CompletableFuture<Scan> startScan(String assetId, List<String> providerIds, ScanProfile profile, ScanTrigger trigger, ScanScope scope, boolean authorizationAttested, Long authorizationAttestedAt);
    CompletableFuture<Void> cancelScan(String scanId);
    CompletableFuture<Scan> getScanStatus(String scanId);
}