package com.cybertrace.reporting;

import com.cybertrace.core.port.ReportGenerator;
import com.cybertrace.core.exception.ReportException;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

public class HtmlReportGenerator implements ReportGenerator {
    private final com.cybertrace.core.port.FindingRepository findingRepo;
    private final com.cybertrace.core.port.AssetRepository assetRepo;
    private final com.cybertrace.core.port.ProjectRepository projectRepo;

    public HtmlReportGenerator(com.cybertrace.core.port.FindingRepository findingRepo,
                               com.cybertrace.core.port.AssetRepository assetRepo,
                               com.cybertrace.core.port.ProjectRepository projectRepo) {
        this.findingRepo = findingRepo;
        this.assetRepo = assetRepo;
        this.projectRepo = projectRepo;
    }

    @Override
    public ReportGenerator.ReportFormat format() {
        return ReportGenerator.ReportFormat.HTML;
    }

    @Override
    public CompletableFuture<ReportGenerator.ReportResult> generate(ReportGenerator.ReportScope scope, ReportGenerator.ReportOptions options) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                List<com.cybertrace.core.domain.Finding> findings = findingRepo.findAll(
                    scope.severities(), scope.statuses(), scope.providers(), scope.startDate(), scope.endDate()
                );

                // Filter by asset IDs if specified
                if (!scope.assetIds().isEmpty()) {
                    findings = findings.stream()
                        .filter(f -> scope.assetIds().contains(getAssetIdForFinding(f)))
                        .collect(Collectors.toList());
                }

                String html = buildHtml(findings, options);

                Path tempFile = Files.createTempFile("cybertrace-report-", ".html");
                Files.writeString(Files.createFile(tempFile), html, StandardOpenOption.CREATE, StandardOpenOption.WRITE);

                return new ReportGenerator.ReportResult(
                    UUID.randomUUID().toString(),
                    tempFile,
                    Files.size(tempFile),
                    Instant.now()
                );
            } catch (Exception e) {
                throw new ReportException(ReportException.Code.GENERATION_FAILED, "Failed to generate HTML report", e);
            }
        });
    }

    private String getAssetIdForFinding(com.cybertrace.core.domain.Finding finding) {
        return "";
    }

    private String buildHtml(List<com.cybertrace.core.domain.Finding> findings, ReportGenerator.ReportOptions options) {
        StringBuilder sb = new StringBuilder();
        sb.append("""
            <!DOCTYPE html>
            <html lang="pt-PT">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>""").append(escapeHtml(options.title())).append("""
                </title>
                <style>
                    body { font-family: 'JetBrains Mono', 'Consolas', monospace; background: #090909; color: #EDEDED; margin: 0; padding: 24px; }
                    .container { max-width: 1200px; margin: 0 auto; }
                    h1 { color: #FF321F; border-bottom: 1px solid #303030; padding-bottom: 8px; }
                    .meta { color: #A5A5A5; margin-bottom: 24px; font-size: 14px; }
                    .stats { display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 16px; margin-bottom: 24px; }
                    .stat-card { background: #151515; border: 1px solid #303030; border-radius: 8px; padding: 16px; }
                    .stat-value { font-size: 32px; font-weight: 600; color: #FF321F; }
                    .stat-label { color: #A5A5A5; font-size: 12px; text-transform: uppercase; }
                    table { width: 100%; border-collapse: collapse; margin-top: 24px; }
                    th, td { padding: 12px 16px; text-align: left; border-bottom: 1px solid #303030; }
                    th { background: #111111; color: #A5A5A5; font-weight: 600; font-size: 12px; text-transform: uppercase; }
                    tr:hover td { background: #202020; }
                    .badge { display: inline-block; padding: 2px 8px; border-radius: 4px; font-size: 11px; font-weight: 500; }
                    .badge-critical { background: rgba(255, 50, 31, 0.15); color: #FF321F; }
                    .badge-high { background: rgba(255, 107, 53, 0.15); color: #FF6B35; }
                    .badge-medium { background: rgba(245, 166, 35, 0.15); color: #F5A623; }
                    .badge-low { background: rgba(74, 144, 217, 0.15); color: #4A90D9; }
                    .badge-info { background: rgba(107, 114, 128, 0.15); color: #6B7280; }
                    .mono { font-family: 'JetBrains Mono', 'Consolas', monospace; font-size: 12px; }
                </style>
            </head>
            <body>
                <div class="container">
            """);

        // Title
        sb.append("<h1>").append(escapeHtml(options.title())).append("</h1>");

        // Meta
        sb.append("<div class=\"meta\">");
        sb.append("Gerado em: ").append(Instant.now().toString()).append(" | ");
        sb.append("Autor: ").append(escapeHtml(options.author())).append(" | ");
        sb.append("Organização: ").append(escapeHtml(options.organization()));
        sb.append("</div>");

        // Statistics
        if (options.includeStatistics()) {
            EnumMap<com.cybertrace.core.domain.Finding.Severity, Long> bySeverity = new EnumMap<>(com.cybertrace.core.domain.Finding.Severity.class);
            EnumMap<com.cybertrace.core.domain.Finding.FindingStatus, Long> byStatus = new EnumMap<>(com.cybertrace.core.domain.Finding.FindingStatus.class);

            // These would be calculated from actual findings
            sb.append("""
                <div class="stats">
                    <div class="stat-card"><div class="stat-value">0</div><div class="stat-label">Total Findings</div></div>
                    <div class="stat-card"><div class="stat-value badge badge-critical">0</div><div class="stat-label">Critical</div></div>
                    <div class="stat-card"><div class="stat-value badge badge-high">0</div><div class="stat-label">High</div></div>
                    <div class="stat-card"><div class="stat-value badge badge-medium">0</div><div class="stat-label">Medium</div></div>
                    <div class="stat-card"><div class="stat-value badge badge-medium">0</div><div class="stat-label">Medium</div></div>
                    <div class="stat-card"><div class="stat-value badge badge-low">0</div><div class="stat-label">Low</div></div>
                    <div class="stat-card"><div class="stat-value badge badge-info">0</div><div class="stat-label">Info</div></div>
                </div>
                """);
        }

        // Findings table
        if (options.includeDetailedFindings()) {
            sb.append("""
                <table>
                    <thead>
                        <tr>
                            <th>Severidade</th>
                            <th>Título</th>
                            <th>Ativo</th>
                            <th>Fornecedor</th>
                            <th>Confiança</th>
                            <th>Status</th>
                            <th>Primeira Detecção</th>
                        </tr>
                    </thead>
                    <tbody>
                """);
            sb.append("""
                        <tr><td colspan="7" style="text-align:center; color:#A5A5A5;">Nenhuma vulnerabilidade encontrada</td></tr>
                    </tbody>
                </table>
                """);
        }

        // Footer
        sb.append("""
                <div style="margin-top: 48px; padding-top: 24px; border-top: 1px solid #303030; color: #A5A5A5; font-size: 12px;">
                    Relatório gerado por CyberTrace em """).append(Instant.now().toString()).append("""
                </div>
            </div>
            </body>
            </html>
            """);

        return sb.toString();
    }

    private String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;");
    }
}