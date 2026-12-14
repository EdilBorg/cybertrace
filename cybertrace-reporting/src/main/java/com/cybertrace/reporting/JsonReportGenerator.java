package com.cybertrace.reporting;

import com.cybertrace.core.domain.Finding;
import com.cybertrace.core.domain.Asset;
import com.cybertrace.core.domain.Project;
import com.cybertrace.core.port.ReportGenerator;
import com.cybertrace.core.exception.ReportException;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

public class JsonReportGenerator implements ReportGenerator {
    private final ObjectMapper mapper;
    private final com.cybertrace.core.port.FindingRepository findingRepo;
    private final com.cybertrace.core.port.AssetRepository assetRepo;
    private final com.cybertrace.core.port.ProjectRepository projectRepo;

    public JsonReportGenerator(com.cybertrace.core.port.FindingRepository findingRepo,
                               com.cybertrace.core.port.AssetRepository assetRepo,
                               com.cybertrace.core.port.ProjectRepository projectRepo) {
        this.findingRepo = findingRepo;
        this.assetRepo = assetRepo;
        this.projectRepo = projectRepo;
        this.mapper = new ObjectMapper();
        this.mapper.registerModule(new JavaTimeModule());
        this.mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    @Override
    public ReportGenerator.ReportFormat format() {
        return ReportGenerator.ReportFormat.JSON;
    }

    @Override
    public CompletableFuture<ReportGenerator.ReportResult> generate(ReportGenerator.ReportScope scope, ReportGenerator.ReportOptions options) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                List<Finding> findings = findingRepo.findAll(
                    scope.severities(), scope.statuses(), scope.providers(), scope.startDate(), scope.endDate()
                );

                // Filter by project/asset if specified
                if (!scope.assetIds().isEmpty()) {
                    findings = findings.stream()
                        .filter(f -> scope.assetIds().contains(getAssetIdForFinding(f)))
                        .collect(Collectors.toList());
                }

                // Build report data
                Map<String, Object> reportData = new LinkedHashMap<>();
                reportData.put("metadata", Map.of(
                    "generatedAt", Instant.now().toString(),
                    "title", options.title(),
                    "author", options.author(),
                    "organization", options.organization(),
                    "format", "JSON",
                    "version", "1.0"
                ));

                if (options.includeStatistics()) {
                    reportData.put("statistics", buildStatistics(findings));
                }

                if (options.includeDetailedFindings()) {
                    reportData.put("findings", findings.stream().map(this::toJson).collect(Collectors.toList()));
                }

                // Write to temp file
                Path tempFile = Files.createTempFile("cybertrace-report-", ".json");
                String json = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(reportData);
                Files.writeString(tempFile, json, StandardOpenOption.CREATE, StandardOpenOption.WRITE);

                return new ReportGenerator.ReportResult(
                    UUID.randomUUID().toString(),
                    tempFile,
                    Files.size(tempFile),
                    Instant.now()
                );
            } catch (Exception e) {
                throw new ReportException(ReportException.Code.GENERATION_FAILED, "Failed to generate JSON report", e);
            }
        });
    }

    private String getAssetIdForFinding(Finding finding) {
        // This would need to be implemented based on your data model
        // For now, return empty string
        return "";
    }

    private Map<String, Object> buildStatistics(List<Finding> findings) {
        EnumMap<com.cybertrace.core.domain.Finding.Severity, Long> bySeverity = new EnumMap<>(com.cybertrace.core.domain.Finding.Severity.class);
        EnumMap<com.cybertrace.core.domain.Finding.FindingStatus, Long> byStatus = new EnumMap<>(com.cybertrace.core.domain.Finding.FindingStatus.class);
        Map<String, Long> byProvider = new HashMap<>();

        for (Finding f : findings) {
            bySeverity.merge(f.severity(), 1L, Long::sum);
            byStatus.merge(f.status(), 1L, Long::sum);
            // Provider would need to be tracked separately
        }

        return Map.of(
            "total", (long) findings.size(),
            "bySeverity", bySeverity,
            "byStatus", byStatus,
            "byProvider", byProvider
        );
    }

    private Map<String, Object> toJson(Finding finding) {
        Map<String, Object> json = new LinkedHashMap<>();
        json.put("id", finding.id());
        json.put("title", finding.title());
        json.put("description", finding.description());
        json.put("severity", finding.severity().name());
        json.put("confidence", finding.confidence().name());
        json.put("category", finding.category());
        json.put("cweId", finding.cweId());
        json.put("cvssVector", finding.cvssVector());
        json.put("status", finding.status().name());
        json.put("firstSeen", Instant.ofEpochMilli(finding.firstSeen()).toString());
        json.put("lastSeen", Instant.ofEpochMilli(finding.lastSeen()).toString());
        json.put("correlatedFindingId", finding.correlatedFindingId());
        return json;
    }
}