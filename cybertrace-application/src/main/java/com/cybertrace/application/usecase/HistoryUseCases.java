package com.cybertrace.application.usecase;

import com.cybertrace.core.domain.HistoryEntry;
import com.cybertrace.core.port.HistoryRepository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public class HistoryUseCases {
    private final HistoryRepository repository;

    public HistoryUseCases(HistoryRepository repository) {
        this.repository = repository;
    }

    public List<HistoryEntry> listHistory(Set<String> providers, Set<Integer> statusCodes,
                                          long startDate, long endDate, int limit) {
        return repository.findAll(providers, statusCodes, startDate, endDate, limit);
    }

    public Optional<HistoryEntry> getHistoryEntry(String id) {
        return repository.findById(id);
    }

    public List<HistoryEntry> getHistoryByScan(String scanId) {
        return repository.findByScanId(scanId);
    }

    public List<HistoryEntry> getHistoryByProvider(String provider) {
        return repository.findByProvider(provider);
    }
}