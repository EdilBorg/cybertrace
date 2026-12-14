package com.cybertrace.core.port;

import com.cybertrace.core.domain.Scan;
import com.cybertrace.core.domain.Scan.ScanStatus;

import java.util.List;
import java.util.Optional;

public interface ScanRepository {
    Scan save(Scan scan);
    Optional<Scan> findById(String id);
    List<Scan> findByAssetId(String assetId);
    List<Scan> findByAssetIdAndStatus(String assetId, ScanStatus status);
    List<Scan> findRecent(int limit);
    List<Scan> findAll();
}