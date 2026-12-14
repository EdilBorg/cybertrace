package com.cybertrace.application.usecase;

import com.cybertrace.core.domain.Asset;
import com.cybertrace.core.port.AssetRepository;
import com.cybertrace.core.port.AuthorizationRepository;
import com.cybertrace.core.exception.ValidationException;

import java.util.List;
import java.util.Optional;

public class AssetUseCases {
    private final AssetRepository assetRepo;
    private final AuthorizationRepository authRepo;

    public AssetUseCases(AssetRepository assetRepo, AuthorizationRepository authRepo) {
        this.assetRepo = assetRepo;
        this.authRepo = authRepo;
    }

    public Asset registerAsset(String projectId, Asset.AssetType type, String value, String displayName) {
        if (assetRepo.existsByValue(projectId, value)) {
            throw new ValidationException("Asset with value '" + value + "' already exists in project");
        }
        return assetRepo.save(Asset.create(projectId, type, value, displayName));
    }

    public Optional<Asset> getAsset(String id) {
        return assetRepo.findById(id);
    }

    public List<Asset> listAssets(String projectId) {
        return assetRepo.findByProjectId(projectId);
    }

    public List<Asset> listAssetsByType(String projectId, Asset.AssetType type) {
        return assetRepo.findByProjectIdAndType(projectId, type);
    }

    public Asset updateAsset(String id, String displayName, com.cybertrace.core.domain.ScanScope scope) {
        return assetRepo.findById(id)
            .map(asset -> assetRepo.save(asset.withDisplayName(displayName)))
            .orElseThrow(() -> new ValidationException("Asset not found: " + id));
    }

    public void deleteAsset(String id) {
        // Also delete associated authorization
        authRepo.deleteByAssetId(id);
        assetRepo.deleteById(id);
    }
}