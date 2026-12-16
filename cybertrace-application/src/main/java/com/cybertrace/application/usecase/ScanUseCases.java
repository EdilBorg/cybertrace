package com.cybertrace.application.usecase;

import com.cybertrace.core.domain.Scan;
import com.cybertrace.core.domain.ScanProfile;
import com.cybertrace.core.domain.ScanScope;
import com.cybertrace.core.domain.ScanTrigger;
import com.cybertrace.core.domain.Asset;
import com.cybertrace.core.domain.Project;
import com.cybertrace.core.port.ScanOrchestrator;
import com.cybertrace.core.port.ScanRepository;
import com.cybertrace.core.port.ScanResultRepository;
import com.cybertrace.core.port.AssetRepository;
import com.cybertrace.core.port.ProjectRepository;
import com.cybertrace.core.service.AuthorizationEnforcer;
import com.cybertrace.core.service.TargetValidator;
import com.cybertrace.core.exception.AuthorizationException;
import com.cybertrace.core.exception.ValidationException;

import java.net.URI;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.Locale;

public class ScanUseCases {
    private final ScanOrchestrator orchestrator;
    private final ScanRepository scanRepo;
    private final ScanResultRepository scanResultRepo;
    private final AssetRepository assetRepo;
    private final ProjectRepository projectRepo;
    private final AuthorizationEnforcer authEnforcer;
    private final TargetValidator targetValidator;

    public ScanUseCases(ScanOrchestrator orchestrator, ScanRepository scanRepo,
                        ScanResultRepository scanResultRepo,
                        AssetRepository assetRepo, ProjectRepository projectRepo,
                        AuthorizationEnforcer authEnforcer, TargetValidator targetValidator) {
        this.orchestrator = orchestrator;
        this.scanRepo = scanRepo;
        this.scanResultRepo = scanResultRepo;
        this.assetRepo = assetRepo;
        this.projectRepo = projectRepo;
        this.authEnforcer = authEnforcer;
        this.targetValidator = targetValidator;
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
                asset.value(), false, authorizedScope, false
            ));
        } catch (com.cybertrace.core.exception.AuthorizationException e) {
            return CompletableFuture.failedFuture(new AuthorizationException(e.code, e.getMessage()));
        }
        
        return orchestrator.startScan(assetId, providerIds, profile, trigger, authorizedScope);
    }

    public CompletableFuture<Scan> startPassiveScanFromUrl(String url, List<String> providerIds,
                                                             ScanProfile profile, ScanTrigger trigger) {
        // 1. Validate URL
        if (url == null || url.isBlank()) {
            return CompletableFuture.failedFuture(new ValidationException("URL cannot be empty"));
        }
        
        var validation = targetValidator.validate(url);
        if (!validation.valid()) {
            return CompletableFuture.failedFuture(new ValidationException(validation.errorMessage()));
        }
        
        // 2. Normalize URL for comparison (preserve scheme)
        String normalizedUrl = normalizeUrl(url);
        
        // 3. Find or create default project
        Project project = findOrCreateDefaultProject();
        
        // 4. Find or create asset
        Asset asset = findOrCreateAsset(project.id(), normalizedUrl);
        
        // 5. Start orchestration with attestation (orchestrator creates the scan)
        ScanScope scope = ScanScope.defaultScope();
        long attestationTime = System.currentTimeMillis();
        return orchestrator.startScan(asset.id(), providerIds, profile, trigger, scope, true, attestationTime);
    }
    
    private Project findOrCreateDefaultProject() {
        List<Project> projects = projectRepo.findAll();
        if (projects.isEmpty()) {
            return projectRepo.save(Project.create("Análises"));
        }
        // Return first project or find one named "Análises"
        return projects.stream()
            .filter(p -> "Análises".equals(p.name()))
            .findFirst()
            .orElse(projects.get(0));
    }
    
    private Asset findOrCreateAsset(String projectId, String url) {
        // Check if asset already exists for this project
        List<Asset> existingAssets = assetRepo.findByProjectId(projectId);
        for (Asset asset : existingAssets) {
            if (sameTarget(asset.value(), url)) {
                return asset;
            }
        }
        // Create new asset
        return assetRepo.save(Asset.create(projectId, Asset.AssetType.URL, url, url));
    }
    
    private String normalizeUrl(String url) {
        try {
            URI uri = new URI(url);
            String scheme = uri.getScheme() != null ? uri.getScheme().toLowerCase(Locale.ROOT) : "https";
            String host = uri.getHost() != null ? uri.getHost().toLowerCase(Locale.ROOT) : "";
            int port = uri.getPort();
            String path = uri.getPath() != null ? uri.getPath() : "/";
            String query = uri.getQuery() != null ? "?" + uri.getQuery() : "";
            
            // Remove trailing slash from path unless it's just "/"
            if (path.length() > 1 && path.endsWith("/")) {
                path = path.substring(0, path.length() - 1);
            }
            
            StringBuilder normalized = new StringBuilder();
            normalized.append(scheme).append("://").append(host);
            if (port != -1) {
                normalized.append(":").append(port);
            }
            normalized.append(path).append(query);
            return normalized.toString();
        } catch (Exception e) {
            return url.toLowerCase(Locale.ROOT).replaceAll("/+$", "");
        }
    }
    
    private boolean sameTarget(String registered, String input) {
        if (registered == null || input == null) return false;
        String a = registered.strip().toLowerCase(Locale.ROOT).replaceAll("/+$", "");
        String b = input.strip().toLowerCase(Locale.ROOT).replaceAll("/+$", "");
        if (a.equals(b)) return true;
        try {
            java.net.URI left = java.net.URI.create(a);
            java.net.URI right = java.net.URI.create(b);
            return left.getHost() != null && left.getHost().equalsIgnoreCase(right.getHost());
        } catch (RuntimeException ex) {
            return false;
        }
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

    public Optional<com.cybertrace.core.domain.ScanResult> getScanResult(String scanId, String provider) {
        return scanResultRepo.findByScanIdAndProvider(scanId, provider);
    }
}