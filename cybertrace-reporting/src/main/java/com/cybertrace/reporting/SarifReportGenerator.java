package com.cybertrace.reporting;

import com.cybertrace.core.port.ReportGenerator;
import com.cybertrace.core.exception.ReportException;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.ArrayNode;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

public class SarifReportGenerator implements ReportGenerator {
    private final com.cybertrace.core.port.FindingRepository findingRepo;
    private final com.cybertrace.core.port.AssetRepository assetRepo;
    private final com.cybertrace.core.port.ProjectRepository projectRepo;
    private final ObjectMapper mapper;

    public SarifReportGenerator(com.cybertrace.core.port.FindingRepository findingRepo,
                                com.cybertrace.core.port.AssetRepository assetRepo,
                                com.cybertrace.core.port.ProjectRepository projectRepo) {
        this.findingRepo = findingRepo;
        this.assetRepo = assetRepo;
        this.projectRepo = projectRepo;
        this.mapper = new ObjectMapper();
    }

    @Override
    public ReportGenerator.ReportFormat format() {
        return ReportGenerator.ReportFormat.SARIF;
    }

    @Override
    public CompletableFuture<ReportGenerator.ReportResult> generate(ReportGenerator.ReportScope scope, ReportGenerator.ReportOptions options) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                List<com.cybertrace.core.domain.Finding> findings = findingRepo.findAll(
                    scope.severities(), scope.statuses(), scope.providers(), scope.startDate(), scope.endDate()
                );

                ObjectNode sarif = mapper.createObjectNode();
                sarif.put("$schema", "https://schemastore.azurewebsites.net/schemas/json/sarif-2.1.0.json");
                sarif.put("version", "2.1.0");

                ArrayNode runs = sarif.putArray("runs");
                ObjectNode run = runs.addObject();
                ObjectNode tool = run.putObject("tool");
                ObjectNode driver = tool.putObject("driver");
                driver.put("name", "CyberTrace");
                driver.put("version", "1.0.0");
                driver.put("informationUri", "https://github.com/EdilBorg/cybertrace");
                driver.put("fullDescription", mapper.createObjectNode().put("text", "CyberTrace Security Analysis Report"));

                ArrayNode rules = driver.putArray("rules");
                Map<String, ObjectNode> ruleMap = new HashMap<>();

                ArrayNode results = run.putArray("results");

                List<com.cybertrace.core.domain.Finding> findings = findingRepo.findAll(
                    scope.severities(), scope.statuses(), scope.providers(), scope.startDate(), scope.endDate()
                );

                for (com.cybertrace.core.domain.Finding finding : findings) {
                    // Create rule if not exists
                    String ruleId = finding.cweId() != null ? "CWE-" + finding.cweId() : finding.id();
                    ObjectNode rule = ruleMap.computeIfAbsent(ruleId, id -> {
                        ObjectNode r = rules.addObject();
                        r.put("id", id);
                        r.put("name", finding.title());
                        ObjectNode shortDesc = r.putObject("shortDescription");
                        shortDesc.put("text", finding.title());
                        ObjectNode fullDesc = r.putObject("fullDescription");
                        fullDesc.put("text", finding.description() != null ? finding.description() : finding.title());
                        r.put("defaultConfiguration", mapper.createObjectNode().put("level", mapSeverityToSarif(finding.severity())));
                        if (finding.cweId() != null) {
                            ObjectNode properties = r.putObject("properties");
                            ArrayNode tags = properties.putArray("tags");
                            tags.add("CWE-" + finding.cweId());
                            if (finding.category() != null) tags.add(finding.category());
                        }
                        return r;
                    });

                    // Create result
                    ObjectNode result = results.addObject();
                    result.put("ruleId", ruleId);
                    result.put("level", mapSeverityToSarif(finding.severity()));
                    ObjectNode message = result.putObject("message");
                    message.put("text", finding.description() != null ? finding.description() : finding.title());

                    // Location
                    ArrayNode locations = result.putArray("locations");
                    ObjectNode location = locations.addObject();
                    ObjectNode physicalLocation = location.putObject("physicalLocation");
                    ObjectNode artifactLocation = physicalLocation.putObject("artifactLocation");
                    artifactLocation.put("uri", getAssetIdForFinding(finding)); // This would be the asset URL
                    if (finding.cvssVector() != null) {
                        ObjectNode properties = result.putObject("properties");
                        properties.put("cvssVector", finding.cvssVector());
                    }
                }

                // Write SARIF
                Path tempFile = Files.createTempFile("cybertrace-report-", ".sarif");
                String json = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(sarif);
                Files.writeString(Files.createFile(tempFile), json, StandardOpenOption.CREATE, StandardOpenOption.WRITE);

                return new ReportGenerator.ReportResult(
                    UUID.randomUUID().toString(),
                    tempFile,
                    Files.size(tempFile),
                    Instant.now()
                );
            } catch (Exception e) {
                throw new ReportException(ReportException.Code.GENERATION_FAILED, "Failed to generate SARIF report", e);
            }
        });
    }

    private String getAssetIdForFinding(com.cybertrace.core.domain.Finding finding) {
        return "";
    }

    private String mapSeverityToSarif(com.cybertrace.core.domain.Finding.Severity severity) {
        return switch (severity) {
            case CRITICAL, HIGH -> "error";
            case MEDIUM -> "warning";
            case LOW, INFO -> "note";
        };
    }
}