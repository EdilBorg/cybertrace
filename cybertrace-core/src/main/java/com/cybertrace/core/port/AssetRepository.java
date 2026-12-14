package com.cybertrace.core.port;

import com.cybertrace.core.domain.Asset;
import com.cybertrace.core.domain.Asset.AssetType;

import java.util.List;
import java.util.Optional;

public interface AssetRepository {
    Asset save(Asset asset);
    Optional<Asset> findById(String id);
    List<Asset> findByProjectId(String projectId);
    List<Asset> findByProjectIdAndType(String projectId, AssetType type);
    List<Asset> findAll();
    void deleteById(String id);
    boolean existsByValue(String projectId, String value);
}