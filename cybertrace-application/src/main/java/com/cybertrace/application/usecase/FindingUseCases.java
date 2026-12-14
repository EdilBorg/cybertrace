package com.cybertrace.application.usecase;

import com.cybertrace.core.domain.Finding;
import com.cybertrace.core.port.FindingRepository;
import com.cybertrace.core.port.ScanRepository;
import com.cybertrace.core.exception.ValidationException;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public class FindingUseCases {
    private final FindingRepository findingRepo;
    private final ScanRepository scanRepo;

    public FindingUseCases(FindingRepository findingRepo, ScanRepository scanRepo) {
        this.findingRepo = findingRepo;
        this.scanRepo = scanRepo;
    }

    public List<Finding> listFindings(Set<Finding.Severity> severities, Set<Finding.FindingStatus> statuses,
                                      Set<String> providers, long startDate, long endDate) {
        return findingRepo.findAll(severities, statuses, providers, startDate, endDate);
    }

    public Optional<Finding> getFinding(String id) {
        return findingRepo.findById(id);
    }

    public Finding updateFindingStatus(String id, Finding.FindingStatus status) {
        return findingRepo.findById(id)
            .map(f -> findingRepo.save(f.withStatus(status)))
            .orElseThrow(() -> new ValidationException("Finding not found: " + id));
    }

    public List<Finding> getFindingsByAsset(String assetId) {
        return findingRepo.findByAssetId(assetId);
    }

    public List<Finding> getCorrelatedFindings(String findingId) {
        return findingRepo.findCorrelated(findingId);
    }
}