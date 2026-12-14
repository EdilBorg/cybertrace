package com.cybertrace.application.usecase;

import com.cybertrace.core.domain.Finding;
import com.cybertrace.core.domain.Project;
import com.cybertrace.core.domain.Asset;
import com.cybertrace.core.domain.Report;
import com.cybertrace.core.port.ReportGenerator;
import com.cybertrace.core.port.ReportRepository;
import com.cybertrace.core.port.FindingRepository;
import com.cybertrace.core.port.ScanRepository;
import com.cybertrace.core.port.ProjectRepository;
import com.cybertrace.core.port.AssetRepository;
import com.cybertrace.core.exception.ValidationException;
import com.cybertrace.core.exception.ReportException;

import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

public class ReportUseCases {
    private final ReportRepository reportRepo;
    private final FindingRepository findingRepo;
    private final ScanRepository scanRepo;
    private final ProjectRepository projectRepo;
    private final AssetRepository assetRepo;
    private final ReportGenerator pdfGenerator;
    private final ReportGenerator htmlGenerator;
    private final ReportGenerator jsonGenerator;
    private final ReportGenerator sarifGenerator;

    public ReportUseCases(ReportRepository reportRepo, FindingRepository findingRepo,
                          ScanRepository scanRepo, ProjectRepository projectRepo,
                          AssetRepository assetRepo,
                          ReportGenerator pdfGenerator, ReportGenerator htmlGenerator,
                          ReportGenerator jsonGenerator, ReportGenerator sarifGenerator) {
        this.reportRepo = reportRepo;
        this.findingRepo = findingRepo;
        this.scanRepo = scanRepo;
        this.projectRepo = projectRepo;
        this.assetRepo = assetRepo;
        this.pdfGenerator = pdfGenerator;
        this.htmlGenerator = htmlGenerator;
        this.jsonGenerator = jsonGenerator;
        this.sarifGenerator = sarifGenerator;
    }

    public CompletableFuture<Report> generateReport(
        Set<String> projectIds, Set<String> assetIds,
        long startDate, long endDate,
        Set<Finding.Severity> severities, Set<Finding.FindingStatus> statuses,
        Set<String> providers,
        String title, String author, String organization,
        Report.ReportFormat format,
        boolean includeExecutiveSummary, boolean includeStatistics,
        boolean includeDetailedFindings, boolean includeEvidence,
        boolean includeRemediation, boolean includeReferences,
        boolean includeComplianceMapping,
        boolean includeTableOfContents, boolean includePageNumbers,
        boolean includeHeaderFooter, String watermark
    ) {
        ReportGenerator generator = switch (format) {
            case PDF -> pdfGenerator;
            case HTML -> htmlGenerator;
            case JSON -> jsonGenerator;
            case SARIF -> sarifGenerator;
            default -> throw new ValidationException("Unsupported format: " + format);
        };

        ReportGenerator.ReportScope scope = new ReportGenerator.ReportScope(
            projectIds, assetIds, startDate, endDate, severities, statuses, providers
        );

        ReportGenerator.ReportOptions options = new ReportGenerator.ReportOptions(
            title, author, organization,
            includeExecutiveSummary, includeStatistics, includeDetailedFindings,
            includeEvidence, includeRemediation, includeReferences,
            includeComplianceMapping, includeTableOfContents, includePageNumbers,
            includeHeaderFooter, watermark
        );

        return generator.generate(scope, options)
            .thenApply(result -> {
                Report report = Report.create(
                    title, Report.ReportFormat.valueOf(format.name()), scope.toJson(), options.toJson(),
                    result.filePath().toString(), result.fileSize(), result.generatedAt().toString(), "user"
                );
                return reportRepo.save(report);
            });
    }

    public List<Report> listReports() {
        return reportRepo.findAll();
    }

    public Optional<Report> getReport(String id) {
        return reportRepo.findById(id);
    }

    public void deleteReport(String id) {
        reportRepo.deleteById(id);
    }
}