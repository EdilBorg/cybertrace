package com.cybertrace.core.port;

import com.cybertrace.core.domain.HistoryEntry;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface HistoryRepository {
    HistoryEntry save(HistoryEntry entry);
    Optional<HistoryEntry> findById(String id);
    List<HistoryEntry> findByScanId(String scanId);
    List<HistoryEntry> findByProvider(String provider);
    List<HistoryEntry> findByStatusCode(int statusCode);
    List<HistoryEntry> findAll(Set<String> providers, Set<Integer> statusCodes, long startDate, long endDate, int limit);
}