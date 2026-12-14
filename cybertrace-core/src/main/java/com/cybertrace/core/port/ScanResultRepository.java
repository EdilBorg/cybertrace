package com.cybertrace.core.port;

import com.cybertrace.core.domain.ScanResult;
import com.cybertrace.core.domain.ScanResult.ScanResultStatus;

import java.util.List;
import java.util.Optional;

public interface ScanResultRepository {
    ScanResult save(ScanResult scanResult);
    Optional<ScanResult> findById(String id);
    List<ScanResult> findByScanId(String scanId);
    Optional<ScanResult> findByScanIdAndProvider(String scanId, String provider);
    void deleteByScanId(String scanId);
}