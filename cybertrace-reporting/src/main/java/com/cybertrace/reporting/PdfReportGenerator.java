package com.cybertrace.reporting;

import com.cybertrace.core.port.ReportGenerator;
import com.cybertrace.core.exception.ReportException;

import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

public class PdfReportGenerator implements ReportGenerator {
    private final com.cybertrace.core.port.FindingRepository findingRepo;
    private final com.cybertrace.core.port.AssetRepository assetRepo;
    private final com.cybertrace.core.port.ProjectRepository projectRepo;
    private final HtmlReportGenerator htmlGenerator;

    public PdfReportGenerator(com.cybertrace.core.port.FindingRepository findingRepo,
                              com.cybertrace.core.port.AssetRepository assetRepo,
                              com.cybertrace.core.port.ProjectRepository projectRepo,
                              HtmlReportGenerator htmlGenerator) {
        this.findingRepo = findingRepo;
        this.assetRepo = assetRepo;
        this.projectRepo = projectRepo;
        this.htmlGenerator = htmlGenerator;
    }

    @Override
    public ReportGenerator.ReportFormat format() {
        return ReportGenerator.ReportFormat.PDF;
    }

    @Override
    public CompletableFuture<ReportGenerator.ReportResult> generate(ReportGenerator.ReportScope scope, ReportGenerator.ReportOptions options) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                // Generate HTML first using the HTML generator
                var htmlResult = htmlGenerator.generate(scope, options).join();

                // Convert HTML to PDF using OpenHTMLtoPDF
                Path pdfFile = Files.createTempFile("cybertrace-report-", ".pdf");

                PdfRendererBuilder builder = new PdfRendererBuilder();
                builder.withFile(htmlResult.filePath().toFile());
                builder.toStream(Files.newOutputStream(pdfFile, StandardOpenOption.CREATE, StandardOpenOption.WRITE));
                builder.run();

                return new ReportGenerator.ReportResult(
                    UUID.randomUUID().toString(),
                    pdfFile,
                    Files.size(pdfFile),
                    Instant.now()
                );
            } catch (Exception e) {
                throw new ReportException(ReportException.Code.GENERATION_FAILED, "Failed to generate PDF report", e);
            }
        });
    }
}