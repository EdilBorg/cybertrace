package com.cybertrace.core.port;

import com.cybertrace.core.domain.Report;

import java.nio.file.Path;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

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
    ) {}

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
    ) {}

    record ReportResult(
        String reportId,
        Path filePath,
        long fileSize,
        java.time.Instant generatedAt
    ) {}
}