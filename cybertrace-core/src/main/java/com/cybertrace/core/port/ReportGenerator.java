package com.cybertrace.core.port;

import com.cybertrace.core.domain.Report;

import java.nio.file.Path;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

public interface ReportGenerator {
    ReportFormat format();
    CompletableFuture<ReportResult> generate(ReportScope scope, ReportOptions options);

    enum ReportFormat { PDF, HTML, JSON, SARIF, MARKDOWN }

    record ReportScope(
        Set<String> projectIds,
        Set<String> assetIds,
        long startDate,
        long endDate,
        Set<com.cybertrace.core.domain.Finding.Severity> severities,
        Set<com.cybertrace.core.domain.Finding.FindingStatus> statuses,
        Set<String> providers
    ) {
        public String toJson() {
            try {
                return JSON_MAPPER.writeValueAsString(this);
            } catch (JsonProcessingException e) {
                throw new IllegalStateException("Failed to serialize ReportScope to JSON", e);
            }
        }
    }

    record ReportOptions(
        String title,
        String author,
        String organization,
        boolean includeExecutiveSummary,
        boolean includeStatistics,
        boolean includeDetailedFindings,
        boolean includeEvidence,
        boolean includeRemediation,
        boolean includeReferences,
        boolean includeComplianceMapping,
        boolean includeTableOfContents,
        boolean includePageNumbers,
        boolean includeHeaderFooter,
        String watermark
    ) {
        public String toJson() {
            try {
                return JSON_MAPPER.writeValueAsString(this);
            } catch (JsonProcessingException e) {
                throw new IllegalStateException("Failed to serialize ReportOptions to JSON", e);
            }
        }
    }

    record ReportResult(
        String reportId,
        Path filePath,
        long fileSize,
        java.time.Instant generatedAt
    ) {}

    ObjectMapper JSON_MAPPER = new com.fasterxml.jackson.databind.ObjectMapper();
}