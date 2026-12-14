package com.cybertrace.core.port;

import com.cybertrace.core.domain.Finding;
import com.cybertrace.core.domain.Finding.FindingStatus;
import com.cybertrace.core.domain.Finding.Severity;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface FindingRepository {
    Finding save(Finding finding);
    Optional<Finding> findById(String id);
    List<Finding> findByScanResultId(String scanResultId);
    List<Finding> findByAssetId(String assetId);
    List<Finding> findBySeverity(Severity severity);
    List<Finding> findByStatus(FindingStatus status);
    List<Finding> findByProvider(String provider);
    List<Finding> findAll(Set<Severity> severities, Set<FindingStatus> statuses, Set<String> providers, long startDate, long endDate);
    List<Finding> findCorrelated(String correlatedFindingId);
}