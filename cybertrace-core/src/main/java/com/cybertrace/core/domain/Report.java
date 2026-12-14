package com.cybertrace.core.domain;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record Report(
    String id,
    @NotBlank String name,
    @NotNull ReportFormat format,
    @NotBlank String scopeJson,
    String optionsJson,
    String filePath,
    Long fileSize,
    long generatedAt,
    String generatedBy
) {
    public enum ReportFormat { PDF, HTML, JSON, SARIF, MARKDOWN }

    public static Report create(
        String name, ReportFormat format, String scopeJson, String optionsJson,
        String filePath, Long fileSize, String generatedBy
    ) {
        return new Report(
            UUID.randomUUID().toString(),
            name,
            format,
            scopeJson,
            optionsJson,
            filePath,
            fileSize,
            System.currentTimeMillis(),
            generatedBy
        );
    }
}