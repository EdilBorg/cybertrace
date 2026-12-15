package com.cybertrace.core.port;

import com.cybertrace.core.domain.Finding;
import com.cybertrace.core.domain.Report;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ReportGeneratorTest {

    @Test
    void reportScope_toJson_serializesCorrectly() {
        // Given
        ReportGenerator.ReportScope scope = new ReportGenerator.ReportScope(
            Set.of("project-1"),
            Set.of("asset-1"),
            1000L,
            2000L,
            Set.of(Finding.Severity.HIGH, Finding.Severity.CRITICAL),
            Set.of(Finding.FindingStatus.NEW, Finding.FindingStatus.CONFIRMED),
            Set.of("vulnradar")
        );

        // When
        String json = scope.toJson();

        // Then
        assertNotNull(json);
        assertTrue(json.contains("project-1"));
        assertTrue(json.contains("asset-1"));
        assertTrue(json.contains("1000"));
        assertTrue(json.contains("2000"));
        assertTrue(json.contains("HIGH"));
        assertTrue(json.contains("CRITICAL"));
        assertTrue(json.contains("NEW"));
        assertTrue(json.contains("CONFIRMED"));
        assertTrue(json.contains("vulnradar"));
    }

    @Test
    void reportScope_toJson_withEmptySets_serializesCorrectly() {
        // Given
        ReportGenerator.ReportScope scope = new ReportGenerator.ReportScope(
            Set.of(),
            Set.of(),
            0L,
            0L,
            Set.of(),
            Set.of(),
            Set.of()
        );

        // When
        String json = scope.toJson();

        // Then
        assertNotNull(json);
        assertTrue(json.contains("projectIds"));
        assertTrue(json.contains("assetIds"));
    }

    @Test
    void reportOptions_toJson_serializesCorrectly() {
        // Given
        ReportGenerator.ReportOptions options = new ReportGenerator.ReportOptions(
            "Test Report",
            "Author",
            "Org",
            true,
            true,
            true,
            true,
            true,
            true,
            false,
            true,
            true,
            true,
            "Watermark"
        );

        // When
        String json = options.toJson();

        // Then
        assertNotNull(json);
        assertTrue(json.contains("Test Report"));
        assertTrue(json.contains("Author"));
        assertTrue(json.contains("Org"));
        assertTrue(json.contains("Watermark"));
        assertTrue(json.contains("true"));
    }

    @Test
    void reportOptions_toJson_withAllFalse_serializesCorrectly() {
        // Given
        ReportGenerator.ReportOptions options = new ReportGenerator.ReportOptions(
            "Test",
            "Author",
            "Org",
            false,
            false,
            false,
            false,
            false,
            false,
            false,
            false,
            false,
            false,
            ""
        );

        // When
        String json = options.toJson();

        // Then
        assertNotNull(json);
        assertTrue(json.contains("Test"));
        assertTrue(json.contains("false"));
    }
}